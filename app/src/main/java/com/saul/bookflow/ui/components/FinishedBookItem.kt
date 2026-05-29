package com.saul.bookflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.ui.viewmodel.BookViewModel

@Composable
fun FinishedBookItem(
    book: BookEntity,
    viewModel: BookViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Libro terminado")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Calificación: ${book.rating ?: "Sin calificar"}"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    viewModel.deleteBook(book)
                }
            ) {
                Text("Eliminar")
            }
        }
    }
}