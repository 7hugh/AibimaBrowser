package com.aibima.browser.data

import kotlinx.coroutines.flow.Flow

class WordRepository(private val wordDao: WordDao) {

    val allWords: Flow<List<WordEntity>> = wordDao.getAllWords()

    fun getWordsByType(type: WordType): Flow<List<WordEntity>> {
        return wordDao.getWordsByType(type)
    }

    suspend fun getWord(word: String): WordEntity? {
        return wordDao.getWordById(word)
    }

    suspend fun addWord(word: WordEntity) {
        wordDao.insertWord(word)
    }

    suspend fun updateWord(word: WordEntity) {
        wordDao.updateWord(word)
    }

    suspend fun deleteWord(word: WordEntity) {
        wordDao.deleteWord(word)
    }

    suspend fun deleteWord(word: String) {
        wordDao.deleteWordById(word)
    }

    suspend fun getTotalCount(): Int {
        return wordDao.getTotalCount()
    }

    suspend fun getCountByType(type: WordType): Int {
        return wordDao.getCountByType(type)
    }

    suspend fun getExcludedWords(): List<WordEntity> {
        return wordDao.getExcludedWords()
    }

    suspend fun getImportantWords(): List<WordEntity> {
        return wordDao.getImportantWords()
    }

    suspend fun incrementMeetCount(word: String) {
        wordDao.incrementMeetCount(word)
    }

    suspend fun markAsImportant(word: String, chinese: String = "") {
        val existing = wordDao.getWordById(word)
        if (existing != null) {
            wordDao.updateWordType(word, WordType.IMPORTANT)
        } else {
            wordDao.insertWord(WordEntity(
                word = word,
                chinese = chinese,
                type = WordType.IMPORTANT
            ))
        }
    }

    suspend fun markAsExcluded(word: String, chinese: String = "") {
        val existing = wordDao.getWordById(word)
        if (existing != null) {
            wordDao.updateWordType(word, WordType.EXCLUDED)
        } else {
            wordDao.insertWord(WordEntity(
                word = word,
                chinese = chinese,
                type = WordType.EXCLUDED
            ))
        }
    }

    suspend fun markAsNormal(word: String) {
        wordDao.updateWordType(word, WordType.NORMAL)
    }

    suspend fun isExcluded(word: String): Boolean {
        return wordDao.isExcluded(word)
    }

    suspend fun isImportant(word: String): Boolean {
        return wordDao.isImportant(word)
    }
}
