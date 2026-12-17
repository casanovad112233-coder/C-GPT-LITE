package com.cgptlite.app.home

data class HomeTask(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val isCompleted: Boolean
)

data class ResearchMission(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val status: String
)

data class KnowledgeNote(
    val id: Long,
    val title: String,
    val body: String,
    val updatedAt: Long
)

object HomeTaskValidation {
    const val MAX_TITLE_LENGTH = 200

    fun normalizeTitle(raw: String): String? {
        val title = raw.trim()
        return title.takeIf { it.isNotEmpty() && it.length <= MAX_TITLE_LENGTH }
    }
}
