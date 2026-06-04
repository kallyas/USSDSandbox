package com.iden.ussdsandbox.domain.model

/**
 * One frame in the time-travel debugging stack. Captures the rendered
 * [uiState] alongside the exact accumulated inputs that produced it, so a tester
 * can rewind to this point and branch with a different keystroke.
 */
data class SessionSnapshot(
    val stepIndex: Int,
    val inputs: List<String>,
    val uiState: UssdUiState,
    /** The keystroke the user submitted to *reach* this frame (null for the dial). */
    val triggeringInput: String?,
)
