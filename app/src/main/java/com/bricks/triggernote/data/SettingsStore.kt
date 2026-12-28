package com.bricks.triggernote.data
import android.content.Context
import com.bricks.triggernote.model.*
import org.json.*
class SettingsStore(ctx: Context) {
    private val p = ctx.getSharedPreferences("triggernote_prefs", Context.MODE_PRIVATE)
    fun load(): AppSettings {
        val d = AppSettings()
        val mode = runCatching { RuntimeMode.valueOf(p.getString("mode", d.mode.name) ?: d.mode.name) }.getOrDefault(RuntimeMode.LOCAL_GGUF)
        val actions = p.getString("actions_json", null)?.let(::parse)?.ifEmpty { null } ?: AppSettings.defaultActions()
        return AppSettings(mode, p.getString("local_endpoint", d.localEndpoint) ?: d.localEndpoint, p.getString("local_model", d.localModel) ?: d.localModel, p.getString("remote_endpoint", d.remoteEndpoint) ?: d.remoteEndpoint, p.getString("remote_model", d.remoteModel) ?: d.remoteModel, p.getString("api_key", d.apiKey) ?: d.apiKey, p.getInt("timeout_ms", d.timeoutMs).coerceIn(5_000, 120_000), actions)
    }
    fun save(s: AppSettings) {
        val arr = JSONArray().apply { s.actions.forEach { put(JSONObject().put("id", it.id).put("trigger", it.trigger).put("label", it.label).put("systemPrompt", it.systemPrompt)) } }
        p.edit().putString("mode", s.mode.name).putString("local_endpoint", s.localEndpoint.trim()).putString("local_model", s.localModel.trim()).putString("remote_endpoint", s.remoteEndpoint.trim()).putString("remote_model", s.remoteModel.trim()).putString("api_key", s.apiKey.trim()).putInt("timeout_ms", s.timeoutMs).putString("actions_json", arr.toString()).apply()
    }
    private fun parse(raw: String): List<PromptAction> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val t = o.optString("trigger").trim(); val pr = o.optString("systemPrompt").trim()
                if (t.isNotEmpty() && pr.isNotEmpty()) add(PromptAction(o.optString("id", "a_$i"), if (t.startsWith("#")) t else "#$t", o.optString("label", t), pr))
            }
        }
    }.getOrDefault(emptyList())
}
