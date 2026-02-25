package com.aibima.browser.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY addTime DESC")
    fun getAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE type = :type ORDER BY addTime DESC")
    fun getWordsByType(type: WordType): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE word = :word LIMIT 1")
    suspend fun getWordById(word: String): WordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity)

    @Update
    suspend fun updateWord(word: WordEntity)

    @Delete
    suspend fun deleteWord(word: WordEntity)

    @Query("DELETE FROM words WHERE word = :word")
    suspend fun deleteWordById(word: String)

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM words WHERE type = :type")
    suspend fun getCountByType(type: WordType): Int

    @Query("SELECT * FROM words WHERE type = 'EXCLUDED'")
    suspend fun getExcludedWords(): List<WordEntity>

    @Query("SELECT * FROM words WHERE type = 'IMPORTANT'")
    suspend fun getImportantWords(): List<WordEntity>

    @Query("UPDATE words SET meetCount = meetCount + 1, lastMeetTime = :time WHERE word = :word")
    suspend fun incrementMeetCount(word: String, time: Long = System.currentTimeMillis())

    @Query("UPDATE words SET type = :type WHERE word = :word")
    suspend fun updateWordType(word: String, type: WordType)

    @Query("SELECT EXISTS(SELECT 1 FROM words WHERE word = :word AND type = 'EXCLUDED')")
    suspend fun isExcluded(word: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM words WHERE word = :word AND type = 'IMPORTANT')")
    suspend fun isImportant(word: String): Boolean
}
