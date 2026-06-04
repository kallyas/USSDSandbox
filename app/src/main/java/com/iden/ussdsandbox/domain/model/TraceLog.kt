package com.iden.ussdsandbox.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Severity colour-coding used by the developer HUD trace log. */
enum class TraceLevel { SUCCESS, WARNING, ERROR }

/**
 * One captured HTTP round-trip (or simulated fault) for the developer trace log.
 * Holds both the outbound and inbound payloads verbatim for deep-dive debugging.
 */
data class TraceLog(
    val id: Long,
    val timestampMillis: Long,
    val method: String,
    val url: String,
    val strategy: ProtocolStrategy,
    val requestHeaders: String,
    val requestBody: String,
    val responseStatus: Int?,
    val responseBody: String,
    val latencyMillis: Long,
    val level: TraceLevel,
    val errorDetail: String? = null,
) {
    val formattedTime: String
        get() = TIME_FORMAT.format(Date(timestampMillis))

    val statusLabel: String
        get() = responseStatus?.toString() ?: (errorDetail?.let { "ERR" } ?: "—")

    companion object {
        private val TIME_FORMAT = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    }
}
