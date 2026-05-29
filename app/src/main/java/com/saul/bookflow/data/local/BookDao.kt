package com.saul.bookflow.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Insert
    suspend fun insertBook(book: BookEntity)

    @Update
    suspend fun updateBook(book: BookEntity)

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("""
        SELECT * FROM books 
        WHERE userId = :userId
        ORDER BY startDate DESC
    """)
    fun getAllBooks(userId: Int): Flow<List<BookEntity>>

    @Query("""
        SELECT * FROM books 
        WHERE status = 'reading'
        AND userId = :userId
        ORDER BY startDate DESC
    """)
    fun getReadingBooks(userId: Int): Flow<List<BookEntity>>

    @Query("""
        SELECT * FROM books 
        WHERE status = 'finished'
        AND userId = :userId
        ORDER BY endDate DESC
    """)
    fun getFinishedBooks(userId: Int): Flow<List<BookEntity>>

    @Query("""
        SELECT * FROM books 
        WHERE status = 'pending'
        AND userId = :userId
        ORDER BY startDate DESC
    """)
    fun getPendingBooks(userId: Int): Flow<List<BookEntity>>

    @Query("""
        SELECT * FROM books 
        WHERE id = :bookId 
        LIMIT 1
    """)
    suspend fun getBookById(bookId: Int): BookEntity?

    @Query("""
    SELECT * FROM books 
    WHERE status = 'reading'
    AND userId = :userId
    ORDER BY startDate DESC
""")
    suspend fun getReadingBooksOnce(userId: Int): List<BookEntity>
}