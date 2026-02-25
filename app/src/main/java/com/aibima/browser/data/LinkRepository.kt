package com.aibima.browser.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

class LinkRepository(context: Context) {
    private val linkDao: LinkDao = AppDatabase.getDatabase(context).linkDao()
    
    val allLinks: Flow<List<LinkEntity>> = linkDao.getAllLinks()
    val linkCount: Flow<Int> = linkDao.getLinkCount()
    
    fun searchLinks(keyword: String): Flow<List<LinkEntity>> {
        return linkDao.searchLinks("%$keyword%")
    }
    
    suspend fun addLink(url: String, title: String = "", sourceApp: String = "", sharedText: String = "") {
        val existingLink = linkDao.getLinkByUrl(url)
        if (existingLink != null) {
            val updatedLink = existingLink.copy(
                visitCount = existingLink.visitCount + 1,
                lastVisitTime = System.currentTimeMillis()
            )
            linkDao.updateLink(updatedLink)
        } else {
            var finalTitle = title
            if (finalTitle.isEmpty()) {
                finalTitle = fetchPageTitle(url)
            }
            
            val newLink = LinkEntity(
                url = url,
                title = finalTitle,
                sourceApp = sourceApp,
                sharedText = sharedText
            )
            linkDao.insertLink(newLink)
            
            if (finalTitle.isEmpty()) {
                updateTitleAsync(url)
            }
        }
    }
    
    private suspend fun fetchPageTitle(url: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(5000)
                    .get()
                doc.title() ?: ""
            } catch (e: Exception) {
                Log.e("LinkRepository", "获取标题失败: $url", e)
                ""
            }
        }
    }
    
    private fun updateTitleAsync(url: String) {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                delay(2000)
                val title = fetchPageTitle(url)
                if (title.isNotEmpty()) {
                    val existingLink = linkDao.getLinkByUrl(url)
                    if (existingLink != null && existingLink.title.isEmpty()) {
                        val updatedLink = existingLink.copy(title = title)
                        linkDao.updateLink(updatedLink)
                        Log.d("LinkRepository", "更新标题成功: $title")
                    }
                }
            } catch (e: Exception) {
                Log.e("LinkRepository", "异步更新标题失败", e)
            }
        }
    }
    
    suspend fun deleteLink(link: LinkEntity) {
        linkDao.deleteLink(link)
    }
    
    suspend fun deleteLinkById(id: Long) {
        linkDao.deleteLinkById(id)
    }
    
    suspend fun deleteAllLinks() {
        linkDao.deleteAllLinks()
    }
    
    suspend fun updateLinkTitle(url: String, title: String) {
        val existingLink = linkDao.getLinkByUrl(url)
        if (existingLink != null) {
            val updatedLink = existingLink.copy(title = title)
            linkDao.updateLink(updatedLink)
        }
    }
}
