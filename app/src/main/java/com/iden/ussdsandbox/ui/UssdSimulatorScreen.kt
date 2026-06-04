package com.iden.ussdsandbox.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import com.iden.ussdsandbox.ui.device.DeviceCanvas
import com.iden.ussdsandbox.ui.hud.DeveloperHud
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * Root layout: a bright simulated device canvas on the main surface and a
 * collapsible, charcoal developer HUD that slides up from the bottom.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UssdSimulatorScreen(viewModel: UssdViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val scaffoldState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()
    val openHud: () -> Unit = { scope.launch { scaffoldState.bottomSheetState.expand() } }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 96.dp,
        sheetContainerColor = SimulatorColors.HudBackground,
        sheetContentColor = SimulatorColors.HudTextPrimary,
        containerColor = SimulatorColors.CanvasBackground,
        sheetContent = {
            DeveloperHud(viewModel = viewModel)
        },
    ) { innerPadding ->
        DeviceCanvas(
            uiState = uiState,
            settings = settings,
            history = history,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            onDial = viewModel::dial,
            onSubmit = viewModel::submitInput,
            onCancel = viewModel::cancelSession,
            onAcknowledge = viewModel::acknowledgeEnd,
            onDismissError = viewModel::dismissError,
            onTimeTravel = viewModel::timeTravelTo,
            onOpenHud = openHud,
        )
    }
}
