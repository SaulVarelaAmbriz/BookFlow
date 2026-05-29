package com.saul.bookflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository
) : ViewModel() {

    val books = repository.books

    val readingBooks = repository.readingBooks

    val pendingBooks = repository.pendingBooks

    val finishedBooks = repository.finishedBooks

    fun addBook(
        title: String,
        author: String,
        totalPages: Int,
        coverUrl: String? = null,
        description: String? = null,
        publisher: String? = null,
        publishedDate: String? = null,
        categories: String? = null,
        language: String? = null,
        previewLink: String? = null,
        infoLink: String? = null
    ) {
        val book = BookEntity(
            title = title,
            author = author,
            totalPages = totalPages,
            pagesRead = 0,
            coverUrl = coverUrl,
            description = description,
            publisher = publisher,
            publishedDate = publishedDate,
            categories = categories,
            language = language,
            previewLink = previewLink,
            infoLink = infoLink,
            startDate = System.currentTimeMillis(),
            status = "reading"
        )

        viewModelScope.launch {
            repository.insert(book)
        }
    }

    fun addPendingBook(
        title: String,
        author: String,
        totalPages: Int,
        coverUrl: String? = null,
        description: String? = null,
        publisher: String? = null,
        publishedDate: String? = null,
        categories: String? = null,
        language: String? = null,
        previewLink: String? = null,
        infoLink: String? = null
    ) {
        val book = BookEntity(
            title = title,
            author = author,
            totalPages = totalPages,
            pagesRead = 0,
            coverUrl = coverUrl,
            description = description,
            publisher = publisher,
            publishedDate = publishedDate,
            categories = categories,
            language = language,
            previewLink = previewLink,
            infoLink = infoLink,
            startDate = System.currentTimeMillis(),
            endDate = null,
            rating = null,
            status = "pending"
        )

        viewModelScope.launch {
            repository.insert(book)
        }
    }

    fun moveToReading(book: BookEntity) {
        val updatedBook = book.copy(
            status = "reading",
            startDate = System.currentTimeMillis(),
            pagesRead = 0,
            endDate = null,
            rating = null
        )

        viewModelScope.launch {
            repository.update(updatedBook)
        }
    }

    fun updateProgress(
        book: BookEntity,
        newPages: Int
    ) {
        val safePages = newPages.coerceIn(
            0,
            book.totalPages
        )

        val finished =
            safePages >= book.totalPages &&
                    book.totalPages > 0

        val updatedBook = book.copy(
            pagesRead = safePages,
            status = if (finished) "finished" else "reading",
            endDate = if (finished)
                System.currentTimeMillis()
            else
                null
        )

        viewModelScope.launch {
            repository.update(updatedBook)
        }
    }

    fun finishBook(
        book: BookEntity,
        rating: Int
    ) {
        val updatedBook = book.copy(
            pagesRead = book.totalPages,
            status = "finished",
            endDate = System.currentTimeMillis(),
            rating = rating.coerceIn(1, 5)
        )

        viewModelScope.launch {
            repository.update(updatedBook)
        }
    }

    fun updateRating(
        book: BookEntity,
        rating: Int
    ) {
        val updatedBook = book.copy(
            rating = rating.coerceIn(1, 5)
        )

        viewModelScope.launch {
            repository.update(updatedBook)
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch {
            repository.delete(book)
        }
    }
}