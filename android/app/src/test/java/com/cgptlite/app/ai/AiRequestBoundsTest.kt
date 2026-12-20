package com.cgptlite.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRequestBoundsTest {
    @Test
    fun messagesKeepNewestTurnsWithinBackendLimits() {
        val input = (0..3).map { index ->
            AiChatTurn(if (index % 2 == 0) "user" else "assistant", "turn-$index:" + "x".repeat(15_990))
        } + AiChatTurn("user", "latest")

        val bounded = AiRequestBounds.messages(input)

        assertTrue(bounded.size <= AiRequestBounds.MAX_MESSAGES)
        assertTrue(bounded.sumOf { it.content.length } <= AiRequestBounds.MAX_CONVERSATION_CHARS)
        assertEquals("latest", bounded.last().content)
        assertFalse(bounded.any { it.content.startsWith("turn-0:") })
    }

    @Test
    fun messagesDropOversizedStaleTurnsWhenRecentTurnsAreValid() {
        val input = listOf(
            AiChatTurn("user", "x".repeat(AiRequestBounds.MAX_MESSAGE_CHARS + 1)),
            AiChatTurn("assistant", "recent answer"),
            AiChatTurn("user", "latest")
        )

        val bounded = AiRequestBounds.messages(input)

        assertEquals(listOf("recent answer", "latest"), bounded.map { it.content })
    }

    @Test
    fun messagesRejectAnySingleTurnOverBackendLimit() {
        val input = listOf(AiChatTurn("user", "x".repeat(AiRequestBounds.MAX_MESSAGE_CHARS + 1)))

        try {
            AiRequestBounds.messages(input)
            throw AssertionError("Expected an oversized message to be rejected.")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("16,000"))
        }
    }

    @Test
    fun knowledgeContextStaysWithinItemAndAggregateLimits() {
        val input = (1..5).map { index ->
            AiKnowledgeContext("Note $index", "x".repeat(AiRequestBounds.MAX_KNOWLEDGE_ITEM_CHARS))
        }

        val bounded = AiRequestBounds.knowledge(input)

        assertTrue(bounded.size <= AiRequestBounds.MAX_KNOWLEDGE_ITEMS)
        assertTrue(bounded.all { it.title.length <= AiRequestBounds.MAX_KNOWLEDGE_TITLE_CHARS })
        assertTrue(bounded.all { it.content.length <= AiRequestBounds.MAX_KNOWLEDGE_ITEM_CHARS })
        assertTrue(bounded.sumOf { it.title.length + it.content.length } <= AiRequestBounds.MAX_KNOWLEDGE_TOTAL_CHARS)
        assertEquals(input.first().title, bounded.first().title)
    }
}
