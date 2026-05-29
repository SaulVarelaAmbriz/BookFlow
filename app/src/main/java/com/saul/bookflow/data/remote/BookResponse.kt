package com.saul.bookflow.data.remote

data class BookResponse(
    val items: List<BookItem> = emptyList()
)

data class BookItem(
    val id: String = "",
    val volumeInfo: VolumeInfo
)

data class VolumeInfo(
    val title: String? = "",
    val authors: List<String>? = emptyList(),
    val imageLinks: ImageLinks? = null,
    val pageCount: Int? = 0,
    val description: String? = "",
    val publisher: String? = "",
    val publishedDate: String? = "",
    val categories: List<String>? = emptyList(),
    val language: String? = "",
    val previewLink: String? = "",
    val infoLink: String? = ""
)

data class ImageLinks(
    val thumbnail: String? = ""
)