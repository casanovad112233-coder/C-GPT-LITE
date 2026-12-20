package com.cgptlite.app.ai

import com.cgptlite.app.home.KnowledgeNote
import java.util.Locale

/** Small, deterministic on-device lexical retrieval. It sends only the top matching notes. */
object KnowledgeContextRetriever {
    private val ignored = setOf("the", "and", "for", "with", "that", "this", "from", "what", "when", "where", "which", "have", "does", "about", "into", "your", "you", "are", "was", "were", "how", "can", "could", "would", "should")

    fun retrieve(query: String, notes: List<KnowledgeNote>, limit: Int = 5): List<AiKnowledgeContext> {
        if (limit <= 0) return emptyList()
        val terms = tokens(query).filterNot { it in ignored }.toSet()
        if (terms.isEmpty()) return emptyList()
        return notes.mapNotNull { note ->
            val score = tokens(note.title).count { it in terms } * 3 + tokens(note.body).count { it in terms }
            if (score == 0) null else score to note
        }.sortedWith(compareByDescending<Pair<Int, KnowledgeNote>> { it.first }
            .thenByDescending { it.second.updatedAt }.thenBy { it.second.id })
            .take(limit.coerceAtMost(5))
            .map { (_, note) -> AiKnowledgeContext(note.title.take(200), note.body.take(4_000)) }
    }

    private fun tokens(value: String): List<String> =
        Regex("[\\p{L}\\p{N}]{3,}").findAll(value.lowercase(Locale.ROOT)).map { it.value }.toList()
}
