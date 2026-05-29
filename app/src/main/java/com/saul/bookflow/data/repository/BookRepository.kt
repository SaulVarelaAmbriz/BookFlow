package com.saul.bookflow.data.repository

import com.saul.bookflow.data.local.BookDao
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.data.local.session.SessionManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val dao: BookDao,
    private val sessionManager: SessionManager
) {

    private fun currentUserId(): Int {
        return sessionManager.getUserId()
    }

    val books: Flow<List<BookEntity>>
        get() = dao.getAllBooks(currentUserId())

    val readingBooks: Flow<List<BookEntity>>
        get() = dao.getReadingBooks(currentUserId())

    val finishedBooks: Flow<List<BookEntity>>
        get() = dao.getFinishedBooks(currentUserId())

    val pendingBooks: Flow<List<BookEntity>>
        get() = dao.getPendingBooks(currentUserId())

    suspend fun insert(book: BookEntity) {

        val userBook = book.copy(
            userId = currentUserId()
        )

        dao.insertBook(userBook)
    }

    suspend fun update(book: BookEntity) {
        dao.updateBook(book)
    }

    suspend fun delete(book: BookEntity) {
        dao.deleteBook(book)
    }

    suspend fun getBookById(bookId: Int): BookEntity? {
        return dao.getBookById(bookId)
    }
}