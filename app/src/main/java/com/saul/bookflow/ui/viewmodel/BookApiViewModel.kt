package com.saul.bookflow.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saul.bookflow.data.remote.BookItem
import com.saul.bookflow.data.remote.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookApiViewModel : ViewModel() {

    private val _books =
        MutableStateFlow<List<BookItem>>(emptyList())

    val books: StateFlow<List<BookItem>> =
        _books

    fun searchBooks(query: String) {

        viewModelScope.launch {

            try {

                val cleanQuery = query.trim()

                val possibleIsbn = cleanQuery
                    .replace("-", "")
                    .replace(" ", "")

                val finalQuery =
                    if (
                        possibleIsbn.all { it.isDigit() } &&
                        (possibleIsbn.length == 10 || possibleIsbn.length == 13)
                    ) {
                        "isbn:$possibleIsbn"
                    } else {
                        cleanQuery
                    }

                Log.d("BOOKFLOW", "Buscando: $finalQuery")

                val response =
                    RetrofitInstance.api.searchBooks(finalQuery)

                Log.d(
                    "BOOKFLOW",
                    "Resultados encontrados: ${response.items.size}"
                )

                _books.value = response.items

            } catch (e: Exception) {

                Log.e(
                    "BOOKFLOW",
                    "ERROR API: ${e.message}"
                )

                _books.value = emptyList()

                e.printStackTrace()
            }
        }
    }
}