package com.iden.ussdsandbox.ui.device

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iden.ussdsandbox.domain.model.UssdUiState
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * The high-fidelity MMI network message dialog. Swaps between two states driven
 * purely by [UssdUiState.isSessionClosed]:
 *
 *  - **CON**: menu text + an auto-focused input field + `Cancel` / `Send`.
 *  - **END**: final text, the input field is removed from the tree, single `OK`.
 *
 * While [UssdUiState.isLoading] a spinner overlays the action row and freezes input.
 */
@Composable
fun UssdDialog(
    uiState: UssdUiState,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    onAcknowledge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isClosed = uiState.isSessionClosed
    var input by rememberSaveable(uiState.activeSessionId, uiState.menuText) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    // Auto-focus the keyboard whenever an open (CON) menu is shown and idle.
    LaunchedEffect(uiState.menuText, isClosed, uiState.isLoading) {
        if (!isClosed && !uiState.isLoading) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        color = SimulatorColors.DialogSurface,
        shadowElevation = 12.dp,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            if (uiState.exceedsGsmLimit) {
                GsmWarningChip(length = uiState.menuText.length)
            }

            Text(
                text = uiState.menuText.ifBlank { if (isClosed) "Session ended." else "" },
                color = SimulatorColors.DialogText,
                fontFamily = FontFamily.Monospace,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
            )

            // CON state owns the input field; END state removes it entirely.
            if (!isClosed) {
                Spacer(Modifier.padding(top = 14.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    enabled = !uiState.isLoading,
                    singleLine = true,
                    placeholder = {
                        Text(
                            "Enter response",
                            color = SimulatorColors.DialogText.copy(alpha = 0.45f),
                            fontFamily = FontFamily.Monospace,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    // The dialog card is light but the app's color scheme is dark, so the
                    // field's text/container colours must be set explicitly or the input is
                    // invisible (near-white text on a near-white field).
                    textStyle = TextStyle(
                        color = SimulatorColors.DialogText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SimulatorColors.DialogText,
                        unfocusedTextColor = SimulatorColors.DialogText,
                        disabledTextColor = SimulatorColors.DialogText.copy(alpha = 0.5f),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedBorderColor = SimulatorColors.DialogAction,
                        unfocusedBorderColor = SimulatorColors.DialogDivider,
                        cursorColor = SimulatorColors.DialogAction,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }

            Spacer(Modifier.padding(top = 8.dp))
            HorizontalDivider(color = SimulatorColors.DialogDivider)

            Box(modifier = Modifier.fillMaxWidth()) {
                ActionRow(
                    isClosed = isClosed,
                    isLoading = uiState.isLoading,
                    onCancel = onCancel,
                    onSend = { onSubmit(input.trim()) },
                    onOk = onAcknowledge,
                )
                if (uiState.isLoading) {
                    // Freeze interaction with a spinner over the controls.
                    Box(
                        modifier = Modifier
                            .matchActionRowAndCenter()
                            .background(SimulatorColors.DialogSurface.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = SimulatorColors.DialogAction,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionRow(
    isClosed: Boolean,
    isLoading: Boolean,
    onCancel: () -> Unit,
    onSend: () -> Unit,
    onOk: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = if (isClosed) Arrangement.End else Arrangement.SpaceBetween,
    ) {
        if (isClosed) {
            DialogButton(text = "OK", enabled = !isLoading, onClick = onOk)
        } else {
            DialogButton(text = "Cancel", enabled = !isLoading, onClick = onCancel)
            DialogButton(text = "Send", enabled = !isLoading, onClick = onSend)
        }
    }
}

@Composable
private fun DialogButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(
            text = text.uppercase(),
            color = if (enabled) SimulatorColors.DialogAction else SimulatorColors.DialogDivider,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun GsmWarningChip(length: Int) {
    Surface(
        color = SimulatorColors.StatusWarning.copy(alpha = 0.18f),
        modifier = Modifier.padding(bottom = 10.dp),
    ) {
        Text(
            text = "⚠ $length chars — exceeds 160 GSM single-packet limit",
            color = Color(0xFF8A6D00),
            fontSize = 11.sp,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

/** Sizing helper so the spinner box mirrors the action row footprint. */
private fun Modifier.matchActionRowAndCenter(): Modifier = this.fillMaxWidth()
