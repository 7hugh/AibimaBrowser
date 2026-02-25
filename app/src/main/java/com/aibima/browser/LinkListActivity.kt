package com.aibima.browser

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aibima.browser.data.LinkEntity
import com.aibima.browser.data.LinkRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LinkListActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LinkAdapter
    private lateinit var repository: LinkRepository
    private lateinit var emptyView: View
    private var searchView: SearchView? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_link_list)
        
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "链接收藏"
        }
        
        repository = LinkRepository(this)
        initViews()
        observeLinks()
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        emptyView = findViewById(R.id.emptyView)
        
        adapter = LinkAdapter(
            onItemClick = { link -> openLink(link) },
            onItemLongClick = { link -> showLinkOptions(link) },
            onDeleteClick = { link -> confirmDelete(link) }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun observeLinks() {
        lifecycleScope.launch {
            repository.allLinks.collect { links ->
                adapter.submitList(links)
                updateEmptyView(links.isEmpty())
            }
        }
    }
    
    private fun updateEmptyView(isEmpty: Boolean) {
        emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
        recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    private fun openLink(link: LinkEntity) {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra("url", link.url)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
    }
    
    private fun showLinkOptions(link: LinkEntity): Boolean {
        val options = arrayOf("打开链接", "复制链接", "删除")
        MaterialAlertDialogBuilder(this)
            .setTitle(getDisplayTitle(link))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openLink(link)
                    1 -> copyLink(link.url)
                    2 -> confirmDelete(link)
                }
            }
            .show()
        return true
    }
    
    private fun getDisplayTitle(link: LinkEntity): String {
        return if (link.title.isNotEmpty()) link.title else link.url
    }
    
    private fun copyLink(url: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("链接", url)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "链接已复制", Toast.LENGTH_SHORT).show()
    }
    
    private fun confirmDelete(link: LinkEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle("删除链接")
            .setMessage("确定要删除这个链接吗？")
            .setPositiveButton("删除") { _, _ ->
                deleteLink(link)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun deleteLink(link: LinkEntity) {
        lifecycleScope.launch {
            repository.deleteLink(link)
            Snackbar.make(recyclerView, "链接已删除", Snackbar.LENGTH_SHORT)
                .setAction("撤销") {
                    lifecycleScope.launch {
                        repository.addLink(
                            url = link.url,
                            title = link.title,
                            sourceApp = link.sourceApp,
                            sharedText = link.sharedText
                        )
                    }
                }
                .show()
        }
    }
    
    private fun showAddLinkDialog() {
        val editText = EditText(this).apply {
            hint = "请输入或粘贴链接"
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.primaryClip?.getItemAt(0)?.text?.let { clipText ->
                val clipString = clipText.toString()
                if (clipString.startsWith("http://") || clipString.startsWith("https://")) {
                    setText(clipString)
                    setSelection(clipString.length)
                }
            }
        }
        
        MaterialAlertDialogBuilder(this)
            .setTitle("添加链接")
            .setView(editText)
            .setPositiveButton("添加") { _, _ ->
                val url = editText.text.toString().trim()
                if (url.isNotEmpty()) {
                    addLinkManually(url)
                } else {
                    Toast.makeText(this, "请输入链接", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun addLinkManually(url: String) {
        var finalUrl = url
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            finalUrl = "https://$url"
        }
        
        lifecycleScope.launch {
            try {
                repository.addLink(url = finalUrl, title = "", sourceApp = "手动添加")
                Toast.makeText(this@LinkListActivity, "链接已添加", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@LinkListActivity, "添加失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.link_list_menu, menu)
        
        val searchItem = menu?.findItem(R.id.menu_search)
        searchView = searchItem?.actionView as? SearchView
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return true
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) {
                    observeLinks()
                } else {
                    searchLinks(newText)
                }
                return true
            }
        })
        
        return true
    }
    
    private fun searchLinks(keyword: String) {
        lifecycleScope.launch {
            repository.searchLinks(keyword).collect { links ->
                adapter.submitList(links)
                updateEmptyView(links.isEmpty())
            }
        }
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.menu_add_link -> {
                showAddLinkDialog()
                true
            }
            R.id.menu_clear_all -> {
                confirmClearAll()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun confirmClearAll() {
        MaterialAlertDialogBuilder(this)
            .setTitle("清空所有链接")
            .setMessage("确定要删除所有收藏的链接吗？此操作不可撤销。")
            .setPositiveButton("清空") { _, _ ->
                lifecycleScope.launch {
                    repository.deleteAllLinks()
                    Toast.makeText(this@LinkListActivity, "已清空所有链接", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
