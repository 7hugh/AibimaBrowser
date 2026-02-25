package com.aibima.browser

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale
import android.view.LayoutInflater
import com.aibima.browser.data.LinkRepository

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var translateService: TranslateService
    private lateinit var linkRepository: LinkRepository
    private var textToSpeech: TextToSpeech? = null
    private var isTranslateScriptInjected = false
    private var currentUrl: String = ""
    private var currentTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        translateService = TranslateService(this)
        linkRepository = LinkRepository(this)

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
            }
        }

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)

        setupActionBar()
        setupWebView()

        webView.addJavascriptInterface(TranslateBridge(), "aibima")

        handleIntent(intent)
    }

    private fun setupActionBar() {
        supportActionBar?.apply {
            displayOptions = androidx.appcompat.app.ActionBar.DISPLAY_SHOW_CUSTOM
            val customActionBarView = LayoutInflater.from(this@MainActivity)
                .inflate(R.layout.action_bar_custom, null)
            
            val titleView = customActionBarView.findViewById<TextView>(R.id.actionBarTitle)
            val btnTranslate = customActionBarView.findViewById<ImageButton>(R.id.btnTranslate)
            val btnRestore = customActionBarView.findViewById<ImageButton>(R.id.btnRestore)
            val btnRefresh = customActionBarView.findViewById<ImageButton>(R.id.btnRefresh)
            
            titleView.setOnClickListener {
                startActivity(Intent(this@MainActivity, LinkListActivity::class.java))
            }
            
            btnTranslate.setOnClickListener {
                triggerTranslation()
            }
            
            btnRestore.setOnClickListener {
                restorePage()
            }
            
            btnRefresh.setOnClickListener {
                webView.reload()
            }
            
            customView = customActionBarView
        }
    }

    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                super.onReceivedTitle(view, title)
                currentTitle = title ?: ""
            }
            
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                if (newProgress < 100) {
                    progressBar.visibility = View.VISIBLE
                } else {
                    progressBar.visibility = View.GONE
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                currentUrl = url ?: ""
                injectTranslateScript()
                isTranslateScriptInjected = true
                
                webView.evaluateJavascript("(function() { return document.title; })();") { result ->
                    currentTitle = result?.trim('"') ?: ""
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }
        }
    }

    private fun injectTranslateScript() {
        val jsCode = """
(function() {
    if (window.aibimaTranslator) {
        console.log('Translator already exists');
        return;
    }

    window.aibimaTranslator = {
        isTranslated: false,
        translatedNodes: [],
        concurrency: 5,
        fontSizePercent: 85,
        fontCondensed: true,

        translatePage: async function() {
            console.log('=== start translate ===');
            
            if (this.isTranslated) {
                this.restorePage();
                return;
            }

            var textNodes = this.collectTextNodes();
            console.log('found ' + textNodes.length + ' text nodes');
            
            if (textNodes.length === 0) {
                window.aibima.showToast('no chinese content found');
                return;
            }

            this.isTranslated = true;
            this.translatedNodes = [];
            
            var texts = textNodes.map(function(node) { return node.textContent.trim(); });
            
            var completed = 0;
            var failed = 0;
            var queue = texts.map(function(text, index) { return { text: text, index: index }; });
            
            window.aibima.showToast('start translating ' + texts.length + ' texts...');
            
            var workers = [];
            for (var i = 0; i < this.concurrency; i++) {
                workers.push(this.runTranslateWorker(queue, textNodes, texts, function() {
                    completed++;
                    if (completed % 10 === 0 || completed === texts.length) {
                        console.log('progress: ' + completed + '/' + texts.length);
                    }
                }, function() {
                    failed++;
                }));
            }
            
            await Promise.all(workers);
            
            console.log('=== translate done: ' + completed + ' success, ' + failed + ' failed ===');
            window.aibima.showToast('translate done! success: ' + completed + ', failed: ' + failed);
        },

        runTranslateWorker: async function(queue, textNodes, texts, onComplete, onFail) {
            while (queue.length > 0) {
                var task = queue.shift();
                if (!task) continue;
                
                try {
                    var callbackName = 'translateCallback_' + task.index + '_' + Date.now();
                    var translated = await this.callTranslateAPI(task.text, callbackName);
                    
                    if (translated && translated !== texts[task.index]) {
                        this.applyTranslation(textNodes[task.index], texts[task.index], translated);
                    }
                    onComplete();
                } catch (error) {
                    console.error('translate failed:', error);
                    onFail();
                }
            }
        },

        callTranslateAPI: function(text, callbackName) {
            var self = this;
            return new Promise(function(resolve, reject) {
                window[callbackName] = function(results) {
                    try {
                        var parsedResults = JSON.parse(results);
                        if (parsedResults.length > 0 && parsedResults[0].success) {
                            resolve(parsedResults[0].translated);
                        } else {
                            reject(new Error('Translation failed'));
                        }
                    } catch (e) {
                        reject(e);
                    }
                };
                
                window.aibima.translateTexts(JSON.stringify([text]), callbackName);
            });
        },

        collectTextNodes: function() {
            var textNodes = [];
            
            var walker = document.createTreeWalker(
                document.body,
                NodeFilter.SHOW_TEXT,
                {
                    acceptNode: function(node) {
                        var parent = node.parentElement;
                        if (!parent) return NodeFilter.FILTER_REJECT;
                        
                        var tagName = parent.tagName.toLowerCase();
                        if (['script', 'style', 'noscript', 'iframe', 'code', 'pre'].indexOf(tagName) >= 0) {
                            return NodeFilter.FILTER_REJECT;
                        }
                        
                        var text = node.textContent.trim();
                        if (text.length < 2) return NodeFilter.FILTER_REJECT;
                        
                        if (!/[\u4e00-\u9fa5]/.test(text)) {
                            return NodeFilter.FILTER_REJECT;
                        }
                        
                        return NodeFilter.FILTER_ACCEPT;
                    }
                }
            );

            var node;
            while (node = walker.nextNode()) {
                textNodes.push(node);
            }

            return textNodes;
        },

        applyTranslation: function(textNode, originalText, translatedText) {
            var wrapper = this.applyTranslationWithWrapper(textNode, originalText, translatedText);
            if (wrapper) {
                this.translatedNodes.push({
                    wrapper: wrapper,
                    originalText: originalText
                });
            }
        },

        applyTranslationWithWrapper: function(textNode, originalText, translatedText) {
            if (!textNode.parentNode) return null;
            
            var wrapper = document.createElement('span');
            wrapper.className = 'aibima-translate-wrapper';
            wrapper.dataset.originalText = originalText;
            wrapper.textContent = translatedText;
            
            textNode.parentNode.replaceChild(wrapper, textNode);
            return wrapper;
        },

        restorePage: function() {
            console.log('=== restore page ===');
            
            this.translatedNodes.forEach(function(item, idx) {
                try {
                    if (item.wrapper && item.wrapper.parentNode) {
                        var textNode = document.createTextNode(item.originalText);
                        item.wrapper.parentNode.replaceChild(textNode, item.wrapper);
                    }
                } catch (e) {
                    console.error('restore node ' + idx + ' failed:', e);
                }
            });
            
            var remainingWrappers = document.querySelectorAll('.aibima-translate-wrapper');
            remainingWrappers.forEach(function(wrapper) {
                try {
                    var originalText = wrapper.dataset.originalText || wrapper.textContent;
                    var textNode = document.createTextNode(originalText);
                    wrapper.parentNode.replaceChild(textNode, wrapper);
                } catch (e) {
                    console.error('force cleanup failed:', e);
                }
            });
            
            this.translatedNodes = [];
            this.isTranslated = false;
            console.log('=== restore done ===');
            window.aibima.showToast('restored');
        }
    };

    console.log('Aibima Translator injected successfully');
})();
        """.trimIndent()

        webView.evaluateJavascript(jsCode) { result ->
            android.util.Log.d("TRANSLATE", "Script injection result: $result")
        }
    }

    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
                    val sourceApp = intent.getStringExtra(Intent.EXTRA_PACKAGE_NAME) 
                        ?: intent.getStringExtra("android.intent.extra.PACKAGE_NAME") ?: ""
                    
                    if (sharedText.startsWith("http://") || sharedText.startsWith("https://")) {
                        saveLinkFromShare(sharedText, sourceApp)
                    } else {
                        val urlPattern = Regex("(https?://[^\\s]+)")
                        val match = urlPattern.find(sharedText)
                        if (match != null) {
                            saveLinkFromShare(match.value, sourceApp, sharedText)
                        } else {
                            webView.loadUrl("https://www.baidu.com")
                        }
                    }
                }
            }
            Intent.ACTION_VIEW -> {
                val url = intent.dataString ?: intent.getStringExtra("url") ?: ""
                if (url.isNotEmpty()) {
                    webView.loadUrl(url)
                } else {
                    webView.loadUrl("https://www.baidu.com")
                }
            }
            else -> {
                webView.loadUrl("https://www.baidu.com")
            }
        }
    }

    private fun saveLinkFromShare(url: String, sourceApp: String, sharedText: String = "") {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                linkRepository.addLink(
                    url = url,
                    title = "",
                    sourceApp = sourceApp,
                    sharedText = sharedText
                )
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "链接已收藏", Toast.LENGTH_SHORT).show()
                    webView.loadUrl(url)
                }
            } catch (e: Exception) {
                android.util.Log.e("LINK", "保存链接失败", e)
                withContext(Dispatchers.Main) {
                    webView.loadUrl(url)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_translate -> {
                triggerTranslation()
                true
            }
            R.id.menu_links -> {
                startActivity(Intent(this, LinkListActivity::class.java))
                true
            }
            R.id.menu_home -> {
                webView.loadUrl("https://www.baidu.com")
                true
            }
            R.id.menu_refresh -> {
                webView.reload()
                true
            }
            R.id.menu_words -> {
                startActivity(Intent(this, WordManagerActivity::class.java))
                true
            }
            R.id.menu_review -> {
                startActivity(Intent(this, ReviewActivity::class.java))
                true
            }
            R.id.menu_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun triggerTranslation() {
        if (!isTranslateScriptInjected) {
            Toast.makeText(this, "页面加载中，请稍后再试", Toast.LENGTH_SHORT).show()
            return
        }
        webView.evaluateJavascript("window.aibimaTranslator.translatePage();", null)
    }

    private fun restorePage() {
        if (!isTranslateScriptInjected) {
            Toast.makeText(this, "页面加载中，请稍后再试", Toast.LENGTH_SHORT).show()
            return
        }
        webView.evaluateJavascript("window.aibimaTranslator.restorePage();", null)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }

    inner class TranslateBridge {
        @JavascriptInterface
        fun translateTexts(textsJson: String, callback: String) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val texts = org.json.JSONArray(textsJson)
                    val results = mutableListOf<Map<String, Any>>()

                    for (i in 0 until texts.length()) {
                        val text = texts.getString(i)
                        
                        try {
                            withTimeout(90000L) {
                                val result = translateService.translateWithRetry(text, maxRetries = 2)
                                results.add(mapOf(
                                    "success" to result.success,
                                    "translated" to (result.translated ?: text),
                                    "error" to (result.error ?: "")
                                ))
                            }
                        } catch (e: TimeoutCancellationException) {
                            android.util.Log.e("TRANSLATE", "Translation timeout: ${text.take(30)}")
                            results.add(mapOf(
                                "success" to false,
                                "translated" to text,
                                "error" to "translation timeout"
                            ))
                        } catch (e: Exception) {
                            android.util.Log.e("TRANSLATE", "Translation error for: ${text.take(30)}", e)
                            results.add(mapOf(
                                "success" to false,
                                "translated" to text,
                                "error" to (e.message ?: "Unknown error")
                            ))
                        }
                    }

                    val resultsJson = org.json.JSONArray(results).toString()

                    withContext(Dispatchers.Main) {
                        val jsCode = "window['$callback']('$resultsJson')"
                        webView.evaluateJavascript(jsCode, null)
                    }
                } catch (e: Exception) {
                    android.util.Log.e("TRANSLATE", "Error in translateTexts", e)
                    withContext(Dispatchers.Main) {
                        val errorResult = org.json.JSONArray().put(
                            org.json.JSONObject().put("success", false).put("error", e.message).put("translated", "")
                        ).toString()
                        webView.evaluateJavascript("window['$callback']('$errorResult')", null)
                    }
                }
            }
        }

        @JavascriptInterface
        fun showToast(message: String) {
            CoroutineScope(Dispatchers.Main).launch {
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun isWordExcluded(word: String): Boolean {
            return false
        }

        @JavascriptInterface
        fun isWordImportant(word: String): Boolean {
            return false
        }
    }
}
