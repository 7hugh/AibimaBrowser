package com.aibima.browser.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkDao {
    @Query("SELECT * FROM links ORDER BY addTime DESC")
    fun getAllLinks(): Flow<List<LinkEntity>>
    
    @Query("SELECT * FROM links WHERE url = :url LIMIT 1")
    suspend fun getLinkByUrl(url: String): LinkEntity?
    
    @Query("SELECT * FROM links WHERE title LIKE :keyword OR url LIKE :keyword OR sharedText LIKE :keyword ORDER BY addTime DESC")
    fun searchLinks(keyword: String): Flow<List<LinkEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(link: LinkEntity): Long
    
    @Update
    suspend fun updateLink(link: LinkEntity)
    
    @Delete
    suspend fun deleteLink(link: LinkEntity)
    
    @Query("DELETE FROM links WHERE id = :id")
    suspend fun deleteLinkById(id: Long)
    
    @Query("DELETE FROM links")
    suspend fun deleteAllLinks()
    
    @Query("SELECT COUNT(*) FROM links")
    fun getLinkCount(): Flow<Int>
}
