package com.iden.ussdsandbox.data.parser

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.iden.ussdsandbox.domain.model.CustomParserConfig
import com.iden.ussdsandbox.domain.model.UssdContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Fully configuration-driven parser for bespoke gateways. Behaviour is dictated
 * entirely by [CustomParserConfig] supplied from the HUD, so a developer can
 * target arbitrary JSON keys or a raw-text/regex format without a code change.
 */
class CustomParser(
    private val config: CustomParserConfig,
    private val gson: Gson = Gson(),
) : UssdResponseParser {

    override fun parseResponse(rawBody: String): Pair<String, Boolean> =
        if (config.asJson) parseJson(rawBody) else parseRaw(rawBody)

    private fun parseJson(rawBody: String): Pair<String, Boolean> {
        val obj = JsonParser.parseString(rawBody).asJsonObject
        val text = obj.optString(config.messageKey).orEmpty()
        val status = obj.optString(config.statusKey)?.uppercase()
        val closed = status != null && status in closeValueSet
        return text to closed
    }

    private fun parseRaw(rawBody: String): Pair<String, Boolean> {
        val body = rawBody.trim()
        val closed = config.closeRegex.toRegexOrNull()?.containsMatchIn(body) ?: false
        val stripped = config.stripRegex.toRegexOrNull()?.replaceFirst(body, "")?.trimStart() ?: body
        return stripped to closed
    }

    override fun buildRequestBody(baseUrl: String, context: UssdContext, currentInput: String): Request {
        val builder = Request.Builder().url(baseUrl)
        return if (config.jsonAsRequest) {
            val payload = JsonObject().apply {
                addProperty("sessionId", context.sessionId)
                addProperty("msisdn", context.phoneNumber)
                addProperty("networkCode", context.networkCode)
                addProperty("serviceCode", context.serviceCode)
                addProperty("text", context.accumulatedInputs.joinToString("*"))
                addProperty("input", currentInput)
            }
            builder.post(gson.toJson(payload).toRequestBody(JSON)).build()
        } else {
            val form = FormBody.Builder()
                .add("sessionId", context.sessionId)
                .add("phoneNumber", context.phoneNumber)
                .add("networkCode", context.networkCode)
                .add("serviceCode", context.serviceCode)
                .add("text", context.accumulatedInputs.joinToString("*"))
                .build()
            builder.post(form).build()
        }
    }

    private val closeValueSet: Set<String> =
        config.closeValues.split(",").map { it.trim().uppercase() }.filter { it.isNotEmpty() }.toSet()

    private fun String.toRegexOrNull(): Regex? =
        if (isBlank()) null else runCatching { Regex(this) }.getOrNull()

    private companion object {
        val JSON = "application/json; charset=utf-8".toMediaType()
    }
}
