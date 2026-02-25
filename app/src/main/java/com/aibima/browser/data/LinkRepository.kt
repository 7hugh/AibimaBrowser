package com.aibima.browser.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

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
            val newLink = LinkEntity(
                url = url,
                title = title,
                sourceApp = sourceApp,
                sharedText = sharedText
            )
            linkDao.insertLink(newLink)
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
}
