package com.iden.ussdsandbox.domain.model

/**
 * The immutable subscriber/session context handed to a [com.iden.ussdsandbox.data.parser.UssdResponseParser]
 * when compiling an outbound request.
 *
 * [accumulatedInputs] always contains every keystroke entered so far in the
 * session *including* the latest one. Cumulative protocols (Africa's Talking)
 * join the whole list; single-keystroke protocols (MTN / Airtel) read only the
 * `currentInput` argument passed alongside this context.
 */
data class UssdContext(
    val sessionId: String,
    val phoneNumber: String,
    val networkCode: String,
    val serviceCode: String,
    val accumulatedInputs: List<String>,
    val isNewSession: Boolean,
)
