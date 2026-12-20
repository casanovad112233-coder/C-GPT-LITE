package com.cgptlite.app.ai

import com.cgptlite.app.home.KnowledgeNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnowledgeContextRetrieverTest {
    @Test fun ranksTitleMatchesAboveBodyOnlyMatches() {
        val notes = listOf(
            KnowledgeNote(1, "Gardening", "Notes about growing plants.", 1),
            KnowledgeNote(2, "Travel", "Gardening tips for a trip.", 2)
        )
        assertEquals("Gardening", KnowledgeContextRetriever.retrieve("gardening", notes).first().title)
    }

    @Test fun excludesIrrelevantNotesAndCapsContextCount() {
        val notes = (1L..8L).map { KnowledgeNote(it, "Kotlin $it", "Compose Android architecture.", it) } +
            KnowledgeNote(20, "Unrelated", "Cooking recipes.", 20)
        val result = KnowledgeContextRetriever.retrieve("Kotlin Android Compose", notes, limit = 99)
        assertEquals(5, result.size)
        assertTrue(result.none { it.title == "Unrelated" })
    }

    @Test fun ignoresQueriesWithoutUsefulTerms() {
        val notes = listOf(KnowledgeNote(1, "The and", "This is for you.", 1))
        assertTrue(KnowledgeContextRetriever.retrieve("the and for", notes).isEmpty())
    }
}
