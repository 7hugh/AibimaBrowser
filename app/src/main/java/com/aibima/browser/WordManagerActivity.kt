package com.aibima.browser

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import java.io.*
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
    
    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        val isSelectionMode = adapter.selectionMode
        val selectedCount = adapter.getSelectedWords().size
        
        menu?.findItem(R.id.menu_add_word)?.isVisible = !isSelectionMode
        menu?.findItem(R.id.menu_select_mode)?.isVisible = !isSelectionMode
        menu?.findItem(R.id.menu_export_csv)?.isVisible = !isSelectionMode
        menu?.findItem(R.id.menu_import_csv)?.isVisible = !isSelectionMode
        menu?.findItem(R.id.menu_clear_all)?.isVisible = !isSelectionMode
        menu?.findItem(R.id.menu_clear_normal)?.isVisible = !isSelectionMode
        
        menu?.findItem(R.id.menu_batch_delete)?.isVisible = isSelectionMode && selectedCount > 0
        menu?.findItem(R.id.menu_cancel_select)?.isVisible = isSelectionMode
        
        return super.onPrepareOptionsMenu(menu)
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
        adapter.onSelectionChanged = { count ->
            updateSelectionMenu(count)
        }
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
            R.id.menu_add_word -> {
                showAddWordDialog()
                true
            }
            R.id.menu_select_mode -> {
                enterSelectionMode()
                true
            }
            R.id.menu_batch_delete -> {
                batchDeleteSelected()
                true
            }
            R.id.menu_cancel_select -> {
                exitSelectionMode()
                true
            }
            R.id.menu_export_csv -> {
                exportCSV()
                true
            }
            R.id.menu_import_csv -> {
                importCSV()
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
    
    private fun showAddWordDialog() {
        val dialog = android.app.AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogView = inflater.inflate(android.R.layout.simple_list_item_1, null)
        
        val container = android.widget.LinearLayout(this)
        container.orientation = android.widget.LinearLayout.VERTICAL
        container.setPadding(50, 20, 50, 20)
        
        val etWord = android.widget.EditText(this)
        etWord.hint = "输入英文单词"
        etWord.layoutParams = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, 16)
        }
        container.addView(etWord)
        
        val etChinese = android.widget.EditText(this)
        etChinese.hint = "输入中文释义"
        etChinese.layoutParams = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        container.addView(etChinese)
        
        dialog.setTitle("添加单词")
            .setView(container)
            .setPositiveButton("添加") { _, _ ->
                val word = etWord.text.toString().trim()
                val chinese = etChinese.text.toString().trim()
                
                if (word.isNotEmpty()) {
                    lifecycleScope.launch {
                        val existingWord = wordRepository.getWord(word)
                        if (existingWord == null) {
                            wordRepository.addWord(
                                com.aibima.browser.data.WordEntity(
                                    word = word,
                                    chinese = chinese,
                                    type = com.aibima.browser.data.WordType.NORMAL
                                )
                            )
                            android.widget.Toast.makeText(this@WordManagerActivity, "已添加: $word", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            android.widget.Toast.makeText(this@WordManagerActivity, "单词已存在: $word", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    android.widget.Toast.makeText(this, "请输入单词", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun enterSelectionMode() {
        adapter.enableSelectionMode(true)
        invalidateOptionsMenu()
    }
    
    private fun exitSelectionMode() {
        adapter.enableSelectionMode(false)
        invalidateOptionsMenu()
    }
    
    private fun updateSelectionMenu(selectedCount: Int) {
        invalidateOptionsMenu()
    }
    
    private fun batchDeleteSelected() {
        val selectedWords = adapter.getSelectedWords()
        if (selectedWords.isEmpty()) {
            android.widget.Toast.makeText(this, "请选择要删除的单词", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        
        android.app.AlertDialog.Builder(this)
            .setTitle("批量删除")
            .setMessage("确定要删除选中的 ${selectedWords.size} 个单词吗？")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    selectedWords.forEach {word ->
                        wordRepository.deleteWord(word)
                    }
                    android.widget.Toast.makeText(this@WordManagerActivity, "已删除 ${selectedWords.size} 个单词", android.widget.Toast.LENGTH_SHORT).show()
                    exitSelectionMode()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun exportCSV() {
        lifecycleScope.launch {
            try {
                val words = allWords
                
                if (words.isEmpty()) {
                    Toast.makeText(this@WordManagerActivity, "暂无单词可导出", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val csvContent = StringBuilder()
                csvContent.append("word,chinese,type,meetCount,addTime,lastMeetTime\n")
                
                words.forEach { word ->
                    csvContent.append("${word.word},${word.chinese},${word.type},${word.meetCount},${word.addTime},${word.lastMeetTime ?: 0}\n")
                }
                
                val file = File(externalCacheDir, "words_${System.currentTimeMillis()}.csv")
                file.writeText(csvContent.toString())
                
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    this@WordManagerActivity,
                    "com.aibima.browser.fileprovider",
                    file
                )
                
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/csv"
                intent.putExtra(Intent.EXTRA_STREAM, uri)
                intent.putExtra(Intent.EXTRA_SUBJECT, "单词表导出")
                intent.putExtra(Intent.EXTRA_TEXT, "这是从爱比码浏览器导出的单词表")
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(Intent.createChooser(intent, "导出到"))
                
            } catch (e: Exception) {
                android.util.Log.e("EXPORT", "导出CSV失败", e)
                Toast.makeText(this@WordManagerActivity, "导出失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun importCSV() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "text/csv"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        startActivityForResult(intent, 1001)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                lifecycleScope.launch {
                    try {
                        val inputStream = contentResolver.openInputStream(uri)
                        val reader = BufferedReader(InputStreamReader(inputStream))
                        
                        var line: String?
                        var importedCount = 0
                        var skippedCount = 0
                        
                        // 跳过表头
                        reader.readLine()
                        
                        while (reader.readLine().also { line = it } != null) {
                            val parts = line?.split(",")
                            if (parts != null && parts.size >= 3) {
                                val word = parts[0].trim()
                                val chinese = if (parts.size > 1) parts[1].trim() else ""
                                val typeStr = if (parts.size > 2) parts[2].trim() else "NORMAL"
                                
                                if (word.isNotEmpty()) {
                                    val type = when (typeStr) {
                                        "IMPORTANT" -> WordType.IMPORTANT
                                        "EXCLUDED" -> WordType.EXCLUDED
                                        else -> WordType.NORMAL
                                    }
                                    
                                    val existingWord = wordRepository.getWord(word)
                                    if (existingWord == null) {
                                        wordRepository.addWord(
                                            WordEntity(
                                                word = word,
                                                chinese = chinese,
                                                type = type
                                            )
                                        )
                                        importedCount++
                                    } else {
                                        skippedCount++
                                    }
                                }
                            }
                        }
                        
                        reader.close()
                        inputStream?.close()
                        
                        Toast.makeText(this@WordManagerActivity, "导入完成: 成功 $importedCount, 跳过 $skippedCount", Toast.LENGTH_SHORT).show()
                        
                    } catch (e: Exception) {
                        android.util.Log.e("IMPORT", "导入CSV失败", e)
                        Toast.makeText(this@WordManagerActivity, "导入失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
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
