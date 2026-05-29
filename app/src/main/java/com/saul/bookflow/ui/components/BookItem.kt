package com.saul.bookflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.ui.viewmodel.BookViewModel


@Composable
fun BookItem(book: BookEntity, viewModel: BookViewModel) {

    var pagesRead by remember(book.id) {
        mutableStateOf(book.pagesRead.toString())
    }

    val progress = if (book.totalPages > 0)
        book.pagesRead.toFloat() / book.totalPages
    else 0f

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(book.title, style = MaterialTheme.typography.titleMedium)
            Text("Autor: ${book.author}")

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(progress = progress)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = pagesRead,
                onValueChange = { pagesRead = it },
                label = { Text("Páginas leídas") }
            )

            Button(onClick = {
                val newValue = pagesRead.toIntOrNull() ?: book.pagesRead
                viewModel.updateProgress(book, newValue)
            }) {
                Text("Actualizar")
            }
        }
    }
}