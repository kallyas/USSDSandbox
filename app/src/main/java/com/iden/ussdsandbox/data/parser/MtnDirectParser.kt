package com.iden.ussdsandbox.data.parser

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.iden.ussdsandbox.domain.model.UssdContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * MTN NextGen SDP dialect (JSON).
 *
 * Outbound: `application/json`, sending only the latest single keystroke in the
 * `ussdString` field.
 *
 * Inbound: text is read from `ussdString` or `message`; the `action` field drives
 * lifecycle — `REQUEST`/`CONTINUE` keep the session open, `RESPONSE`/`RELEASE`
 * close it.
 */
class MtnDirectParser(private val gson: Gson = Gson()) : UssdResponseParser {

    override fun parseResponse(rawBody: String): Pair<String, Boolean> {
        val obj = JsonParser.parseString(rawBody).asJsonObject
        val text = obj.firstString("ussdString", "message").orEmpty()
        val action = obj.optString("action")?.uppercase()
        val closed = action in CLOSING_ACTIONS
        return text to closed
    }

    override fun buildRequestBody(baseUrl: String, context: UssdContext, currentInput: String): Request {
        val payload = JsonObject().apply {
            addProperty("sessionId", context.sessionId)
            addProperty("msisdn", context.phoneNumber)
            addProperty("networkCode", context.networkCode)
            addProperty("serviceCode", context.serviceCode)
            addProperty("newSession", context.isNewSession)
            addProperty("ussdString", currentInput)
        }
        val body = gson.toJson(payload).toRequestBody(JSON)
        return Request.Builder()
            .url(baseUrl)
            .post(body)
            .header("Accept", "application/json")
            .build()
    }

    private companion object {
        val JSON = "application/json; charset=utf-8".toMediaType()
        val CLOSING_ACTIONS = setOf("RESPONSE", "RELEASE")
    }
}
