package com.iden.ussdsandbox.ui.dial

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iden.ussdsandbox.data.local.entity.MacroEntity
import com.iden.ussdsandbox.domain.model.SimulatorSettings
import com.iden.ussdsandbox.domain.model.UssdUiState
import com.iden.ussdsandbox.ui.UssdViewModel

/** Home tab: an idle dialer, or the live USSD session when one is open. */
@Composable
fun DialScreen(viewModel: UssdViewModel, onOpenSettings: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val macros by viewModel.macros.collectAsStateWithLifecycle()

    AnimatedContent(targetState = uiState.isSessionActive, label = "session") { active ->
        if (active) {
            SessionView(
                uiState = uiState,
                onSubmit = viewModel::submitInput,
                onCancel = viewModel::cancelSession,
                onDone = viewModel::acknowledgeEnd,
                onDismissError = viewModel::dismissError,
                onSaveFlow = {
                    viewModel.saveMacro(
                        MacroEntity(
                            name = (listOf(settings.serviceCode) + uiState.inputHistory).joinToString(" › "),
                            serviceCode = settings.serviceCode,
                            steps = uiState.inputHistory,
                        ),
                    )
                },
            )
        } else {
            IdleView(
                settings = settings,
                macros = macros,
                onServiceCodeChange = viewModel::setServiceCode,
                onDial = viewModel::dial,
                onOpenSettings = onOpenSettings,
                onRunMacro = viewModel::runMacro,
                onDeleteMacro = viewModel::deleteMacro,
            )
        }
    }
}

// region — Idle -----------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IdleView(
    settings: SimulatorSettings,
    macros: List<MacroEntity>,
    onServiceCodeChange: (String) -> Unit,
    onDial: () -> Unit,
    onOpenSettings: () -> Unit,
    onRunMacro: (MacroEntity) -> Unit,
    onDeleteMacro: (MacroEntity) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Service code",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        BasicTextField(
            value = settings.serviceCode,
            onValueChange = onServiceCodeChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.displayMediumEmphasized.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { onDial() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        )

        val host = settings.targetUrl.substringAfter("://").trimEnd('/')
        AssistChip(
            onClick = onOpenSettings,
            label = {
                Text(
                    "${settings.strategy.displayName} · $host",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = { Icon(Icons.Outlined.Tune, contentDescription = null, Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                leadingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            border = null,
            shape = CircleShape,
        )

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onDial,
            enabled = settings.serviceCode.isNotBlank(),
            shapes = ButtonDefaults.shapes(),
            contentPadding = ButtonDefaults.LargeContentPadding,
            modifier = Modifier.heightIn(min = ButtonDefaults.LargeContainerHeight),
        ) {
            Icon(
                Icons.Filled.Call,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.LargeIconSize),
            )
            Spacer(Modifier.size(ButtonDefaults.LargeIconSpacing))
            Text("Dial", style = MaterialTheme.typography.headlineSmall)
        }

        if (macros.isNotEmpty()) {
            Spacer(Modifier.height(48.dp))
            Text(
                "Saved flows",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 8.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                macros.forEachIndexed { index, macro ->
                    MacroItem(
                        macro = macro,
                        shape = groupedShape(index, macros.size),
                        onRun = { onRunMacro(macro) },
                        onDelete = { onDeleteMacro(macro) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroItem(
    macro: MacroEntity,
    shape: Shape,
    onRun: () -> Unit,
    onDelete: () -> Unit,
) {
    val path = (listOf(macro.serviceCode) + macro.steps).joinToString(" › ")
    Surface(shape = shape, color = MaterialTheme.colorScheme.surfaceContainer) {
        ListItem(
            headlineContent = { Text(macro.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            // Flows saved from a session are named after their path, so only show the path when it differs.
            supportingContent = path.takeIf { it != macro.name }?.let {
                {
                    Text(
                        it,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            leadingContent = {
                FilledTonalIconButton(onClick = onRun) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = "Run ${macro.name}")
                }
            },
            trailingContent = {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete ${macro.name}")
                }
            },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        )
    }
}

/** Expressive grouped-list shape: large outer corners, small inner ones. */
private fun groupedShape(index: Int, count: Int): Shape {
    val large = 20.dp
    val small = 4.dp
    return RoundedCornerShape(
        topStart = if (index == 0) large else small,
        topEnd = if (index == 0) large else small,
        bottomStart = if (index == count - 1) large else small,
        bottomEnd = if (index == count - 1) large else small,
    )
}

// endregion

// region — Session --------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SessionView(
    uiState: UssdUiState,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    onDone: () -> Unit,
    onDismissError: () -> Unit,
    onSaveFlow: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val error = uiState.errorMessage
        when {
            error != null -> ErrorCard(
                message = error,
                // A failed dial has no menu to go back to, so the only way out is to end it.
                canGoBack = uiState.menuText.isNotBlank(),
                onBack = onDismissError,
                onEnd = onCancel,
            )
            uiState.isLoading && uiState.menuText.isBlank() -> DialingIndicator()
            else -> UssdCard(
                uiState = uiState,
                onSubmit = onSubmit,
                onCancel = onCancel,
                onDone = onDone,
                onSaveFlow = onSaveFlow,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DialingIndicator() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LoadingIndicator(modifier = Modifier.size(72.dp))
        Text("Dialing…", style = MaterialTheme.typography.titleMedium)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UssdCard(
    uiState: UssdUiState,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    onDone: () -> Unit,
    onSaveFlow: () -> Unit,
) {
    val isClosed = uiState.isSessionClosed
    var input by rememberSaveable(uiState.activeSessionId, uiState.menuText) { mutableStateOf("") }
    var saved by rememberSaveable(uiState.activeSessionId) { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val send = { if (!uiState.isLoading) onSubmit(input.trim()) }

    LaunchedEffect(uiState.menuText, isClosed, uiState.isLoading) {
        if (!isClosed && !uiState.isLoading) runCatching { focusRequester.requestFocus() }
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (uiState.exceedsGsmLimit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "${uiState.menuText.length} chars — over the 160-char GSM limit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Text(
                text = uiState.menuText.ifBlank { if (isClosed) "Session ended." else "" },
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = FontFamily.Monospace,
            )

            if (!isClosed) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    enabled = !uiState.isLoading,
                    singleLine = true,
                    placeholder = { Text("Reply") },
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isClosed) {
                    if (uiState.inputHistory.isNotEmpty()) {
                        TextButton(onClick = { onSaveFlow(); saved = true }, enabled = !saved) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null)
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text(if (saved) "Saved" else "Save flow")
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = onDone, shapes = ButtonDefaults.shapes()) { Text("Done") }
                } else {
                    OutlinedButton(onClick = onCancel, shapes = ButtonDefaults.shapes()) { Text("Cancel") }
                    Box(contentAlignment = Alignment.Center) {
                        Button(
                            onClick = send,
                            enabled = !uiState.isLoading,
                            shapes = ButtonDefaults.shapes(),
                        ) { Text("Send") }
                        if (uiState.isLoading) LoadingIndicator(modifier = Modifier.size(32.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ErrorCard(message: String, canGoBack: Boolean, onBack: () -> Unit, onEnd: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null)
            Text(message, style = MaterialTheme.typography.bodyLarge)
            Text(
                "Check the Logs tab for the full request and response.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                if (canGoBack) TextButton(onClick = onBack) { Text("Back to menu") }
                Button(
                    onClick = onEnd,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("End session") }
            }
        }
    }
}

// endregion
