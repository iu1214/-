package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crawl_sources")
data class CrawlSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // TELEGRAM, GITHUB, WEB
    val url: String,
    val enabled: Boolean = true,
    val lastCrawlTime: Long = 0L,
    val nodesFound: Int = 0,
    val intervalMinutes: Int = 30
)
