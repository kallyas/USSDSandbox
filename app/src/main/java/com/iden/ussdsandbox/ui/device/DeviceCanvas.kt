package com.iden.ussdsandbox.ui.device

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iden.ussdsandbox.domain.model.SessionSnapshot
import com.iden.ussdsandbox.domain.model.SimulatorSettings
import com.iden.ussdsandbox.domain.model.UssdUiState
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * The bright simulated phone workspace. Renders an idle dialer when no session is
 * active, the [UssdDialog] overlay during a session, and a system-style warning
 * overlay whenever the resilience layer reports an error.
 */
@Composable
fun DeviceCanvas(
    uiState: UssdUiState,
    settings: SimulatorSettings,
    history: List<SessionSnapshot>,
    modifier: Modifier = Modifier,
    onDial: () -> Unit,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    onAcknowledge: () -> Unit,
    onDismissError: () -> Unit,
    onTimeTravel: (SessionSnapshot) -> Unit,
    onOpenHud: () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        PhoneFrame {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DeviceStatusBar(operatorLabel = settings.operator.label)
                Spacer(Modifier.height(12.dp))

                if (history.isNotEmpty()) {
                    TimeTravelStrip(history = history, onSelect = onTimeTravel)
                    Spacer(Modifier.height(12.dp))
                }

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (!uiState.isSessionActive) {
                        IdleDialer(settings = settings, onDial = onDial, onOpenHud = onOpenHud)
                    }
                }
            }
        }

        // Overlays float above the device screen content.
        if (uiState.isSessionActive && uiState.errorMessage == null) {
            UssdDialog(
                uiState = uiState,
                onSubmit = onSubmit,
                onCancel = onCancel,
                onAcknowledge = onAcknowledge,
            )
        }
        if (uiState.errorMessage != null) {
            SystemWarningOverlay(message = uiState.errorMessage, onDismiss = onDismissError)
        }
    }
}

/** A rounded "device" surface that frames the working screen. */
@Composable
private fun PhoneFrame(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .fillMaxSize(0.96f)
            .padding(8.dp),
        shape = RoundedCornerShape(28.dp),
        color = SimulatorColors.DeviceFrame,
        shadowElevation = 8.dp,
    ) {
        Box(modifier = Modifier.padding(10.dp)) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
                color = SimulatorColors.DeviceScreen,
            ) {
                content()
            }
        }
    }
}

@Composable
private fun DeviceStatusBar(operatorLabel: String) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = operatorLabel,
            color = SimulatorColors.DialogText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        Text(
            text = "USSD Simulator",
            color = SimulatorColors.DialogText.copy(alpha = 0.6f),
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun IdleDialer(settings: SimulatorSettings, onDial: () -> Unit, onOpenHud: () -> Unit) {
    var helpExpanded by remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = settings.serviceCode.ifBlank { "*000#" },
            color = SimulatorColors.DialogText,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
        )
        Spacer(Modifier.height(10.dp))

        // A single compact, tappable line tells the user what Dial will hit.
        ConfigPill(settings = settings, onClick = onOpenHud)

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onDial,
            colors = ButtonDefaults.buttonColors(containerColor = SimulatorColors.StatusSuccess),
            modifier = Modifier.fillMaxWidth(0.6f),
        ) {
            Icon(Icons.Filled.Call, contentDescription = null)
            Text(text = "  Dial", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onOpenHud) {
                Text("Configure", color = SimulatorColors.DialogAction, fontSize = 13.sp)
            }
            TextButton(onClick = { helpExpanded = !helpExpanded }) {
                Text(
                    text = if (helpExpanded) "Hide help" else "How it works",
                    color = SimulatorColors.DialogText.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                )
            }
        }

        // Guidance is opt-in so the default screen stays uncluttered.
        if (helpExpanded) {
            Spacer(Modifier.height(8.dp))
            GettingStarted()
        }
    }
}

@Composable
private fun ConfigPill(settings: SimulatorSettings, onClick: () -> Unit) {
    val host = settings.targetUrl.substringAfter("://", settings.targetUrl).trimEnd('/')
    Surface(
        color = SimulatorColors.DialogSurface,
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, SimulatorColors.DialogDivider),
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Icon(
                Icons.Filled.Tune,
                contentDescription = null,
                tint = SimulatorColors.DialogAction,
                modifier = Modifier.width(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${settings.strategy.displayName} · $host",
                color = SimulatorColors.DialogText,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GettingStarted() {
    Surface(
        color = SimulatorColors.DialogAction.copy(alpha = 0.06f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(0.86f),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            StepLine("1", "Open the Developer HUD below and set your target URL + protocol.")
            StepLine("2", "Tap Dial to start a session — type replies in the dialog and Send.")
            StepLine("3", "Watch every request/response in the Network Trace tab.")
        }
    }
}

@Composable
private fun StepLine(number: String, text: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = number,
            color = SimulatorColors.DialogAction,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(18.dp),
        )
        Text(
            text = text,
            color = SimulatorColors.DialogText.copy(alpha = 0.75f),
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )
    }
}

/**
 * An authentic-looking system network warning, shown when the gateway errors,
 * times out, or returns an unreadable payload.
 */
@Composable
private fun SystemWarningOverlay(message: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .clip(RoundedCornerShape(4.dp)),
            color = SimulatorColors.DialogSurface,
            shadowElevation = 12.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = message,
                    color = SimulatorColors.DialogText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(16.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "OK",
                        color = SimulatorColors.DialogAction,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onDismiss)
                            .padding(8.dp),
                    )
                }
            }
        }
    }
}
