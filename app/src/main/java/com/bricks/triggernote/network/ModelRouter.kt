package com.bricks.triggernote.network
import com.bricks.triggernote.model.*
import kotlinx.coroutines.*
import org.json.*
import java.io.*
import java.net.*
object ModelRouter {
    suspend fun transform(s: AppSettings, a: PromptAction, input: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val (url, model, key) = when (s.mode) {
                RuntimeMode.LOCAL_GGUF -> Triple(s.localEndpoint, s.localModel, null)
                RuntimeMode.BYOT_OPENAI -> Triple(s.remoteEndpoint, s.remoteModel, s.apiKey.takeIf { it.isNotBlank() })
            }
            val msgs = JSONArray().put(JSONObject().put("role", "system").put("content", a.systemPrompt)).put(JSONObject().put("role", "user").put("content", input))
            val body = JSONObject().put("model", model).put("messages", msgs).put("temperature", 0.2).toString()
            val c = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"; connectTimeout = 10_000; readTimeout = s.timeoutMs; doOutput = true
                setRequestProperty("Content-Type", "application/json")
                key?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            val raw = try {
                OutputStreamWriter(c.outputStream, Charsets.UTF_8).use { it.write(body) }
                val code = c.responseCode
                val stream = if (code in 200..299) c.inputStream else c.errorStream
                val txt = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
                if (code !in 200..299) error("HTTP $code: $txt")
                txt
            } finally { c.disconnect() }
            val first = JSONObject(raw).optJSONArray("choices")?.optJSONObject(0) ?: error("Missing choices")
            (first.optJSONObject("message")?.optString("content") ?: first.optString("text")).trim().ifEmpty { error("Empty output") }
        }
    }
}
