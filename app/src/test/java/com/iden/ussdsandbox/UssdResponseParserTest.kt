package com.iden.ussdsandbox

import com.iden.ussdsandbox.data.parser.AfricasTalkingParser
import com.iden.ussdsandbox.data.parser.AirtelDirectParser
import com.iden.ussdsandbox.data.parser.CustomParser
import com.iden.ussdsandbox.data.parser.MtnDirectParser
import com.iden.ussdsandbox.domain.model.CustomParserConfig
import com.iden.ussdsandbox.domain.model.UssdContext
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UssdResponseParserTest {

    private val context = UssdContext(
        sessionId = "SESS_123",
        phoneNumber = "256770000000",
        networkCode = "64110",
        serviceCode = "*123#",
        accumulatedInputs = listOf("1", "2", "400"),
        isNewSession = false,
    )

    // region Africa's Talking

    @Test
    fun at_conPrefix_keepsSessionOpen_andStrips() {
        val (text, closed) = AfricasTalkingParser().parseResponse("CON Enter PIN")
        assertEquals("Enter PIN", text)
        assertFalse(closed)
    }

    @Test
    fun at_endPrefix_closesSession_andStrips() {
        val (text, closed) = AfricasTalkingParser().parseResponse("END Thank you")
        assertEquals("Thank you", text)
        assertTrue(closed)
    }

    @Test
    fun at_isCaseInsensitive() {
        val (text, closed) = AfricasTalkingParser().parseResponse("con welcome")
        assertEquals("welcome", text)
        assertFalse(closed)
    }

    @Test
    fun at_doesNotStripPrefixInsideBody() {
        // "Continental" must survive untouched; only the anchored prefix is removed.
        val (text, closed) = AfricasTalkingParser().parseResponse("CON Welcome to Continental Transport")
        assertEquals("Welcome to Continental Transport", text)
        assertFalse(closed)
    }

    @Test
    fun at_buildsCumulativeAsteriskText() {
        val request = AfricasTalkingParser().buildRequestBody("http://x/ussd", context, "400")
        val body = request.bodyToString()
        assertTrue(body.contains("text=1*2*400"))
        assertTrue(body.contains("sessionId=SESS_123"))
        assertTrue(body.contains("networkCode=64110"))
    }

    // endregion

    // region MTN

    @Test
    fun mtn_requestActionKeepsOpen() {
        val (text, closed) = MtnDirectParser()
            .parseResponse("""{"ussdString":"Choose option","action":"REQUEST"}""")
        assertEquals("Choose option", text)
        assertFalse(closed)
    }

    @Test
    fun mtn_releaseActionCloses_andFallsBackToMessageKey() {
        val (text, closed) = MtnDirectParser()
            .parseResponse("""{"message":"Goodbye","action":"RELEASE"}""")
        assertEquals("Goodbye", text)
        assertTrue(closed)
    }

    @Test
    fun mtn_sendsOnlyLatestKeystroke() {
        val body = MtnDirectParser().buildRequestBody("http://x", context, "400").bodyToString()
        assertTrue(body.contains("\"ussdString\""))
        assertTrue(body.contains("400"))
        assertFalse(body.contains("1*2*400"))
    }

    // endregion

    // region Airtel

    @Test
    fun airtel_keepAliveStaysOpen_close_closes() {
        val parser = AirtelDirectParser()
        val open = parser.parseResponse("""{"message":"Pick","sessionAction":"KEEP_ALIVE"}""")
        val end = parser.parseResponse("""{"message":"Done","sessionAction":"CLOSE"}""")
        assertFalse(open.second)
        assertTrue(end.second)
        assertEquals("Pick", open.first)
        assertEquals("Done", end.first)
    }

    // endregion

    // region Custom

    @Test
    fun custom_jsonWithConfiguredKeys() {
        val config = CustomParserConfig(asJson = true, messageKey = "display", statusKey = "flow", closeValues = "DONE")
        val parser = CustomParser(config)
        val (text, closed) = parser.parseResponse("""{"display":"Hi","flow":"DONE"}""")
        assertEquals("Hi", text)
        assertTrue(closed)
    }

    @Test
    fun custom_rawTextRegex() {
        val config = CustomParserConfig(asJson = false)
        val parser = CustomParser(config)
        val (text, closed) = parser.parseResponse("END Session over")
        assertEquals("Session over", text)
        assertTrue(closed)
    }

    // endregion

    private fun okhttp3.Request.bodyToString(): String {
        val buffer = Buffer()
        body?.writeTo(buffer)
        return buffer.readUtf8()
    }
}
