package com.iden.ussdsandbox.data.parser

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.iden.ussdsandbox.domain.model.UssdContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Airtel Developer Hub dialect (JSON).
 *
 * Outbound: `application/json`, sending the latest keystroke in `input`.
 *
 * Inbound: text is read from `message`; `sessionAction` drives lifecycle —
 * `KEEP_ALIVE` keeps the session open, `CLOSE` ends it.
 */
class AirtelDirectParser(private val gson: Gson = Gson()) : UssdResponseParser {

    override fun parseResponse(rawBody: String): Pair<String, Boolean> {
        val obj = JsonParser.parseString(rawBody).asJsonObject
        val text = obj.firstString("message", "displayText").orEmpty()
        val action = obj.optString("sessionAction")?.uppercase()
        val closed = action == "CLOSE"
        return text to closed
    }

    override fun buildRequestBody(baseUrl: String, context: UssdContext, currentInput: String): Request {
        val payload = JsonObject().apply {
            addProperty("sessionId", context.sessionId)
            addProperty("msisdn", context.phoneNumber)
            addProperty("networkCode", context.networkCode)
            addProperty("serviceCode", context.serviceCode)
            addProperty("newSession", context.isNewSession)
            addProperty("input", currentInput)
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
    }
}
