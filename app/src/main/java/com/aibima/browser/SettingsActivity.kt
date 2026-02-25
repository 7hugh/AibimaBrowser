package com.aibima.browser

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import com.aibima.browser.TranslateService
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SettingsActivity : AppCompatActivity() {

    private lateinit var spinnerProvider: Spinner
    private lateinit var etApiKey: EditText
    private lateinit var etApiUrl: EditText
    private lateinit var spinnerModel: Spinner
    private lateinit var etChinesePrompt: EditText
    private lateinit var etEnglishPrompt: EditText
    private lateinit var btnSave: Button
    private lateinit var btnTest: Button
    private lateinit var btnTestTranslate: Button
    private lateinit var btnBack: Button

    private lateinit var prefs: SharedPreferences
    private var isLoadingSettings = false

    // 服务商配置
    private val providers = mapOf(
        "deepseek" to ProviderConfig(
            name = "DeepSeek",
            defaultUrl = "https://api.deepseek.com/v1/chat/completions",
            models = listOf("deepseek-chat", "deepseek-reasoner")
        ),
        "aliyun" to ProviderConfig(
            name = "阿里云千问",
            defaultUrl = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation",
            models = listOf("qwen-turbo", "qwen-plus", "qwen-max")
        ),
        "doubao" to ProviderConfig(
            name = "字节豆包",
            defaultUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions",
            models = listOf("doubao-lite-32k", "doubao-pro-32k", "doubao-pro-128k")
        ),
        "zhipu" to ProviderConfig(
            name = "智谱AI",
            defaultUrl = "https://open.bigmodel.cn/api/paas/v4/chat/completions",
            models = listOf("glm-4-flash", "glm-4", "glm-4-plus")
        ),
        "custom" to ProviderConfig(
            name = "自定义",
            defaultUrl = "",
            models = listOf("自定义模型")
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("aibima_settings", Context.MODE_PRIVATE)

        initViews()
        setupSpinners()
        loadSettings()
        setupListeners()
    }

    private fun initViews() {
        spinnerProvider = findViewById(R.id.spinnerProvider)
        etApiKey = findViewById(R.id.etApiKey)
        etApiUrl = findViewById(R.id.etApiUrl)
        spinnerModel = findViewById(R.id.spinnerModel)
        etChinesePrompt = findViewById(R.id.etChinesePrompt)
        etEnglishPrompt = findViewById(R.id.etEnglishPrompt)
        btnSave = findViewById(R.id.btnSave)
        btnTest = findViewById(R.id.btnTest)
        btnTestTranslate = findViewById(R.id.btnTestTranslate)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupSpinners() {
        // 服务商下拉框
        val providerNames = providers.values.map { it.name }.toList()
        val providerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, providerNames)
        providerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerProvider.adapter = providerAdapter

        // 服务商选择监听
        spinnerProvider.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // 如果正在加载设置，不执行自动填充
                if (isLoadingSettings) return

                val providerKey = providers.keys.toList()[position]
                val provider = providers[providerKey]!!

                // 更新模型下拉框
                val modelAdapter = ArrayAdapter(
                    this@SettingsActivity,
                    android.R.layout.simple_spinner_item,
                    provider.models
                )
                modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerModel.adapter = modelAdapter

                // 自动填充默认API地址
                etApiUrl.setText(provider.defaultUrl)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadSettings() {
        isLoadingSettings = true

        val provider = prefs.getString("provider", "deepseek") ?: "deepseek"
        val apiKey = prefs.getString("api_key", "") ?: ""
        val apiUrl = prefs.getString("api_url", "") ?: ""
        val model = prefs.getString("model", "") ?: ""

        etApiKey.setText(apiKey)

        // 设置服务商
        val providerIndex = providers.keys.toList().indexOf(provider)
        if (providerIndex >= 0) {
            spinnerProvider.setSelection(providerIndex)
        }

        // 如果用户之前保存过自定义 URL，使用保存的值
        // 否则使用默认 URL
        val providerConfig = providers[provider]
        if (apiUrl.isNotEmpty()) {
            etApiUrl.setText(apiUrl)
        } else if (providerConfig != null) {
            etApiUrl.setText(providerConfig.defaultUrl)
        }

        // 设置模型选择
        if (model.isNotEmpty() && providerConfig != null) {
            val modelIndex = providerConfig.models.indexOf(model)
            if (modelIndex >= 0) {
                spinnerModel.setSelection(modelIndex)
            }
        }

        // 加载提示词设置
        val chinesePrompt = prefs.getString("chinese_prompt", TranslateService.defaultChinesePrompt) ?: TranslateService.defaultChinesePrompt
        val englishPrompt = prefs.getString("english_prompt", TranslateService.defaultEnglishPrompt) ?: TranslateService.defaultEnglishPrompt
        etChinesePrompt.setText(chinesePrompt)
        etEnglishPrompt.setText(englishPrompt)

        isLoadingSettings = false
    }

    private fun setupListeners() {
        btnSave.setOnClickListener {
            saveSettings()
        }

        btnTest.setOnClickListener {
            testConnection()
        }

        btnTestTranslate.setOnClickListener {
            testTranslate()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun saveSettings() {
        val providerIndex = spinnerProvider.selectedItemPosition
        val providerKey = providers.keys.toList()[providerIndex]
        val apiKey = etApiKey.text.toString().trim()
        val apiUrl = etApiUrl.text.toString().trim()
        val model = spinnerModel.selectedItem?.toString() ?: ""
        val chinesePrompt = etChinesePrompt.text.toString().trim()
        val englishPrompt = etEnglishPrompt.text.toString().trim()

        if (apiKey.isEmpty()) {
            Toast.makeText(this, "请输入API密钥", Toast.LENGTH_SHORT).show()
            return
        }

        prefs.edit().apply {
            putString("provider", providerKey)
            putString("api_key", apiKey)
            putString("api_url", apiUrl)
            putString("model", model)
            putString("chinese_prompt", chinesePrompt)
            putString("english_prompt", englishPrompt)
            apply()
        }

        Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show()
    }

    private fun testConnection() {
        val providerIndex = spinnerProvider.selectedItemPosition
        val providerKey = providers.keys.toList()[providerIndex]
        val apiKey = etApiKey.text.toString().trim()
        val apiUrl = etApiUrl.text.toString().trim()
        val model = spinnerModel.selectedItem?.toString() ?: ""

        android.util.Log.d("API_TEST", "=== Test Connection ===")
        android.util.Log.d("API_TEST", "Provider: $providerKey")
        android.util.Log.d("API_TEST", "API URL: $apiUrl")
        android.util.Log.d("API_TEST", "API Key: ${if (apiKey.isNotEmpty()) "***${apiKey.takeLast(4)}" else "EMPTY"}")
        android.util.Log.d("API_TEST", "Model: $model")

        if (apiKey.isEmpty()) {
            Toast.makeText(this, "请先输入API密钥", Toast.LENGTH_SHORT).show()
            return
        }

        if (apiUrl.isEmpty()) {
            Toast.makeText(this, "API地址不能为空", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "正在测试连接...", Toast.LENGTH_SHORT).show()

        CoroutineScope(Dispatchers.IO).launch {
            val (success, message) = testApiConnection(providerKey, apiKey, apiUrl, model)
            withContext(Dispatchers.Main) {
                if (success) {
                    Toast.makeText(this@SettingsActivity, "连接成功！", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@SettingsActivity, "连接失败: $message", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun testApiConnection(provider: String, apiKey: String, apiUrl: String, model: String): Pair<Boolean, String> {
        return try {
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

            android.util.Log.d("API_TEST", "Testing connection to: $finalUrl")
            android.util.Log.d("API_TEST", "Provider: $provider, Model: $model")
            
            val url = URL(finalUrl)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 15000

            // 构建测试请求
            val requestBody = when (provider) {
                "aliyun" -> {
                    // 阿里云千问格式
                    org.json.JSONObject().apply {
                        put("model", model)
                        put("input", org.json.JSONObject().apply {
                            put("messages", org.json.JSONArray().apply {
                                put(org.json.JSONObject().apply {
                                    put("role", "system")
                                    put("content", "你是一个翻译助手")
                                })
                                put(org.json.JSONObject().apply {
                                    put("role", "user")
                                    put("content", "Hello")
                                })
                            })
                        })
                        put("parameters", org.json.JSONObject().apply {
                            put("max_tokens", 10)
                            put("result_format", "message")
                        })
                    }.toString()
                }
                else -> {
                    // OpenAI 兼容格式 (DeepSeek, 豆包, 智谱, 自定义)
                    org.json.JSONObject().apply {
                        put("model", model)
                        put("messages", org.json.JSONArray().apply {
                            put(org.json.JSONObject().apply {
                                put("role", "system")
                                put("content", "你是一个翻译助手")
                            })
                            put(org.json.JSONObject().apply {
                                put("role", "user")
                                put("content", "Hello")
                            })
                        })
                        put("max_tokens", 10)
                    }.toString()
                }
            }

            android.util.Log.d("API_TEST", "Request body: $requestBody")

            conn.outputStream.use { os ->
                os.write(requestBody.toByteArray())
            }

            val responseCode = conn.responseCode
            val responseBody = if (responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
            }
            conn.disconnect()

            android.util.Log.d("API_TEST", "Response code: $responseCode")
            android.util.Log.d("API_TEST", "Response body: $responseBody")

            if (responseCode == 200) {
                Pair(true, "连接成功")
            } else {
                Pair(false, "HTTP $responseCode: $responseBody")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.util.Log.e("API_TEST", "Error: ${e.message}")
            Pair(false, "${e.javaClass.simpleName}: ${e.message}")
        }
    }

    data class ProviderConfig(
        val name: String,
        val defaultUrl: String,
        val models: List<String>
    )

    private fun testTranslate() {
        val apiKey = etApiKey.text.toString().trim()
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "请先输入API密钥并保存", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "正在测试翻译...", Toast.LENGTH_SHORT).show()

        val translateService = TranslateService(this)
        CoroutineScope(Dispatchers.IO).launch {
            val result = translateService.translate("苹果公司是一家伟大的科技公司")
            withContext(Dispatchers.Main) {
                if (result.success) {
                    Toast.makeText(this@SettingsActivity, "翻译成功: ${result.translated}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@SettingsActivity, "翻译失败: ${result.error}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}