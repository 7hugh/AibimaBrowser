package com.aibima.browser

import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.aibima.browser.data.AppDatabase
import com.aibima.browser.data.WordEntity
import com.aibima.browser.data.WordRepository
import com.aibima.browser.data.WordType
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*
import kotlin.math.min

class ReviewActivity : AppCompatActivity() {

    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var chipGroupWords: ChipGroup
    private lateinit var tvArticle: TextView
    private lateinit var tvLoading: TextView
    private lateinit var loadingProgress: ProgressBar
    private lateinit var tvNoWords: TextView
    private lateinit var btnPrev: Button
    private lateinit var btnRetry: Button
    private lateinit var btnNext: Button
    
    private lateinit var wordRepository: WordRepository
    private lateinit var translateService: com.aibima.browser.TranslateService
    
    private var allWords: List<WordEntity> = emptyList()
    private var currentGroupIndex = 0
    private var totalGroups = 0
    private var currentWords: List<WordEntity> = emptyList()
    private val skippedWords = mutableSetOf<String>()
    private val reviewedWords = mutableSetOf<String>()
    
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    
    private val WORDS_PER_GROUP = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review)
        
        supportActionBar?.title = "📚 重点词汇复习"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        initViews()
        initTTS()
        initRepository()
        loadWordsForReview()
        
        btnPrev.setOnClickListener { prevGroup() }
        btnRetry.setOnClickListener { retryCurrentGroup() }
        btnNext.setOnClickListener { nextGroup() }
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.review_menu, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                saveReviewedWords()
                finish()
                true
            }
            R.id.menu_finish -> {
                saveReviewedWords()
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun initViews() {
        tvProgress = findViewById(R.id.tvProgress)
        progressBar = findViewById(R.id.progressBar)
        chipGroupWords = findViewById(R.id.chipGroupWords)
        tvArticle = findViewById(R.id.tvArticle)
        tvLoading = findViewById(R.id.tvLoading)
        loadingProgress = findViewById(R.id.loadingProgress)
        tvNoWords = findViewById(R.id.tvNoWords)
        btnPrev = findViewById(R.id.btnPrev)
        btnRetry = findViewById(R.id.btnRetry)
        btnNext = findViewById(R.id.btnNext)
    }
    
    private fun initTTS() {
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
                ttsReady = true
            }
        }
    }
    
    private fun initRepository() {
        val db = AppDatabase.getDatabase(this)
        wordRepository = WordRepository(db.wordDao())
        translateService = TranslateService(this)
    }
    
    private fun loadWordsForReview() {
        lifecycleScope.launch {
            val importantWords = wordRepository.getImportantWords()
            
            allWords = importantWords.sortedBy { it.lastMeetTime ?: 0L }
            
            totalGroups = if (allWords.isEmpty()) 0 else (allWords.size + WORDS_PER_GROUP - 1) / WORDS_PER_GROUP
            
            if (totalGroups == 0) {
                showNoWords()
                return@launch
            }
            
            currentGroupIndex = 0
            loadCurrentGroup()
        }
    }
    
    private fun showNoWords() {
        tvNoWords.visibility = View.VISIBLE
        tvArticle.visibility = View.GONE
        tvLoading.visibility = View.GONE
        loadingProgress.visibility = View.GONE
        chipGroupWords.visibility = View.GONE
        btnPrev.visibility = View.GONE
        btnRetry.visibility = View.GONE
        btnNext.visibility = View.GONE
        tvProgress.text = "暂无重点词汇"
        progressBar.progress = 0
    }
    
    private fun loadCurrentGroup() {
        val start = currentGroupIndex * WORDS_PER_GROUP
        val end = min(start + WORDS_PER_GROUP, allWords.size)
        currentWords = allWords.subList(start, end)
        
        skippedWords.clear()
        
        updateProgress()
        displayWordTags()
        generateArticle()
        updateNavButtons()
    }
    
    private fun updateProgress() {
        val progress = ((currentGroupIndex + 1) * 100) / totalGroups
        progressBar.progress = progress
        tvProgress.text = "第 ${currentGroupIndex + 1} 组 / 共 $totalGroups 组"
    }
    
    private fun displayWordTags() {
        chipGroupWords.removeAllViews()
        val now = System.currentTimeMillis()
        
        for (word in currentWords) {
            val chip = Chip(this).apply {
                text = word.word
                isClickable = true
                
                // 设置Chip大小和样式 - 进一步压缩
                chipMinHeight = 24f // 进一步压缩高度
                textSize = 8f // 进一步减小字体
                setPadding(4, 1, 4, 1) // 进一步减小内边距
                chipStartPadding = 6f
                chipEndPadding = 6f
                
                val isSkipped = skippedWords.contains(word.word.lowercase())
                
                if (isSkipped) {
                    setChipBackgroundColorResource(android.R.color.darker_gray)
                    setTextColor(Color.WHITE)
                    text = "${word.word} (已跳过)"
                } else {
                    val lastMeetTime = word.lastMeetTime
                    if (lastMeetTime != null && lastMeetTime > 0) {
                        val diffDays = (now - lastMeetTime) / (1000 * 60 * 60 * 24)
                        when {
                            diffDays > 7 -> {
                                setChipBackgroundColorResource(android.R.color.holo_red_light)
                                setTextColor(Color.WHITE)
                            }
                            diffDays > 3 -> {
                                setChipBackgroundColorResource(android.R.color.holo_orange_light)
                                setTextColor(Color.WHITE)
                            }
                            else -> {
                                setChipBackgroundColorResource(android.R.color.holo_green_light)
                                setTextColor(Color.WHITE)
                            }
                        }
                    } else {
                        setChipBackgroundColorResource(android.R.color.holo_red_light)
                        setTextColor(Color.WHITE)
                    }
                }
                
                setOnClickListener {
                    showWordDetailDialog(word)
                }
            }
            chipGroupWords.addView(chip)
        }
    }
    
    private fun generateArticle() {
        tvArticle.visibility = View.GONE
        tvLoading.visibility = View.VISIBLE
        loadingProgress.visibility = View.VISIBLE
        tvNoWords.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val wordList = currentWords
                    .filter { !skippedWords.contains(it.word.lowercase()) }
                    .map { it.word }
                
                android.util.Log.d("REVIEW", "Words to generate article: $wordList")
                
                if (wordList.isEmpty()) {
                    tvArticle.text = "本组所有单词都已跳过，请进入下一组"
                    tvArticle.visibility = View.VISIBLE
                    tvLoading.visibility = View.GONE
                    loadingProgress.visibility = View.GONE
                    return@launch
                }
                
                val article = generateArticleWithAI(wordList)
                android.util.Log.d("REVIEW", "Generated article length: ${article.length}")
                
                displayArticle(article, wordList)
                
                wordList.forEach { word ->
                    reviewedWords.add(word.lowercase())
                }
            } catch (e: Exception) {
                android.util.Log.e("REVIEW", "Error generating article", e)
                tvArticle.text = "生成文章失败: ${e.message}\n\n请检查API配置后重试"
                tvArticle.visibility = View.VISIBLE
                tvLoading.visibility = View.GONE
                loadingProgress.visibility = View.GONE
            }
        }
    }
    
    private suspend fun generateArticleWithAI(words: List<String>): String {
        val topics = listOf("日常生活", "科技发展", "自然环境", "人物故事", "工作学习", "旅行冒险", "美食文化", "体育运动")
        val randomTopic = topics.random()
        val randomSeed = (0..10000).random()
        
        val prompt = """
你是一个英语学习助手。请根据以下单词编写一段简短的英文故事，帮助学习者复习这些单词。

要求：
1. 文章主题：$randomTopic
2. 故事编号：$randomSeed（请根据这个编号创造不同的故事）
3. 文章要自然流畅，有简单的情节
4. 除了指定的复习单词外，尽量使用简单的常用词汇
5. 复习单词在文章中用下划线标记，格式为：___单词___
6. 每个句子尽量包含 2-3 个复习单词，以减少句子数量
7. 文章约 4-6 句话即可
8. 每句英文后面紧跟一句中文翻译

复习单词列表：
${words.joinToString(", ")}

请严格按照以下格式输出（每句英文后紧跟中文翻译）：

[文章]
English sentence 1 with ___word1___ and ___word2___.
中文翻译1

English sentence 2 with ___word3___, ___word4___ and ___word5___.
中文翻译2

[单词释义]
单词1: 中文意思
单词2: 中文意思
""".trimIndent()

        val systemPrompt = "你是一个专业的英语学习助手，擅长编写有趣的英语学习材料。每次都要创造不同的故事。"
        
        val result = translateService.chat(prompt, systemPrompt)
        
        if (result.success && !result.translated.isNullOrBlank()) {
            return result.translated
        } else {
            throw Exception(result.error ?: "API调用失败")
        }
    }
    
    private fun displayArticle(content: String, wordList: List<String>) {
        val parts = content.split("[文章]", "[单词释义]")
        
        var articleText = ""
        var wordDefinitions = ""
        
        if (parts.size >= 2) articleText = parts[1].trim()
        if (parts.size >= 3) wordDefinitions = parts[2].trim()
        
        val wordTranslations = mutableMapOf<String, String>()
        if (wordDefinitions.isNotBlank()) {
            wordDefinitions.lines().forEach { line ->
                val match = Regex("^(\\w+)\\s*[:：]\\s*(.+)$").find(line)
                if (match != null) {
                    wordTranslations[match.groupValues[1].lowercase()] = match.groupValues[2].trim()
                }
            }
        }
        
        wordList.forEach { word ->
            if (!wordTranslations.containsKey(word.lowercase())) {
                wordTranslations[word.lowercase()] = "(点击查看释义)"
            }
        }
        
        val lines = articleText.lines().filter { it.isNotBlank() }
        val builder = SpannableStringBuilder()
        
        for (line in lines) {
            val isEnglish = line.first().isLetter() && line.first().isUpperCase()
            
            if (isEnglish) {
                var processedLine = line
                for (word in wordList) {
                    val pattern = "___${word}___"
                    if (processedLine.contains(pattern)) {
                        processedLine = processedLine.replace(pattern, "($word)")
                    }
                }
                
                val spannable = SpannableStringBuilder(processedLine)
                for (word in wordList) {
                    val target = "($word)"
                    var startIndex = processedLine.indexOf(target)
                    
                    while (startIndex >= 0) {
                        val endIndex = startIndex + target.length
                        val clickableSpan = object : ClickableSpan() {
                            override fun onClick(widget: View) {
                                showWordPopup(word, wordTranslations[word.lowercase()] ?: "")
                            }
                        }
                        spannable.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        startIndex = processedLine.indexOf(target, endIndex)
                    }
                }
                
                builder.append(spannable).append("\n")
            } else {
                builder.append(line).append("\n\n")
            }
        }
        
        tvArticle.movementMethod = LinkMovementMethod.getInstance()
        tvArticle.text = builder
        tvArticle.visibility = View.VISIBLE
        tvLoading.visibility = View.GONE
        loadingProgress.visibility = View.GONE
    }
    
    private fun showWordPopup(word: String, translation: String) {
        val currentWord = currentWords.find { it.word.equals(word, ignoreCase = true) }
        val isImportant = currentWord?.type == WordType.IMPORTANT
        val isExcluded = currentWord?.type == WordType.EXCLUDED
        
        val buttonPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 20)
        }
        
        val messageText = TextView(this).apply {
            text = "释义: ${currentWord?.chinese ?: translation}"
            textSize = 16f
            setPadding(0, 0, 0, 30)
        }
        buttonPanel.addView(messageText)
        
        var dialog: AlertDialog? = null
        
        addColorButton(buttonPanel, "🔊 发音", Color.parseColor("#1a73e8")) {
            speakWord(word)
        }
        
        addColorButton(buttonPanel, "本次不复习", Color.parseColor("#FF9800")) {
            skippedWords.add(word.lowercase())
            Toast.makeText(this, "已跳过: $word", Toast.LENGTH_SHORT).show()
            displayWordTags()
            dialog?.dismiss()
        }
        
        if (isImportant) {
            addColorButton(buttonPanel, "取消为重点单词", Color.parseColor("#f44336")) {
                lifecycleScope.launch {
                    wordRepository.markAsNormal(word.lowercase())
                    Toast.makeText(this@ReviewActivity, "已取消重点单词: $word", Toast.LENGTH_SHORT).show()
                    loadWordsForReview()
                }
                dialog?.dismiss()
            }
        }
        
        if (isExcluded) {
            addColorButton(buttonPanel, "取消为排除单词", Color.parseColor("#4CAF50")) {
                lifecycleScope.launch {
                    wordRepository.markAsNormal(word.lowercase())
                    Toast.makeText(this@ReviewActivity, "已取消排除单词: $word", Toast.LENGTH_SHORT).show()
                    loadWordsForReview()
                }
                dialog?.dismiss()
            }
        }
        
        addColorButton(buttonPanel, "关闭", Color.parseColor("#9E9E9E")) {
            dialog?.dismiss()
        }
        
        dialog = AlertDialog.Builder(this)
            .setTitle(word)
            .setView(buttonPanel)
            .create()
        
        dialog.show()
    }
    
    private fun addColorButton(parent: LinearLayout, text: String, color: Int, onClick: () -> Unit) {
        Button(this).apply {
            this.text = text
            setBackgroundColor(color)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 10, 0, 10)
            }
            setOnClickListener { onClick() }
            parent.addView(this)
        }
    }
    
    private fun showWordDetailDialog(word: WordEntity) {
        val isImportant = word.type == WordType.IMPORTANT
        val isExcluded = word.type == WordType.EXCLUDED
        
        val dialog = AlertDialog.Builder(this)
            .setTitle(word.word)
            .setMessage("""
                中文: ${word.chinese}
                见面次数: ${word.meetCount}
                上次见面: ${formatTimeAgo(word.lastMeetTime)}
            """.trimIndent())
            .setPositiveButton(if (isImportant) "🔊 发音\n取消为重点单词" else "🔊 发音") { _, _ -> 
                speakWord(word.word)
                if (isImportant) {
                    lifecycleScope.launch {
                        wordRepository.markAsNormal(word.word)
                        Toast.makeText(this@ReviewActivity, "已取消重点单词: ${word.word}", Toast.LENGTH_SHORT).show()
                        loadCurrentGroup() // 重新加载当前组
                    }
                }
            }
            .setNeutralButton("本次不复习") { _, _ ->
                skippedWords.add(word.word.lowercase())
                Toast.makeText(this, "已跳过: ${word.word}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(if (isExcluded) "取消为排除单词" else "关闭") { _, _ ->
                if (isExcluded) {
                    lifecycleScope.launch {
                        wordRepository.markAsNormal(word.word)
                        Toast.makeText(this@ReviewActivity, "已取消排除单词: ${word.word}", Toast.LENGTH_SHORT).show()
                        loadCurrentGroup() // 重新加载当前组
                    }
                }
            }
            .create()
        
        dialog.show()
    }
    
    private fun formatTimeAgo(timestamp: Long?): String {
        if (timestamp == null || timestamp == 0L) return "从未遇见"
        
        val diffMs = System.currentTimeMillis() - timestamp
        val diffDays = diffMs / (1000 * 60 * 60 * 24)
        
        return when {
            diffDays == 0L -> "今天"
            diffDays == 1L -> "昨天"
            diffDays < 7 -> "${diffDays}天前"
            diffDays < 30 -> "${diffDays / 7}周前"
            diffDays < 365 -> "${diffDays / 30}个月前"
            else -> "${diffDays / 365}年前"
        }
    }
    
    private fun speakWord(word: String) {
        if (ttsReady) {
            textToSpeech?.speak(word, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            Toast.makeText(this, "语音功能未就绪", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateNavButtons() {
        btnPrev.visibility = if (currentGroupIndex > 0) View.VISIBLE else View.INVISIBLE
        
        if (currentGroupIndex >= totalGroups - 1) {
            btnNext.text = "完成"
        } else {
            btnNext.text = "下一组"
        }
    }
    
    private fun prevGroup() {
        if (currentGroupIndex > 0) {
            saveReviewedWords()
            currentGroupIndex--
            loadCurrentGroup()
        }
    }
    
    private fun nextGroup() {
        if (currentGroupIndex < totalGroups - 1) {
            saveReviewedWords()
            currentGroupIndex++
            loadCurrentGroup()
        } else {
            saveReviewedWords()
            finish()
        }
    }
    
    private fun retryCurrentGroup() {
        currentWords = currentWords.filter { !skippedWords.contains(it.word.lowercase()) }
        
        if (currentWords.isEmpty()) {
            Toast.makeText(this, "本组所有单词都已跳过，请进入下一组", Toast.LENGTH_SHORT).show()
            return
        }
        
        skippedWords.clear()
        displayWordTags()
        generateArticle()
    }
    
    private fun saveReviewedWords() {
        lifecycleScope.launch {
            reviewedWords.forEach { word ->
                wordRepository.incrementMeetCount(word)
            }
        }
    }
    
    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
    
    companion object {
        fun start(context: android.content.Context) {
            context.startActivity(android.content.Intent(context, ReviewActivity::class.java))
        }
    }
}
