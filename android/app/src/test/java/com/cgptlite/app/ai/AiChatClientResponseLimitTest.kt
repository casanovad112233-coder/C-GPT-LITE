package com.cgptlite.app.ai

import java.io.ByteArrayInputStream
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AiChatClientResponseLimitTest {
    @Test
    fun acceptsResponseAtByteLimit() {
        val body = "ok".toByteArray(Charsets.UTF_8)
        assertEquals("ok", readUtf8Bounded(ByteArrayInputStream(body), maxBytes = body.size))
    }

    @Test
    fun rejectsResponseAboveByteLimitBeforeAccumulatingIt() {
        val body = "oversized".toByteArray(Charsets.UTF_8)
        assertThrows(IOException::class.java) {
            readUtf8Bounded(ByteArrayInputStream(body), maxBytes = body.size - 1)
        }
    }

    @Test
    fun handlesMissingErrorStreamAsEmptyBody() {
        assertEquals("", readUtf8Bounded(null))
    }
}
