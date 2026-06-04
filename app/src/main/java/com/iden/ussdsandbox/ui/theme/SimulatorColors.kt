package com.iden.ussdsandbox.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Fixed palette for the two visually distinct surfaces: the bright "device
 * canvas" where the USSD dialog lives, and the strict dark-mode developer HUD.
 */
object SimulatorColors {
    // Device canvas
    val CanvasBackground = Color(0xFF263238)
    val DeviceFrame = Color(0xFF11171A)
    val DeviceScreen = Color(0xFFECEFF1)
    val DialogSurface = Color(0xFFF5F5F5)
    val DialogText = Color(0xFF1A1A1A)
    val DialogDivider = Color(0xFFCFCFCF)
    val DialogAction = Color(0xFF1565C0)

    // Developer HUD (charcoal dark mode)
    val HudBackground = Color(0xFF15181C)
    val HudSurface = Color(0xFF1E2228)
    val HudSurfaceElevated = Color(0xFF272C34)
    val HudBorder = Color(0xFF333A43)
    val HudTextPrimary = Color(0xFFF5F7FA)
    val HudTextSecondary = Color(0xFF9AA4B0)
    val HudAccent = Color(0xFF4FC3F7)

    // Status colour-coding
    val StatusSuccess = Color(0xFF4CAF50)
    val StatusWarning = Color(0xFFFFB300)
    val StatusError = Color(0xFFE53935)
}
