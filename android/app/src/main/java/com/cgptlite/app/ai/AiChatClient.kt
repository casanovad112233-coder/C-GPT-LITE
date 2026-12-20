package com.cgptlite.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class AiChatTurn(val role: String, val content: String)
data class AiKnowledgeContext(val title: String, val content: String)
data class AiChatResult(val answer: String, val model: String, val inputTokens: Int, val outputTokens: Int)

/**
 * Reads a response without allowing an untrusted peer to allocate an unbounded
 * response buffer. The limit is measured in bytes, before UTF-8 decoding.
 */
internal fun readUtf8Bounded(input: InputStream?, maxBytes: Int = 1_000_000): String {
    require(maxBytes > 0) { "The response byte limit must be positive." }
    if (input == null) return ""
    input.use { stream ->
        val output = ByteArrayOutputStream(minOf(maxBytes, 8_192))
        val buffer = ByteArray(8_192)
        var total = 0
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            if (count > maxBytes - total) {
                throw IOException("The backend response was too large.")
            }
            output.write(buffer, 0, count)
            total += count
        }
        return String(output.toByteArray(), Charsets.UTF_8)
    }
}

/** Calls the C~GPT-LITE API; the provider's API key remains on the server. */
class AiChatClient(private val connections: BackendConnectionStore) {
    suspend fun complete(
        messages: List<AiChatTurn>,
        tier: String = "default",
        knowledge: List<AiKnowledgeContext> = emptyList()
    ): AiChatResult = withContext(Dispatchers.IO) {
        require(messages.isNotEmpty() && messages.size <= 32) { "Conversation is too long. Start a new chat." }
        val connection = connections.current()
            ?: throw IOException("Connect your backend in AI Hub before starting a conversation.")
        val body = JSONObject().put("tier", tier).put("messages", JSONArray().apply {
            messages.forEach { put(JSONObject().put("role", it.role).put("content", it.content)) }
        }).put("knowledge_context", JSONArray().apply {
            knowledge.take(5).forEach { put(JSONObject().put("title", it.title).put("content", it.content)) }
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
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val text = readUtf8Bounded(stream)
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
