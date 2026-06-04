package com.iden.ussdsandbox.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iden.ussdsandbox.data.local.SettingsStore
import com.iden.ussdsandbox.data.local.entity.MacroEntity
import com.iden.ussdsandbox.data.local.entity.MockProfileEntity
import com.iden.ussdsandbox.data.local.entity.TargetConfigEntity
import com.iden.ussdsandbox.data.repository.ConfigRepository
import com.iden.ussdsandbox.data.repository.UssdRepository
import com.iden.ussdsandbox.domain.model.CustomParserConfig
import com.iden.ussdsandbox.domain.model.FaultMode
import com.iden.ussdsandbox.domain.model.OperatorCode
import com.iden.ussdsandbox.domain.model.ProtocolStrategy
import com.iden.ussdsandbox.domain.model.SessionSnapshot
import com.iden.ussdsandbox.domain.model.SimulatorSettings
import com.iden.ussdsandbox.domain.model.TraceLevel
import com.iden.ussdsandbox.domain.model.TraceLog
import com.iden.ussdsandbox.domain.model.UssdContext
import com.iden.ussdsandbox.domain.model.UssdUiState
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Single source of truth for the simulator. Drives the unified [UssdUiState]
 * state machine, owns the time-travel snapshot stack, records every exchange to
 * the trace log, and exposes the persisted config lists.
 *
 * A [CoroutineExceptionHandler] guarantees that even a wholly unexpected throw is
 * rendered as an in-app warning rather than a process crash.
 */
class UssdViewModel(
    private val repository: UssdRepository,
    private val configRepository: ConfigRepository,
    private val settingsStore: SettingsStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UssdUiState())
    val uiState: StateFlow<UssdUiState> = _uiState.asStateFlow()

    // Restored from disk so the tester's configuration survives restarts.
    private val _settings = MutableStateFlow(settingsStore.load())
    val settings: StateFlow<SimulatorSettings> = _settings.asStateFlow()

    private val _traceLogs = MutableStateFlow<List<TraceLog>>(emptyList())
    val traceLogs: StateFlow<List<TraceLog>> = _traceLogs.asStateFlow()

    private val _history = MutableStateFlow<List<SessionSnapshot>>(emptyList())
    val history: StateFlow<List<SessionSnapshot>> = _history.asStateFlow()

    val targets: StateFlow<List<TargetConfigEntity>> =
        configRepository.targets.stateInList()
    val profiles: StateFlow<List<MockProfileEntity>> =
        configRepository.profiles.stateInList()
    val macros: StateFlow<List<MacroEntity>> =
        configRepository.macros.stateInList()

    /** Keystrokes successfully committed so far this session (excludes the dial). */
    private val committedInputs = mutableListOf<String>()
    private var sessionId: String? = null

    /** Last-ditch safety net: surface any stray exception instead of crashing. */
    private val crashGuard = CoroutineExceptionHandler { _, throwable ->
        recordSyntheticError(throwable)
        _uiState.update {
            it.copy(isLoading = false, errorMessage = CONNECTION_PROBLEM)
        }
    }

    init {
        viewModelScope.launch(crashGuard) { configRepository.seedIfEmpty() }
        // Persist every settings change so nothing has to be re-entered next launch.
        viewModelScope.launch(crashGuard) {
            _settings.collect { settingsStore.save(it) }
        }
    }

    // region — Session lifecycle ------------------------------------------------

    /** Dials the configured shortcode, opening a fresh session. */
    fun dial() = viewModelScope.launch(crashGuard) { startSession() }

    private suspend fun startSession() {
        sessionId = "SESS_" + UUID.randomUUID().toString().substring(0, 8).uppercase()
        committedInputs.clear()
        _history.value = emptyList()
        _uiState.value = UssdUiState(activeSessionId = sessionId, isLoading = true)
        executeStep(currentInput = "", isNewSession = true)
    }

    /** Submits a single keystroke / reply for the active session. */
    fun submitInput(input: String) = viewModelScope.launch(crashGuard) {
        if (sessionId == null) return@launch
        executeStep(currentInput = input, isNewSession = false)
    }

    /**
     * Executes one step. Inputs are only committed (and a snapshot pushed) on
     * success, so a failed step never pollutes the cumulative text or history.
     * @return true when the step succeeded and the session is still open.
     */
    private suspend fun executeStep(currentInput: String, isNewSession: Boolean): Boolean {
        val activeId = sessionId ?: return false
        val settings = _settings.value
        val candidateInputs =
            if (currentInput.isBlank()) committedInputs.toList() else committedInputs + currentInput

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val context = UssdContext(
            sessionId = activeId,
            phoneNumber = settings.phoneNumber,
            networkCode = settings.operator.code,
            serviceCode = settings.serviceCode,
            accumulatedInputs = candidateInputs,
            isNewSession = isNewSession,
        )

        val outcome = repository.executeStep(settings, context, currentInput)
        prependTrace(outcome.trace)

        if (outcome.isError) {
            // Session token is preserved so the tester can retry the same step.
            _uiState.update {
                it.copy(isLoading = false, errorMessage = outcome.errorMessage)
            }
            return false
        }

        if (currentInput.isNotBlank()) {
            committedInputs.clear()
            committedInputs.addAll(candidateInputs)
        }

        val newState = UssdUiState(
            menuText = outcome.menuText,
            isSessionClosed = outcome.isSessionClosed,
            isLoading = false,
            activeSessionId = activeId,
            inputHistory = committedInputs.toList(),
            errorMessage = null,
        )
        _uiState.value = newState
        pushSnapshot(currentInput.takeIf { it.isNotBlank() }, newState)
        return !outcome.isSessionClosed
    }

    /** Cancel button — destroys the session token and clears the input stack. */
    fun cancelSession() = resetSession()

    /** OK button on an END screen — same teardown as cancel. */
    fun acknowledgeEnd() = resetSession()

    /** Dismisses the network warning overlay without ending the session. */
    fun dismissError() = _uiState.update { it.copy(errorMessage = null) }

    private fun resetSession() {
        sessionId = null
        committedInputs.clear()
        _history.value = emptyList()
        _uiState.value = UssdUiState()
    }

    // endregion

    // region — Time-travel debugging -------------------------------------------

    private fun pushSnapshot(triggeringInput: String?, state: UssdUiState) {
        _history.update { stack ->
            stack + SessionSnapshot(
                stepIndex = stack.size,
                inputs = committedInputs.toList(),
                uiState = state,
                triggeringInput = triggeringInput,
            )
        }
    }

    /**
     * Rewinds to a previously visited step. The input stack and rendered dialog
     * are restored to that frame so the tester can branch with a different reply
     * without restarting the whole session.
     */
    fun timeTravelTo(snapshot: SessionSnapshot) {
        if (sessionId == null) return
        committedInputs.clear()
        committedInputs.addAll(snapshot.inputs)
        _history.update { it.take(snapshot.stepIndex + 1) }
        _uiState.value = snapshot.uiState.copy(isLoading = false, errorMessage = null)
    }

    // endregion

    // region — Automation macros -----------------------------------------------

    /** Runs a saved macro: applies its shortcode, dials, then replays each step. */
    fun runMacro(macro: MacroEntity) = viewModelScope.launch(crashGuard) {
        _settings.update { it.copy(serviceCode = macro.serviceCode) }
        startSession()
        if (_uiState.value.errorMessage != null || _uiState.value.isSessionClosed) return@launch
        for (step in macro.steps) {
            val stillOpen = executeStep(currentInput = step, isNewSession = false)
            if (!stillOpen) break
        }
    }

    // endregion

    // region — Settings mutators -----------------------------------------------

    fun setStrategy(strategy: ProtocolStrategy) = _settings.update { it.copy(strategy = strategy) }
    fun setTargetUrl(url: String) = _settings.update { it.copy(targetUrl = url) }
    fun setPhoneNumber(value: String) = _settings.update { it.copy(phoneNumber = value) }
    fun setServiceCode(value: String) = _settings.update { it.copy(serviceCode = value) }
    fun setOperator(operator: OperatorCode) = _settings.update { it.copy(operator = operator) }
    fun setLatency(ms: Long) = _settings.update { it.copy(syntheticLatencyMs = ms) }
    fun setFaultMode(mode: FaultMode) = _settings.update { it.copy(faultMode = mode) }
    fun setCustomConfig(config: CustomParserConfig) = _settings.update { it.copy(customConfig = config) }

    fun applyTarget(target: TargetConfigEntity) = _settings.update {
        it.copy(
            targetUrl = target.url,
            strategy = runCatching { ProtocolStrategy.valueOf(target.strategy) }
                .getOrDefault(it.strategy),
        )
    }

    fun applyProfile(profile: MockProfileEntity) = _settings.update {
        val operator = OperatorCode.DEFAULTS.firstOrNull { op -> op.code == profile.networkCode }
            ?: OperatorCode(profile.networkCode, "Custom")
        it.copy(
            phoneNumber = profile.msisdn,
            serviceCode = profile.serviceCode,
            operator = operator,
        )
    }

    // endregion

    // region — Persisted config CRUD -------------------------------------------

    fun saveTarget(target: TargetConfigEntity) =
        viewModelScope.launch(crashGuard) { configRepository.saveTarget(target) }

    fun deleteTarget(target: TargetConfigEntity) =
        viewModelScope.launch(crashGuard) { configRepository.deleteTarget(target) }

    fun saveProfile(profile: MockProfileEntity) =
        viewModelScope.launch(crashGuard) { configRepository.saveProfile(profile) }

    fun deleteProfile(profile: MockProfileEntity) =
        viewModelScope.launch(crashGuard) { configRepository.deleteProfile(profile) }

    fun saveMacro(macro: MacroEntity) =
        viewModelScope.launch(crashGuard) { configRepository.saveMacro(macro) }

    fun deleteMacro(macro: MacroEntity) =
        viewModelScope.launch(crashGuard) { configRepository.deleteMacro(macro) }

    // endregion

    // region — Trace log --------------------------------------------------------

    fun clearLogs() {
        _traceLogs.value = emptyList()
    }

    private fun prependTrace(trace: TraceLog) {
        _traceLogs.update { (listOf(trace) + it).take(MAX_LOGS) }
    }

    private fun recordSyntheticError(throwable: Throwable) {
        prependTrace(
            TraceLog(
                id = -System.currentTimeMillis(),
                timestampMillis = System.currentTimeMillis(),
                method = "—",
                url = _settings.value.targetUrl,
                strategy = _settings.value.strategy,
                requestHeaders = "",
                requestBody = "",
                responseStatus = null,
                responseBody = "",
                latencyMillis = 0,
                level = TraceLevel.ERROR,
                errorDetail = throwable.stackTraceToString(),
            ),
        )
    }

    // endregion

    private fun <T> kotlinx.coroutines.flow.Flow<List<T>>.stateInList(): StateFlow<List<T>> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private companion object {
        const val MAX_LOGS = 500
        const val CONNECTION_PROBLEM = "Connection problem or invalid MMI code"
    }
}
