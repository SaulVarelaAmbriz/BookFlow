package com.saul.bookflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int = -1,

    val title: String,
    val author: String,

    val totalPages: Int,
    val pagesRead: Int = 0,

    val coverUrl: String? = null,
    val description: String? = null,

    val publisher: String? = null,
    val publishedDate: String? = null,
    val categories: String? = null,
    val language: String? = null,
    val previewLink: String? = null,
    val infoLink: String? = null,

    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long? = null,

    val rating: Int? = null,

    val status: String = "reading"
)