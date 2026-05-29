package com.saul.bookflow.data.repository

import com.saul.bookflow.data.remote.BookResponse
import com.saul.bookflow.data.remote.RetrofitInstance

class GoogleBooksRepository {

    suspend fun searchBooks(
        query: String
    ): BookResponse {

        return RetrofitInstance.api.searchBooks(query)
    }
}