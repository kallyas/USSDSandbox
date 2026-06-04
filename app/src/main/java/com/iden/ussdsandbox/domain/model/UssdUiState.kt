package com.iden.ussdsandbox.domain.model

/**
 * The single, immutable source of truth for the simulated USSD dialog.
 *
 * Regardless of which [ProtocolStrategy] produced the underlying payload, every
 * gateway response is normalised into this one shape before it reaches the UI.
 */
data class UssdUiState(
    val menuText: String = "",
    val isSessionClosed: Boolean = false,
    val isLoading: Boolean = false,
    val activeSessionId: String? = null,
    val inputHistory: List<String> = emptyList(),
    val errorMessage: String? = null,
) {
    /** True when a dialog should currently be visible on the device canvas. */
    val isSessionActive: Boolean
        get() = activeSessionId != null

    /** GSM 7-bit single packet limit; menus longer than this need concatenation. */
    val exceedsGsmLimit: Boolean
        get() = menuText.length > GSM_SINGLE_PACKET_LIMIT

    companion object {
        const val GSM_SINGLE_PACKET_LIMIT = 160
    }
}
