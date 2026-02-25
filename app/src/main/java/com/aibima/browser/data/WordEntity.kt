package com.aibima.browser.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey
    val word: String,
    val chinese: String = "",
    val type: WordType = WordType.NORMAL,
    val meetCount: Int = 0,
    val addTime: Long = System.currentTimeMillis(),
    val lastMeetTime: Long = System.currentTimeMillis()
)

enum class WordType {
    NORMAL,      // 普通单词
    IMPORTANT,   // 重点单词
    EXCLUDED     // 排除单词（不再翻译）
}
