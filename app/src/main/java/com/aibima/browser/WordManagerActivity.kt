package com.aibima.browser

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aibima.browser.data.AppDatabase
import com.aibima.browser.data.WordEntity
import com.aibima.browser.data.WordRepository
import com.aibima.browser.data.WordType
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class WordManagerActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WordAdapter
    private lateinit var tabLayout: TabLayout
    private lateinit var tvStats: TextView
    private lateinit var searchView: SearchView
    
    private lateinit var wordRepository: WordRepository
    private var currentFilter: WordType? = null
    private var searchQuery: String = ""
    private var allWords: List<WordEntity> = emptyList()
    
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_word_manager)
        supportActionBar?.title = "单词管理"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        initViews()
        initTTS()
        initRepository()
        setupTabs()
        loadWords()
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.word_manager_menu, menu)
        return true
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewWords)
        tabLayout = findViewById(R.id.tabLayout)
        tvStats = findViewById(R.id.tvStats)
        searchView = findViewById(R.id.searchView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = WordAdapter(
            onWordClick = { word -> showWordDetail(word) },
            onPlayClick = { word -> speakWord(word.word) }
        )
        recyclerView.adapter = adapter

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchQuery = query ?: ""
                filterWords()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText ?: ""
                filterWords()
                return true
            }
        })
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
        val database = AppDatabase.getDatabase(this)
        wordRepository = WordRepository(database.wordDao())
    }

    private fun setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("全部"))
        tabLayout.addTab(tabLayout.newTab().setText("重点"))
        tabLayout.addTab(tabLayout.newTab().setText("排除"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentFilter = when (tab?.position) {
                    1 -> WordType.IMPORTANT
                    2 -> WordType.EXCLUDED
                    else -> null
                }
                filterWords()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadWords() {
        lifecycleScope.launch {
            wordRepository.allWords.collectLatest { words ->
                allWords = words
                filterWords()
                updateStats()
            }
        }
    }

    private fun filterWords() {
        val filtered = allWords.filter { word ->
            val matchesType = currentFilter == null || word.type == currentFilter
            val matchesSearch = searchQuery.isEmpty() ||
                    word.word.contains(searchQuery, ignoreCase = true) ||
                    word.chinese.contains(searchQuery, ignoreCase = true)
            matchesType && matchesSearch
        }
        adapter.submitList(filtered)
    }

    private fun updateStats() {
        lifecycleScope.launch {
            val total = wordRepository.getTotalCount()
            val important = wordRepository.getCountByType(WordType.IMPORTANT)
            val excluded = wordRepository.getCountByType(WordType.EXCLUDED)
            tvStats.text = "总计: $total | 重点: $important | 排除: $excluded"
        }
    }

    private fun showWordDetail(word: WordEntity) {
        val dialog = AlertDialog.Builder(this)
            .setTitle(word.word)
            .setMessage("""
                中文: ${word.chinese}
                类型: ${getTypeLabel(word.type)}
                见面次数: ${word.meetCount}
                添加时间: ${Date(word.addTime).toLocaleString()}
            """.trimIndent())
            .setPositiveButton("🔊 发音") { _, _ -> speakWord(word.word) }
            .setNeutralButton("关闭", null)
            .create()

        dialog.show()

        val buttonPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }

        when (word.type) {
            WordType.EXCLUDED -> {
                addColorButton(buttonPanel, "恢复翻译", android.graphics.Color.parseColor("#4CAF50")) {
                    lifecycleScope.launch {
                        wordRepository.markAsNormal(word.word)
                        dialog.dismiss()
                        Toast.makeText(this@WordManagerActivity, "已恢复: ${word.word}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            WordType.IMPORTANT -> {
                addColorButton(buttonPanel, "取消重点", android.graphics.Color.parseColor("#9E9E9E")) {
                    lifecycleScope.launch {
                        wordRepository.markAsNormal(word.word)
                        dialog.dismiss()
                        Toast.makeText(this@WordManagerActivity, "已取消重点: ${word.word}", Toast.LENGTH_SHORT).show()
                    }
                }
                addColorButton(buttonPanel, "排除翻译", android.graphics.Color.parseColor("#ff6b6b")) {
                    lifecycleScope.launch {
                        wordRepository.markAsExcluded(word.word, word.chinese)
                        dialog.dismiss()
                        Toast.makeText(this@WordManagerActivity, "已排除: ${word.word}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            else -> {
                addColorButton(buttonPanel, "标记为重点", android.graphics.Color.parseColor("#FF5722")) {
                    lifecycleScope.launch {
                        wordRepository.markAsImportant(word.word, word.chinese)
                        dialog.dismiss()
                        Toast.makeText(this@WordManagerActivity, "已标记为重点: ${word.word}", Toast.LENGTH_SHORT).show()
                    }
                }
                addColorButton(buttonPanel, "排除翻译", android.graphics.Color.parseColor("#ff6b6b")) {
                    lifecycleScope.launch {
                        wordRepository.markAsExcluded(word.word, word.chinese)
                        dialog.dismiss()
                        Toast.makeText(this@WordManagerActivity, "已排除: ${word.word}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        addColorButton(buttonPanel, "删除单词", android.graphics.Color.parseColor("#f44336")) {
            AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定要删除单词 \"${word.word}\" 吗？")
                .setPositiveButton("删除") { _, _ ->
                    lifecycleScope.launch {
                        wordRepository.deleteWord(word)
                        dialog.dismiss()
                        Toast.makeText(this@WordManagerActivity, "已删除: ${word.word}", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("取消", null)
                .show()
        }

        dialog.setView(buttonPanel)
    }

    private fun addColorButton(parent: LinearLayout, text: String, color: Int, onClick: () -> Unit) {
        Button(this).apply {
            this.text = text
            setBackgroundColor(color)
            setTextColor(android.graphics.Color.WHITE)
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

    private fun speakWord(word: String) {
        if (ttsReady) {
            textToSpeech?.speak(word, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            Toast.makeText(this, "语音功能未就绪", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getTypeLabel(type: WordType): String {
        return when (type) {
            WordType.IMPORTANT -> "重点词汇"
            WordType.EXCLUDED -> "排除词汇"
            WordType.NORMAL -> "普通词汇"
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.menu_clear_all -> {
                showClearAllDialog()
                true
            }
            R.id.menu_clear_normal -> {
                showClearNormalDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun showClearAllDialog() {
        AlertDialog.Builder(this)
            .setTitle("清空所有单词")
            .setMessage("确定要清空所有单词吗？此操作不可撤销。")
            .setPositiveButton("清空") { _, _ ->
                lifecycleScope.launch {
                    allWords.forEach { word ->
                        wordRepository.deleteWord(word)
                    }
                    Toast.makeText(this@WordManagerActivity, "已清空所有单词", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun showClearNormalDialog() {
        AlertDialog.Builder(this)
            .setTitle("清空普通单词")
            .setMessage("确定要清空所有普通单词吗？重点和排除单词将保留。")
            .setPositiveButton("清空") { _, _ ->
                lifecycleScope.launch {
                    allWords.filter { it.type == WordType.NORMAL }.forEach { word ->
                        wordRepository.deleteWord(word)
                    }
                    Toast.makeText(this@WordManagerActivity, "已清空普通单词", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, WordManagerActivity::class.java))
        }
    }
}
