package com.bricks.triggernote.model
enum class RuntimeMode { LOCAL_GGUF, BYOT_OPENAI }
data class PromptAction(val id: String, val trigger: String, val label: String, val systemPrompt: String)
data class AppSettings(
    val mode: RuntimeMode = RuntimeMode.LOCAL_GGUF,
    val localEndpoint: String = "http://127.0.0.1:8080/v1/chat/completions",
    val localModel: String = "qwen2.5:0.5b",
    val remoteEndpoint: String = "https://api.openai.com/v1/chat/completions",
    val remoteModel: String = "gpt-4o-mini",
    val apiKey: String = "",
    val timeoutMs: Int = 30_000,
    val actions: List<PromptAction> = defaultActions()
) {
    companion object {
        fun defaultActions() = listOf(
            PromptAction("summarize", "#summarize", "Summarize", "Summarize concisely in the same language. Output final text only."),
            PromptAction("fix", "#fix", "Fix Grammar", "Fix spelling, grammar, and punctuation. Output final text only."),
            PromptAction("bullets", "#bullets", "Bullet Points", "Convert into crisp bullet points in the same language. Output final text only."),
            PromptAction("translate_en", "#en", "Translate EN", "Translate into clear natural English. Output final text only.")
        )
    }
}
