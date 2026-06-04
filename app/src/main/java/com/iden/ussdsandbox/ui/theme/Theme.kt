package com.iden.ussdsandbox.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * A fixed dark scheme. The simulator deliberately controls its own surface
 * colours (bright device canvas vs. charcoal HUD via [SimulatorColors]), so
 * dynamic/system theming is intentionally disabled for visual consistency.
 */
private val SimulatorScheme = darkColorScheme(
    primary = SimulatorColors.HudAccent,
    onPrimary = SimulatorColors.DeviceFrame,
    background = SimulatorColors.CanvasBackground,
    surface = SimulatorColors.HudSurface,
    onSurface = SimulatorColors.HudTextPrimary,
    error = SimulatorColors.StatusError,
)

@Composable
fun USSDSandboxTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SimulatorScheme,
        typography = Typography,
        content = content,
    )
}
