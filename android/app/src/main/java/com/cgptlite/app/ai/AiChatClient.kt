package com.cgptlite.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class AiChatTurn(val role: String, val content: String)
data class AiKnowledgeContext(val title: String, val content: String)
data class AiChatResult(val answer: String, val model: String, val inputTokens: Int, val outputTokens: Int)

/** Calls the C~GPT-LITE API; the provider's API key remains on the server. */
class AiChatClient(private val connections: BackendConnectionStore) {
    suspend fun complete(
        messages: List<AiChatTurn>,
        tier: String = "default",
        knowledge: List<AiKnowledgeContext> = emptyList(),
        provider: String = "Claude"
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
            http.setRequestProperty("X-CGPT-Provider", when (provider) {
                "Claude" -> "anthropic"
                "DeepSeek" -> "deepseek"
                "Z.AI GLM" -> "zai"
                else -> throw IOException("This AI provider is not implemented yet.")
            })
            http.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (text.length > 1_000_000) throw IOException("The backend response was too large.")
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
