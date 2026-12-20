package com.cgptlite.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class AiChatTurn(val role: String, val content: String)
data class AiKnowledgeContext(val title: String, val content: String)
data class AiChatResult(val answer: String, val model: String, val inputTokens: Int, val outputTokens: Int)

/**
 * Keeps Android requests inside the backend's documented validation limits.
 * Oldest conversation turns and excess note text are omitted first; source notes
 * and the on-device conversation state are not modified.
 */
object AiRequestBounds {
    const val MAX_MESSAGES = 32
    const val MAX_MESSAGE_CHARS = 16_000
    const val MAX_CONVERSATION_CHARS = 48_000
    const val MAX_KNOWLEDGE_ITEMS = 5
    const val MAX_KNOWLEDGE_TITLE_CHARS = 200
    const val MAX_KNOWLEDGE_ITEM_CHARS = 4_000
    const val MAX_KNOWLEDGE_TOTAL_CHARS = 12_000

    fun messages(input: List<AiChatTurn>): List<AiChatTurn> {
        require(input.isNotEmpty()) { "A conversation needs at least one message." }
        val selected = mutableListOf<AiChatTurn>()
        var totalChars = 0
        for (turn in input.asReversed()) {
            if (turn.content.length > MAX_MESSAGE_CHARS) {
                require(selected.isEmpty()) {
                    "Each conversation message must be at most $MAX_MESSAGE_CHARS characters."
                }
                throw IllegalArgumentException(
                    "Each conversation message must be at most $MAX_MESSAGE_CHARS characters."
                )
            }
            if (selected.size >= MAX_MESSAGES || totalChars + turn.content.length > MAX_CONVERSATION_CHARS) {
                break
            }
            selected.add(0, turn)
            totalChars += turn.content.length
        }
        return selected
    }

    fun knowledge(input: List<AiKnowledgeContext>): List<AiKnowledgeContext> {
        val selected = mutableListOf<AiKnowledgeContext>()
        var totalChars = 0
        for (item in input.take(MAX_KNOWLEDGE_ITEMS)) {
            val title = item.title.trim().take(MAX_KNOWLEDGE_TITLE_CHARS)
            val content = item.content.trim().take(MAX_KNOWLEDGE_ITEM_CHARS)
            if (title.isBlank() || content.isBlank()) continue

            val remaining = MAX_KNOWLEDGE_TOTAL_CHARS - totalChars
            if (remaining <= title.length) break
            val boundedContent = content.take(remaining - title.length)
            if (boundedContent.isBlank()) break

            selected += AiKnowledgeContext(title, boundedContent)
            totalChars += title.length + boundedContent.length
        }
        return selected
    }
}

private const val MAX_BACKEND_RESPONSE_CHARS = 1_000_000

private fun readBoundedResponse(stream: InputStream?, maxChars: Int): String {
    if (stream == null) return ""
    return stream.bufferedReader(Charsets.UTF_8).use { reader ->
        val output = StringBuilder()
        val buffer = CharArray(8_192)
        while (true) {
            val remaining = maxChars + 1 - output.length
            val count = reader.read(buffer, 0, minOf(buffer.size, remaining))
            if (count < 0) break
            output.append(buffer, 0, count)
            if (output.length > maxChars) {
                throw IOException("The backend response was too large.")
            }
        }
        output.toString()
    }
}

/** Calls the C~GPT-LITE API; the provider's API key remains on the server. */
class AiChatClient(private val connections: BackendConnectionStore) {
    suspend fun complete(
        messages: List<AiChatTurn>,
        tier: String = "default",
        knowledge: List<AiKnowledgeContext> = emptyList(),
        provider: String = "Claude"
    ): AiChatResult = withContext(Dispatchers.IO) {
        val boundedMessages = AiRequestBounds.messages(messages)
        val boundedKnowledge = AiRequestBounds.knowledge(knowledge)
        val connection = connections.current()
            ?: throw IOException("Connect your backend in AI Hub before starting a conversation.")
        val body = JSONObject().put("tier", tier).put("messages", JSONArray().apply {
            boundedMessages.forEach { put(JSONObject().put("role", it.role).put("content", it.content)) }
        }).put("knowledge_context", JSONArray().apply {
            boundedKnowledge.forEach { put(JSONObject().put("title", it.title).put("content", it.content)) }
        })
        val http = URL(connection.baseUrl + "/api/v1/chat").openConnection() as? HttpsURLConnection
            ?: throw IOException("Only HTTPS backend connections are supported.")
        try {
            http.instanceFollowRedirects = false
            http.requestMethod = "POST"
            http.connectTimeout = 10_000
            http.readTimeout = 65_000
            http.doOutput = true
            http.setRequestProperty("Authorization", "Bearer ${connection.bearerToken}")
            http.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            http.setRequestProperty("Accept", "application/json")
            http.setRequestProperty("X-CGPT-Provider", when (provider) {
                "Claude" -> "anthropic"
                "DeepSeek" -> "deepseek"
                "Z.AI GLM" -> "zai"
                else -> throw IOException("This AI provider is not implemented yet.")
            })
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val text = readBoundedResponse(stream, MAX_BACKEND_RESPONSE_CHARS)
            if (code !in 200..299) {
                val detail = runCatching { JSONObject(text).optString("detail") }.getOrNull()
                throw IOException(detail?.takeIf { it.isNotBlank() } ?: "Backend request failed (HTTP $code).")
            }
            val response = JSONObject(text)
            val usage = response.optJSONObject("usage") ?: JSONObject()
            val answer = response.optString("answer").trim()
            if (answer.isBlank()) throw IOException("The backend returned an empty answer.")
            AiChatResult(answer, response.optString("model", "configured model"),
                usage.optInt("input_tokens", 0).coerceAtLeast(0),
                usage.optInt("output_tokens", 0).coerceAtLeast(0))
        } finally {
            http.disconnect()
        }
    }
}
