package com.cubern.launcher.feature.ai

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.cubern.launcher.path.GLOBAL_CLIENT
import com.cubern.launcher.setting.launcherMMKV

/** Cubernai：AI 助手，支持自定义 OpenAI 兼容 API 服务商 */
object Cubernai {
    private const val KEY_API_URL = "cubernai_api_url"
    private const val KEY_API_KEY = "cubernai_api_key"
    private const val KEY_MODEL = "cubernai_model"
    private const val DEFAULT_URL = "https://api.openai.com/v1/chat/completions"

    fun getApiUrl(): String = launcherMMKV().getString(KEY_API_URL, null) ?: DEFAULT_URL
    fun getApiKey(): String = launcherMMKV().getString(KEY_API_KEY, null) ?: ""
    fun getModel(): String = launcherMMKV().getString(KEY_MODEL, null) ?: "gpt-3.5-turbo"
    fun isConfigured(): Boolean = getApiKey().isNotBlank()

    fun setConfig(url: String, key: String, model: String) {
        launcherMMKV().putString(KEY_API_URL, url.ifBlank { DEFAULT_URL })
        launcherMMKV().putString(KEY_API_KEY, key)
        launcherMMKV().putString(KEY_MODEL, model.ifBlank { "gpt-3.5-turbo" })
    }

    private suspend fun chat(prompt: String, maxTokens: Int): Result<String> = try {
        val body = org.json.JSONObject().apply {
            put("model", getModel())
            put("max_tokens", maxTokens)
            put("messages", org.json.JSONArray().put(org.json.JSONObject().put("role", "user").put("content", prompt)))
        }.toString()
        val resp = GLOBAL_CLIENT.post(getApiUrl()) {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer " + getApiKey())
            setBody(body)
        }.bodyAsText()
        val root = org.json.JSONObject(resp)
        val choices = root.optJSONArray("choices")
        val text = if (choices != null && choices.length() > 0) {
            choices.getJSONObject(0).optJSONObject("message")?.optString("content", "") ?: ""
        } else root.optString("content", "")
        Result.success(text.ifBlank { "AI 未返回内容，请检查配置。" })
    } catch (t: Throwable) { Result.failure(t) }

    /** 分析键位布局，返回建议 */
    suspend fun suggestKeymap(currentLayout: String, modDescription: String = ""): Result<String> {
        val prompt = buildString {
            append("你是 Minecraft Java 版安卓启动器的键位助手 Cubernai。")
            append("请根据当前键位布局和模组信息，给出适合的键位配置建议（简洁中文）。")
            append("当前键位布局：").append(currentLayout)
            if (modDescription.isNotBlank()) append(" 模组信息：").append(modDescription)
        }
        return chat(prompt, 500)
    }

    /** 分析模组与当前键位是否匹配，返回建议 */
    suspend fun analyzeModKeymap(modName: String, modDescription: String, currentKeys: String): Result<String> =
        chat("你是 Cubernai。玩家下载了模组【" + modName + "】，介绍：" + modDescription +
             "。当前键位：" + currentKeys +
             "。请判断默认键位能否正常使用该模组功能，若不能请给出具体键位修改建议（简洁中文）。", 600)

    /** 翻译模组介绍（保留 Mod ID / 专有名词） */
    suspend fun translateModDescription(text: String): Result<String> =
        chat("将以下 Minecraft 模组介绍翻译成中文，保留 Mod ID 和专有名词，只返回译文：" + text, 1000)

    /** 翻译整合包（保留配置项名称） */
    suspend fun translateModpack(text: String): Result<String> =
        chat("将以下 Minecraft 整合包文本翻译成中文，保留配置项名称，只返回译文：" + text, 1500)

    /** 自由对话（用于键位助手多轮问答） */
    suspend fun ask(prompt: String): Result<String> = chat(prompt, 1000)

    /** 通用翻译 */
    suspend fun translate(text: String): Result<String> = translateModDescription(text)
}
