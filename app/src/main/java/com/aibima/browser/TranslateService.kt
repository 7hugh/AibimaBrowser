package com.aibima.browser

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class TranslateService(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("aibima_settings", Context.MODE_PRIVATE)

    // 服务商配置
    private val providers = mapOf(
        "deepseek" to ProviderConfig(
            defaultUrl = "https://api.deepseek.com/v1/chat/completions",
            defaultModel = "deepseek-chat"
        ),
        "aliyun" to ProviderConfig(
            defaultUrl = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation",
            defaultModel = "qwen-turbo"
        ),
        "doubao" to ProviderConfig(
            defaultUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions",
            defaultModel = "doubao-lite-32k"
        ),
        "zhipu" to ProviderConfig(
            defaultUrl = "https://open.bigmodel.cn/api/paas/v4/chat/completions",
            defaultModel = "glm-4-flash"
        ),
        "custom" to ProviderConfig(
            defaultUrl = "",
            defaultModel = ""
        )
    )

    data class ProviderConfig(
        val defaultUrl: String,
        val defaultModel: String
    )

    data class TranslateResult(
        val success: Boolean,
        val translated: String? = null,
        val error: String? = null
    )

    /**
     * 翻译文本
     */
    suspend fun translate(text: String): TranslateResult = withContext(Dispatchers.IO) {
        try {
            val provider = prefs.getString("provider", "deepseek") ?: "deepseek"
            val apiKey = prefs.getString("api_key", "") ?: ""
            var apiUrl = prefs.getString("api_url", "") ?: ""
            var model = prefs.getString("model", "") ?: ""

            // 如果没有保存的 URL 或 model，使用默认值
            if (apiUrl.isEmpty()) {
                apiUrl = providers[provider]?.defaultUrl ?: ""
            }
            if (model.isEmpty()) {
                model = providers[provider]?.defaultModel ?: ""
            }

            android.util.Log.d("TRANSLATE", "Using provider: $provider")
            android.util.Log.d("TRANSLATE", "Using API URL: $apiUrl")
            android.util.Log.d("TRANSLATE", "Using model: $model")

            if (apiKey.isEmpty()) {
                return@withContext TranslateResult(
                    success = false,
                    error = "未配置API密钥，请先在设置中配置"
                )
            }

            if (apiUrl.isEmpty()) {
                return@withContext TranslateResult(
                    success = false,
                    error = "未配置API地址"
                )
            }

            // 构建提示词
            val prompt = buildPrompt(text)

            // 调用API
            val result = callTranslateApi(provider, apiKey, apiUrl, model, prompt)

            TranslateResult(
                success = true,
                translated = result
            )

        } catch (e: Exception) {
            TranslateResult(
                success = false,
                error = e.message ?: "翻译失败"
            )
        }
    }

    /**
     * 批量翻译（带并发控制）
     */
    suspend fun translateBatch(texts: List<String>): List<TranslateResult> = withContext(Dispatchers.IO) {
        texts.map { text ->
            translateWithRetry(text)
        }
    }
    
    /**
     * 带重试的翻译
     */
    suspend fun translateWithRetry(text: String, maxRetries: Int = 3): TranslateResult {
        var lastError: String? = null
        
        repeat(maxRetries) { retryCount ->
            try {
                val result = translate(text)
                if (result.success && !result.translated.isNullOrBlank()) {
                    return result
                }
                lastError = result.error
            } catch (e: Exception) {
                lastError = e.message
                android.util.Log.e("TRANSLATE", "翻译异常 ${retryCount + 1}/$maxRetries: ${text.take(30)}", e)
            }
            
            android.util.Log.w("TRANSLATE", "翻译重试 ${retryCount + 1}/$maxRetries: ${text.take(30)}...")
            
            if (retryCount < maxRetries - 1) {
                kotlinx.coroutines.delay(500L * (retryCount + 1))
            }
        }
        
        return TranslateResult(
            success = false,
            error = lastError ?: "翻译失败"
        )
    }

    /**
     * 构建翻译提示词
     */
    private fun buildPrompt(text: String): String {
        // 获取自定义提示词或使用默认值
        val chinesePrompt = prefs.getString("chinese_prompt", defaultChinesePrompt) ?: defaultChinesePrompt
        val englishPrompt = prefs.getString("english_prompt", defaultEnglishPrompt) ?: defaultEnglishPrompt

        // 判断文本是中文还是英文
        val isChinese = text.any { it in '\u4e00'..'\u9fff' }

        return if (isChinese) {
            "$chinesePrompt\n\n待翻译文本：\n$text"
        } else {
            "$englishPrompt\n\n待翻译文本：\n$text"
        }
    }

    companion object {
        const val defaultChinesePrompt = """你是一个翻译助手。将中文文本中的重要单词翻译成英文，格式为：中文(英文)。

规则：
1. 只翻译重要的名词、动词、形容词等实词
2. 不翻译虚词（的、了、是、在、这、那、有、等）
3. 保持原文的句子结构和标点符号
4. 每个需要翻译的中文词后紧跟括号括起来的英文翻译
5. 不要添加任何额外的解释或说明
6. 直接输出翻译结果，不要输出"输出："等前缀"""

        const val defaultEnglishPrompt = """你是一个翻译助手。将英文翻译成中文，格式必须严格为：中文(英文)。

重要规则：
1. 每个英文单词或短语翻译后，必须紧跟括号括起来的英文原文
2. 必须保持原文的句子结构和标点符号
3. 不要添加任何额外的解释或说明
4. 直接输出翻译结果，不要输出"输出："等前缀"""
    }

    /**
     * 调用翻译API
     */
    private fun callTranslateApi(provider: String, apiKey: String, apiUrl: String, model: String, prompt: String): String? {
        // 处理 URL，添加必要的后缀（与 Chrome 插件一致）
        var finalUrl = apiUrl
        if (!apiUrl.contains("dashscope") && 
            !apiUrl.endsWith("/v1/chat/completions") && 
            !apiUrl.endsWith("/chat/completions")) {
            finalUrl = if (apiUrl.endsWith("/")) {
                apiUrl + "v1/chat/completions"
            } else {
                apiUrl + "/v1/chat/completions"
            }
        }

        android.util.Log.d("TRANSLATE", "Final URL: $finalUrl")

        val url = URL(finalUrl)
        val conn = url.openConnection() as HttpURLConnection

        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.doOutput = true
            conn.connectTimeout = 60000
            conn.readTimeout = 60000

            // 构建请求体
            val requestBody = when (provider) {
                "aliyun" -> buildAliyunRequest(model, prompt)
                else -> buildOpenAIRequest(model, prompt)
            }

            android.util.Log.d("TRANSLATE", "Request body: $requestBody")

            conn.outputStream.use { os ->
                os.write(requestBody.toByteArray())
            }

            val responseCode = conn.responseCode
            if (responseCode == 200) {
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                android.util.Log.d("TRANSLATE", "Response: $response")
                return parseResponse(provider, response)
            } else {
                val error = conn.errorStream?.bufferedReader()?.use { it.readText() }
                android.util.Log.e("TRANSLATE", "Error: $responseCode - $error")
                throw Exception("API错误: $responseCode - $error")
            }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * 构建OpenAI格式请求
     */
    private fun buildOpenAIRequest(model: String, prompt: String): String {
        return JSONObject().apply {
            put("model", model)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", "你是一个专业的翻译助手，擅长将中文翻译成中英文夹杂的格式。")
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.3)
            put("max_tokens", 2000)
        }.toString()
    }

    /**
     * 构建阿里云请求
     */
    private fun buildAliyunRequest(model: String, prompt: String): String {
        return JSONObject().apply {
            put("model", model)
            put("input", JSONObject().apply {
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "你是一个专业的翻译助手，擅长将中文翻译成中英文夹杂的格式。")
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
            })
            put("parameters", JSONObject().apply {
                put("temperature", 0.3)
                put("max_tokens", 2000)
            })
        }.toString()
    }

    /**
     * 解析API响应
     */
    private fun parseResponse(provider: String, response: String): String? {
        return try {
            val json = JSONObject(response)
            when (provider) {
                "aliyun" -> {
                    json.getJSONObject("output")
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                }
                else -> {
                    json.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 检查是否已配置
     */
    fun isConfigured(): Boolean {
        val apiKey = prefs.getString("api_key", "") ?: ""
        return apiKey.isNotEmpty()
    }
    
    /**
     * 直接发送提示词（用于复习功能等）
     */
    suspend fun chat(prompt: String, systemPrompt: String = "你是一个专业的英语学习助手，擅长编写有趣的英语学习材料。"): TranslateResult = withContext(Dispatchers.IO) {
        try {
            val provider = prefs.getString("provider", "deepseek") ?: "deepseek"
            val apiKey = prefs.getString("api_key", "") ?: ""
            var apiUrl = prefs.getString("api_url", "") ?: ""
            var model = prefs.getString("model", "") ?: ""

            if (apiUrl.isEmpty()) {
                apiUrl = providers[provider]?.defaultUrl ?: ""
            }
            if (model.isEmpty()) {
                model = providers[provider]?.defaultModel ?: ""
            }

            android.util.Log.d("REVIEW", "Using provider: $provider, model: $model")

            if (apiKey.isEmpty()) {
                return@withContext TranslateResult(
                    success = false,
                    error = "未配置API密钥，请先在设置中配置"
                )
            }

            if (apiUrl.isEmpty()) {
                return@withContext TranslateResult(
                    success = false,
                    error = "未配置API地址"
                )
            }

            val result = callChatApi(provider, apiKey, apiUrl, model, prompt, systemPrompt)

            TranslateResult(
                success = true,
                translated = result
            )

        } catch (e: Exception) {
            android.util.Log.e("REVIEW", "Error: ${e.message}", e)
            TranslateResult(
                success = false,
                error = e.message ?: "调用失败"
            )
        }
    }
    
    /**
     * 调用聊天API（直接发送原始提示词）
     */
    private fun callChatApi(provider: String, apiKey: String, apiUrl: String, model: String, prompt: String, systemPrompt: String): String? {
        var finalUrl = apiUrl
        if (!apiUrl.contains("dashscope") && 
            !apiUrl.endsWith("/v1/chat/completions") && 
            !apiUrl.endsWith("/chat/completions")) {
            finalUrl = if (apiUrl.endsWith("/")) {
                apiUrl + "v1/chat/completions"
            } else {
                apiUrl + "/v1/chat/completions"
            }
        }

        android.util.Log.d("REVIEW", "Final URL: $finalUrl")

        val url = URL(finalUrl)
        val conn = url.openConnection() as HttpURLConnection

        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.doOutput = true
            conn.connectTimeout = 60000
            conn.readTimeout = 60000

            val requestBody = when (provider) {
                "aliyun" -> buildAliyunChatRequest(model, prompt, systemPrompt)
                else -> buildOpenAIChatRequest(model, prompt, systemPrompt)
            }

            android.util.Log.d("REVIEW", "Request body length: ${requestBody.length}")

            conn.outputStream.use { os ->
                os.write(requestBody.toByteArray())
            }

            val responseCode = conn.responseCode
            if (responseCode == 200) {
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                android.util.Log.d("REVIEW", "Response length: ${response.length}")
                return parseResponse(provider, response)
            } else {
                val error = conn.errorStream?.bufferedReader()?.use { it.readText() }
                android.util.Log.e("REVIEW", "Error: $responseCode - $error")
                throw Exception("API错误: $responseCode - $error")
            }
        } finally {
            conn.disconnect()
        }
    }
    
    /**
     * 构建OpenAI格式聊天请求
     */
    private fun buildOpenAIChatRequest(model: String, prompt: String, systemPrompt: String): String {
        return JSONObject().apply {
            put("model", model)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 1.0)
            put("max_tokens", 2000)
        }.toString()
    }

    /**
     * 构建阿里云聊天请求
     */
    private fun buildAliyunChatRequest(model: String, prompt: String, systemPrompt: String): String {
        return JSONObject().apply {
            put("model", model)
            put("input", JSONObject().apply {
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
            })
            put("parameters", JSONObject().apply {
                put("temperature", 1.0)
                put("max_tokens", 2000)
            })
        }.toString()
    }
}