package com.iden.ussdsandbox.data.parser

import com.iden.ussdsandbox.domain.model.UssdContext
import okhttp3.FormBody
import okhttp3.Request

/**
 * Africa's Talking dialect.
 *
 * Outbound: `application/x-www-form-urlencoded`, accumulating every keystroke as
 * an asterisk-separated string in the `text` field, e.g. `text=1*2*400`.
 *
 * Inbound: a `CON ` prefix keeps the session open, an `END ` prefix closes it.
 * The prefix and its immediate trailing whitespace are stripped; identical
 * sequences appearing later in the body (e.g. "Continental") are left intact
 * because matching is anchored at index 0 only.
 */
class AfricasTalkingParser : UssdResponseParser {

    override fun parseResponse(rawBody: String): Pair<String, Boolean> {
        val body = rawBody.trimStart()
        stripAnchoredPrefix(body, "CON")?.let { return it to false }
        stripAnchoredPrefix(body, "END")?.let { return it to true }
        // No recognised prefix: treat as a malformed/closed exchange rather than
        // hanging the dialog waiting for input the gateway cannot interpret.
        return body.trim() to true
    }

    override fun buildRequestBody(baseUrl: String, context: UssdContext, currentInput: String): Request {
        val text = context.accumulatedInputs.joinToString("*")
        val form = FormBody.Builder()
            .add("sessionId", context.sessionId)
            .add("phoneNumber", context.phoneNumber)
            .add("networkCode", context.networkCode)
            .add("serviceCode", context.serviceCode)
            .add("text", text)
            .build()
        return Request.Builder()
            .url(baseUrl)
            .post(form)
            .build()
    }

    /**
     * If [body] begins with [keyword] (case-insensitive) followed by whitespace
     * or end-of-string, returns the remainder with that leading whitespace
     * trimmed. Otherwise null — so "CONTINENTAL" is never mistaken for a prefix.
     */
    private fun stripAnchoredPrefix(body: String, keyword: String): String? {
        if (body.length < keyword.length) return null
        if (!body.regionMatches(0, keyword, 0, keyword.length, ignoreCase = true)) return null
        val rest = body.substring(keyword.length)
        if (rest.isNotEmpty() && !rest[0].isWhitespace()) return null
        return rest.trimStart()
    }
}
