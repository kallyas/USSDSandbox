package com.iden.ussdsandbox.data.repository

import com.iden.ussdsandbox.data.network.HttpExchange
import com.iden.ussdsandbox.data.network.UssdNetworkClient
import com.iden.ussdsandbox.data.parser.UssdParserFactory
import com.iden.ussdsandbox.domain.model.SimulatorSettings
import com.iden.ussdsandbox.domain.model.TraceLevel
import com.iden.ussdsandbox.domain.model.TraceLog
import com.iden.ussdsandbox.domain.model.UssdContext
import com.iden.ussdsandbox.domain.model.UssdUiState
import java.util.concurrent.atomic.AtomicLong

/**
 * Orchestrates a single USSD step end-to-end: pick the strategy, compile the
 * request, fire it through the resilient client, then normalise whatever comes
 * back (success, HTTP error, transport failure or unparseable payload) into a
 * crash-proof [StepOutcome].
 */
class UssdRepository(
    private val networkClient: UssdNetworkClient,
    private val parserFactory: UssdParserFactory,
) {
    private val traceIds = AtomicLong(0)

    suspend fun executeStep(
        settings: SimulatorSettings,
        context: UssdContext,
        currentInput: String,
    ): StepOutcome {
        val parser = parserFactory.create(settings.strategy, settings.customConfig)
        val request = parser.buildRequestBody(settings.targetUrl, context, currentInput)
        val exchange = networkClient.execute(request, settings.syntheticLatencyMs, settings.faultMode)

        // 1. Transport failure (timeout, refused, simulated socket drop).
        if (exchange.isTransportFailure) {
            return failure(settings, exchange, GENERIC_NETWORK_ERROR)
        }
        // 2. Non-2xx HTTP status (real 500 or injected fault code).
        if (!exchange.isHttpSuccess) {
            return failure(settings, exchange, "Gateway returned HTTP ${exchange.statusCode}.")
        }
        // 3. Parse — a malformed body must surface as an error, never a crash.
        val parsed = runCatching { parser.parseResponse(exchange.responseBody) }
            .getOrElse { return failure(settings, exchange, "Unreadable gateway payload.") }

        val (menuText, closed) = parsed
        val level = if (menuText.length > UssdUiState.GSM_SINGLE_PACKET_LIMIT) {
            TraceLevel.WARNING
        } else {
            TraceLevel.SUCCESS
        }
        return StepOutcome(
            menuText = menuText,
            isSessionClosed = closed,
            trace = exchange.toTrace(settings, level, errorDetail = null),
        )
    }

    private fun failure(
        settings: SimulatorSettings,
        exchange: HttpExchange,
        message: String,
    ): StepOutcome = StepOutcome(
        menuText = "",
        isSessionClosed = false,
        trace = exchange.toTrace(
            settings = settings,
            level = TraceLevel.ERROR,
            errorDetail = exchange.error?.stackTraceToString()
                ?: "HTTP ${exchange.statusCode}\n${exchange.responseBody}",
        ),
        errorMessage = message,
    )

    private fun HttpExchange.toTrace(
        settings: SimulatorSettings,
        level: TraceLevel,
        errorDetail: String?,
    ): TraceLog = TraceLog(
        id = traceIds.incrementAndGet(),
        timestampMillis = System.currentTimeMillis(),
        method = method,
        url = url,
        strategy = settings.strategy,
        requestHeaders = requestHeaders,
        requestBody = requestBody,
        responseStatus = statusCode,
        responseBody = responseBody,
        latencyMillis = latencyMillis,
        level = level,
        errorDetail = errorDetail,
    )

    private companion object {
        const val GENERIC_NETWORK_ERROR = "Connection problem or invalid MMI code"
    }
}
