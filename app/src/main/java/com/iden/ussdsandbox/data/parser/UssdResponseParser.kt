package com.iden.ussdsandbox.data.parser

import com.iden.ussdsandbox.domain.model.UssdContext
import okhttp3.Request

/**
 * Strategy contract isolating per-gateway serialisation from the rest of the app.
 *
 * Implementations translate the unified [UssdContext] into a wire-format request
 * and collapse a raw response body back into the two pieces of state the UI cares
 * about: the text to display and whether the session has ended.
 */
sealed interface UssdResponseParser {

    /** @return Pair(menuText, isSessionClosed). May throw on malformed payloads. */
    fun parseResponse(rawBody: String): Pair<String, Boolean>

    /** Compiles a ready-to-fire OkHttp request for the given step. */
    fun buildRequestBody(baseUrl: String, context: UssdContext, currentInput: String): Request
}
