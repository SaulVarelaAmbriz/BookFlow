package com.saul.bookflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.saul.bookflow.ui.viewmodel.BookViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinishedDetailScreen(
    navController: NavController,
    bookId: Int
) {
    val viewModel: BookViewModel = hiltViewModel()

    val books by viewModel.books.collectAsState(initial = emptyList())
    val book = books.firstOrNull { it.id == bookId }

    if (book == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Libro no encontrado")
                    },
                    navigationIcon = {
                        TextButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Text("Atrás")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text("No se encontró el libro seleccionado.")
            }
        }
        return
    }

    var ratingText by remember(book.id, book.rating) {
        mutableStateOf(book.rating?.toString() ?: "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "✅ Libro terminado",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Text("Atrás")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    AsyncImage(
                        model = book.coverUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Autor: ${book.author}",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Periodo: ${formatDate(book.startDate)} - ${
                            book.endDate?.let { formatDate(it) } ?: "Sin fecha"
                        }"
                    )

                    Text(
                        text = "Días de lectura: ${
                            book.endDate?.let {
                                finishedDaysReading(book.startDate, it)
                            } ?: "Sin dato"
                        }"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Calificación actual: ${book.rating ?: "Sin calificar"} / 5",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Editar calificación",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = ratingText,
                        onValueChange = {
                            ratingText = it
                        },
                        label = {
                            Text("Calificación 1-5")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val rating = ratingText.toIntOrNull()

                            if (rating != null && rating in 1..5) {
                                viewModel.updateRating(book, rating)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Guardar calificación")
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Información del libro",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Editorial: ${book.publisher ?: "No disponible"}")
                    Text("Publicado: ${book.publishedDate ?: "No disponible"}")
                    Text("Categorías: ${book.categories ?: "No disponible"}")
                    Text("Idioma: ${book.language ?: "No disponible"}")
                    Text("Páginas: ${book.totalPages}")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = book.description ?: "Sin descripción disponible",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    viewModel.deleteBook(book)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar libro terminado")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

fun finishedDaysReading(
    startDate: Long,
    endDate: Long
): Long {
    return TimeUnit.MILLISECONDS
        .toDays(endDate - startDate) + 1
}