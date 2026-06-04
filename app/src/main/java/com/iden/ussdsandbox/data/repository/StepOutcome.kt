package com.iden.ussdsandbox.data.repository

import com.iden.ussdsandbox.domain.model.TraceLog

/**
 * The result of one executed USSD step. Always carries a [trace] for the log
 * drawer. When [errorMessage] is non-null the step failed (network, HTTP or
 * payload) and [menuText] should be ignored.
 */
data class StepOutcome(
    val menuText: String,
    val isSessionClosed: Boolean,
    val trace: TraceLog,
    val errorMessage: String? = null,
) {
    val isError: Boolean get() = errorMessage != null
}
