package com.aibima.browser

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale
import android.view.LayoutInflater
import com.aibima.browser.data.AppDatabase
import com.aibima.browser.data.LinkRepository
import com.aibima.browser.data.WordEntity
import com.aibima.browser.data.WordRepository
import com.aibima.browser.data.WordType
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var urlEditText: EditText
    private lateinit var translateService: TranslateService
    private lateinit var linkRepository: LinkRepository
    private lateinit var wordRepository: WordRepository
    private var textToSpeech: TextToSpeech? = null
    private var isTranslateScriptInjected = false
    private var currentUrl: String = ""
    private var currentTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        translateService = TranslateService(this)
        linkRepository = LinkRepository(this)
        
        val database = AppDatabase.getDatabase(this)
        wordRepository = WordRepository(database.wordDao())

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
            }
        }

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        urlEditText = findViewById(R.id.urlEditText)

        setupActionBar()
        setupWebView()
        setupUrlBar()

        webView.addJavascriptInterface(TranslateBridge(), "aibima")

        handleIntent(intent)
    }

    private fun setupActionBar() {
        supportActionBar?.apply {
            displayOptions = androidx.appcompat.app.ActionBar.DISPLAY_SHOW_CUSTOM
            val customActionBarView = LayoutInflater.from(this@MainActivity)
                .inflate(R.layout.action_bar_custom, null)
            
            val btnCollection = customActionBarView.findViewById<TextView>(R.id.btnCollection)
            val btnRefresh = customActionBarView.findViewById<ImageButton>(R.id.btnRefresh)
            val btnRestore = customActionBarView.findViewById<TextView>(R.id.btnRestore)
            val btnTranslate = customActionBarView.findViewById<TextView>(R.id.btnTranslate)
            val btnMenu = customActionBarView.findViewById<ImageButton>(R.id.btnMenu)
            
            btnCollection.setOnClickListener {
                startActivity(Intent(this@MainActivity, LinkListActivity::class.java))
            }
            
            btnRefresh.setOnClickListener {
                webView.reload()
            }
            
            btnRestore.setOnClickListener {
                restorePage()
            }
            
            btnTranslate.setOnClickListener {
                triggerTranslation()
            }
            
            btnMenu.setOnClickListener {
                openOptionsMenu()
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
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                // 重置脚本注入标记，确保新页面能重新注入脚本
                isTranslateScriptInjected = false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                currentUrl = url ?: ""
                urlEditText.setText(url)
                injectTranslateScript()
                isTranslateScriptInjected = true
                
                webView.evaluateJavascript("(function() { return document.title; })();") { result ->
                    currentTitle = result?.trim('"') ?: ""
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString()
                if (url != null) {
                    // 处理HTTP/HTTPS协议
                    if (url.startsWith("http://") || url.startsWith("https://")) {
                        return false
                    } else {
                        // 处理其他协议（如snssdk143://）
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, request.url)
                            startActivity(intent)
                        } catch (e: Exception) {
                            // 无法处理的协议，忽略
                            android.util.Log.e("WEBVIEW", "无法处理的协议: $url", e)
                        }
                        return true
                    }
                }
                return false
            }
        }
    }

    private fun setupUrlBar() {
        urlEditText.setOnEditorActionListener { _, actionId, _ ->
            val url = urlEditText.text.toString().trim()
            if (url.isNotEmpty()) {
                loadUrl(url)
            }
            true
        }
    }

    private fun loadUrl(url: String) {
        var finalUrl = url
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            finalUrl = "https://$url"
        }
        webView.loadUrl(finalUrl)
    }

    private fun saveBookmark() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                linkRepository.addLink(
                    url = currentUrl,
                    title = currentTitle,
                    sourceApp = "手动收藏"
                )
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "已添加到链接收藏", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("BOOKMARK", "保存收藏失败", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "保存失败", Toast.LENGTH_SHORT).show()
                }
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
        wordStyles: {},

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
            
            // 先用textContent获取转义后的文本
            var temp = document.createElement('span');
            temp.textContent = translatedText;
            var escapedText = temp.innerHTML;
            
            // 替换英文单词为带样式的span
            escapedText = this.escapeAndStyleWords(escapedText);
            
            // 设置innerHTML以应用样式
            wrapper.innerHTML = escapedText;
            
            textNode.parentNode.replaceChild(wrapper, textNode);
            return wrapper;
        },
        
        escapeAndStyleWords: function(text) {
            var self = this;
            
            var matches = text.match(/\(([a-zA-Z]+)\)/g);
            if (matches && matches.length > 0) {
                var words = matches.map(function(m) { 
                    return m.replace(/[()]/g, ''); 
                });
                var uniqueWords = [...new Set(words.map(function(w) { return w.toLowerCase(); }))];
                
                // 按单词长度降序排序，优先处理较长的单词
                uniqueWords.sort(function(a, b) { return b.length - a.length; });
                
                uniqueWords.forEach(function(word) {
                    var regex = new RegExp('([\\u4e00-\\u9fa5]{0,2})\\(' + word + '\\)', 'gi');
                    var wordId = 'word_' + word.toLowerCase() + '_' + Math.random().toString(36).substr(2, 9);
                    
                    // 获取单词颜色
                    var wordColor = '#1a73e8'; // 默认蓝色
                    var isExcluded = false;
                    
                    if (self.wordStyles && self.wordStyles[word.toLowerCase()]) {
                        var style = self.wordStyles[word.toLowerCase()];
                        if (style === 'important') {
                            wordColor = '#F44336';
                        } else if (style === 'excluded') {
                            wordColor = '#4CAF50';
                            isExcluded = true;
                        }
                    }
                    
                    // 处理排除单词的显示规则
                    if (isExcluded) {
                        text = text.replace(regex, function(match, chineseChars) {
                            // 保留括号和英文单词，移除前面的汉字
                            return '(<span id="' + wordId + '" class="aibima-word" data-word="' + word.toLowerCase() + '" onclick="window.aibima.onWordClick(this.dataset.word)" style="cursor:pointer;text-decoration:underline;color:' + wordColor + ';">' + word + '</span>)';
                        });
                    } else {
                        // 正常单词，保留前面的汉字
                        text = text.replace(regex, function(match, chineseChars) {
                            return chineseChars + '(<span id="' + wordId + '" class="aibima-word" data-word="' + word.toLowerCase() + '" onclick="window.aibima.onWordClick(this.dataset.word)" style="cursor:pointer;text-decoration:underline;color:' + wordColor + ';">' + word + '</span>)';
                        });
                    }
                });
            }
            return text;
        },

        styleEnglishWords: function(element) {
            var self = this;
            var walk = function(node) {
                if (node.nodeType === Node.TEXT_NODE) {
                    var text = node.textContent;
                    // 只匹配括号内的英文单词，如 (why) 中的 why
                    var matches = text.match(/\(([a-zA-Z]+)\)/g);
                    if (matches && matches.length > 0) {
                        // 提取括号内的单词
                        var words = matches.map(function(m) { 
                            return m.replace(/[()]/g, ''); 
                        });
                        var uniqueWords = [...new Set(words.map(function(w) { return w.toLowerCase(); }))];
                        
                        // 按单词长度降序排序，优先处理较长的单词
                        uniqueWords.sort(function(a, b) { return b.length - a.length; });
                        
                        var html = text;
                        uniqueWords.forEach(function(word) {
                            var regex = new RegExp('([\\u4e00-\\u9fa5]{0,2})\\(' + word + '\\)', 'gi');
                            var wordId = 'word_' + word.toLowerCase() + '_' + Math.random().toString(36).substr(2, 9);
                            
                            // 获取单词颜色
                            var wordColor = '#1a73e8'; // 默认蓝色
                            var isExcluded = false;
                            
                            if (self.wordStyles && self.wordStyles[word.toLowerCase()]) {
                                var style = self.wordStyles[word.toLowerCase()];
                                if (style === 'important') {
                                    wordColor = '#F44336';
                                } else if (style === 'excluded') {
                                    wordColor = '#4CAF50';
                                    isExcluded = true;
                                }
                            }
                            
                            // 处理排除单词的显示规则
                            if (isExcluded) {
                                html = html.replace(regex, function(match, chineseChars) {
                                    // 保留括号和英文单词，移除前面的汉字
                                    return '(<span id="' + wordId + '" class="aibima-word" data-word="' + word.toLowerCase() + '" onclick="window.aibima.onWordClick(this.dataset.word)" style="cursor:pointer;text-decoration:underline;color:' + wordColor + ';">' + word + '</span>)';
                                });
                            } else {
                                // 正常单词，保留前面的汉字
                                html = html.replace(regex, function(match, chineseChars) {
                                    return chineseChars + '(<span id="' + wordId + '" class="aibima-word" data-word="' + word.toLowerCase() + '" onclick="window.aibima.onWordClick(this.dataset.word)" style="cursor:pointer;text-decoration:underline;color:' + wordColor + ';">' + word + '</span>)';
                                });
                            }
                        });
                        
                        if (html !== text) {
                            var temp = document.createElement('span');
                            temp.innerHTML = html;
                            node.parentNode.replaceChild(temp, node);
                        }
                    }
                } else if (node.nodeType === Node.ELEMENT_NODE) {
                    if (node.tagName.toLowerCase() !== 'script' && node.tagName.toLowerCase() !== 'style' && 
                        node.className !== 'aibima-word') { // 避免递归处理已添加的单词span
                        Array.from(node.childNodes).forEach(walk);
                    }
                }
            };
            
            walk(element);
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
        },

        applyWordStyles: function(wordStyles) {
            this.wordStyles = wordStyles;
            Object.keys(wordStyles).forEach(function(word) {
                var style = wordStyles[word];
                var elements = document.querySelectorAll('[data-word="' + word.toLowerCase() + '"]');
                elements.forEach(function(el) {
                    if (style === 'important') {
                        el.style.color = '#F44336';
                        el.style.fontWeight = 'bold';
                    } else if (style === 'excluded') {
                        el.style.color = '#4CAF50';
                        el.style.textDecoration = 'line-through';
                    } else {
                        el.style.color = '#2196F3';
                    }
                });
            });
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
            R.id.menu_home -> {
                webView.loadUrl("https://www.baidu.com")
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
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val importantWords = wordRepository.getImportantWords()
                val excludedWords = wordRepository.getExcludedWords()
                val wordStyles = mutableMapOf<String, String>()
                
                importantWords.forEach { word ->
                    wordStyles[word.word.lowercase()] = "important"
                }
                excludedWords.forEach { word ->
                    wordStyles[word.word.lowercase()] = "excluded"
                }
                
                val wordStylesJson = org.json.JSONObject(wordStyles as Map<String, String>).toString()
                
                withContext(Dispatchers.Main) {
                    webView.evaluateJavascript("window.aibimaTranslator.translatePage();", null)
                    
                    webView.postDelayed({
                        webView.evaluateJavascript(
                            "window.aibimaTranslator.applyWordStyles($wordStylesJson);",
                            null
                        )
                    }, 1000)
                }
            } catch (e: Exception) {
                android.util.Log.e("TRANSLATE", "Error loading word styles", e)
                withContext(Dispatchers.Main) {
                    webView.evaluateJavascript("window.aibimaTranslator.translatePage();", null)
                }
            }
        }
    }

    private fun restorePage() {
        if (!isTranslateScriptInjected) {
            Toast.makeText(this, "页面加载中，请稍后再试", Toast.LENGTH_SHORT).show()
            return
        }
        webView.evaluateJavascript("window.aibimaTranslator.restorePage();", null)
    }

    private fun showWordOptions(word: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val wordEntity = wordRepository.getWord(word)
            val isImportant = wordEntity?.type == WordType.IMPORTANT
            val isExcluded = wordEntity?.type == WordType.EXCLUDED
            
            withContext(Dispatchers.Main) {
                val bottomSheetDialog = BottomSheetDialog(this@MainActivity)
                val view = layoutInflater.inflate(R.layout.dialog_word_options, null)
                
                val wordTextView = view.findViewById<TextView>(R.id.wordTextView)
                val translateBtn = view.findViewById<TextView>(R.id.translateBtn)
                val importantBtn = view.findViewById<TextView>(R.id.importantBtn)
                val excludeBtn = view.findViewById<TextView>(R.id.excludeBtn)
                
                wordTextView.text = word
                
                if (isImportant) {
                    importantBtn.text = "取消重点单词"
                    importantBtn.setTextColor(Color.RED)
                }
                
                if (isExcluded) {
                    excludeBtn.text = "取消排除单词"
                    excludeBtn.setTextColor(Color.parseColor("#4CAF50"))
                }
                
                translateBtn.setOnClickListener {
                    translateWord(word)
                    bottomSheetDialog.dismiss()
                }
                
                importantBtn.setOnClickListener {
                    if (isImportant) {
                        toggleWordType(word, WordType.NORMAL)
                    } else {
                        toggleWordType(word, WordType.IMPORTANT)
                    }
                    bottomSheetDialog.dismiss()
                }
                
                excludeBtn.setOnClickListener {
                    if (isExcluded) {
                        toggleWordType(word, WordType.NORMAL)
                    } else {
                        toggleWordType(word, WordType.EXCLUDED)
                    }
                    bottomSheetDialog.dismiss()
                }
                
                bottomSheetDialog.setContentView(view)
                bottomSheetDialog.show()
            }
        }
    }

    private fun translateWord(word: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = translateService.translate(word)
                withContext(Dispatchers.Main) {
                    val dialog = AlertDialog.Builder(this@MainActivity)
                        .setTitle(word)
                        .setMessage(result.translated ?: word)
                        .setPositiveButton("确定", null)
                        .create()
                    dialog.show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "翻译失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun toggleWordType(word: String, type: WordType) {
        CoroutineScope(Dispatchers.IO).launch {
            when (type) {
                WordType.IMPORTANT -> {
                    wordRepository.markAsImportant(word)
                }
                WordType.EXCLUDED -> {
                    wordRepository.markAsExcluded(word)
                }
                WordType.NORMAL -> {
                    wordRepository.markAsNormal(word)
                }
            }
            
            withContext(Dispatchers.Main) {
                val message = when (type) {
                    WordType.IMPORTANT -> "已添加到重点单词"
                    WordType.EXCLUDED -> "已添加到排除单词"
                    WordType.NORMAL -> "已恢复为普通单词"
                }
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                updateWordStylesInWebView()
            }
        }
    }

    private fun updateWordStylesInWebView() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val importantWords = wordRepository.getImportantWords()
                val excludedWords = wordRepository.getExcludedWords()
                val wordStyles = mutableMapOf<String, String>()
                
                importantWords.forEach { word ->
                    wordStyles[word.word.lowercase()] = "important"
                }
                excludedWords.forEach { word ->
                    wordStyles[word.word.lowercase()] = "excluded"
                }
                
                val wordStylesJson = org.json.JSONObject(wordStyles as Map<String, String>).toString()
                
                withContext(Dispatchers.Main) {
                    webView.evaluateJavascript(
                        "window.aibimaTranslator.applyWordStyles($wordStylesJson);",
                        null
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("TRANSLATE", "Error updating word styles", e)
            }
        }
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
        fun onWordClick(word: String) {
            CoroutineScope(Dispatchers.Main).launch {
                showWordOptions(word.lowercase())
            }
        }

        @JavascriptInterface
        fun isWordExcluded(word: String): Boolean {
            return runBlocking {
                val wordEntity = wordRepository.getWord(word)
                wordEntity?.type == WordType.EXCLUDED
            }
        }

        @JavascriptInterface
        fun isWordImportant(word: String): Boolean {
            return runBlocking {
                val wordEntity = wordRepository.getWord(word)
                wordEntity?.type == WordType.IMPORTANT
            }
        }
    }
}
