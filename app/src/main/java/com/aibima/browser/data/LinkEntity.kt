package com.aibima.browser.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "links")
data class LinkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String = "",
    val sourceApp: String = "",
    val sharedText: String = "",
    val addTime: Long = System.currentTimeMillis(),
    val visitCount: Int = 1,
    val lastVisitTime: Long = System.currentTimeMillis()
)
