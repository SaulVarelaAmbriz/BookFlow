package com.saul.bookflow.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinishedBooksScreen(
    navController: NavController
) {
    val viewModel: BookViewModel = hiltViewModel()

    val finishedBooks by viewModel
        .finishedBooks
        .collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "✅ Libros terminados",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("home") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("🏠") },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("library") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("📚") },
                    label = { Text("Biblioteca") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("friends") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("🤝") },
                    label = { Text("Amigos") }
                )

                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Text("✅") },
                    label = { Text("Terminados") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate("profile") {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("👤") },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Text(
                text = "Historial de lectura",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (finishedBooks.isEmpty()) {

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = "Todavía no has terminado libros. Cuando finalices uno, aparecerá aquí.",
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

            } else {

                LazyColumn {

                    items(finishedBooks) { book ->

                        var ratingText by remember(book.id) {
                            mutableStateOf(book.rating?.toString() ?: "")
                        }

                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .clickable {
                                    navController.navigate(
                                        "finished_detail/${book.id}"
                                    )
                                },
                            shape = RoundedCornerShape(26.dp)
                        ) {

                            Row(
                                modifier = Modifier.padding(14.dp)
                            ) {

                                AsyncImage(
                                    model = book.coverUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(width = 92.dp, height = 130.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {

                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = book.author,
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Leído: ${formatDate(book.startDate)} - ${
                                            book.endDate?.let { formatDate(it) } ?: "Sin fecha"
                                        }",
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Calificación actual: ${book.rating ?: "Sin calificar"} / 5",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = ratingText,
                                        onValueChange = {
                                            ratingText = it
                                        },
                                        label = {
                                            Text("Rating 1-5")
                                        },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(
                                        onClick = {
                                            val rating = ratingText.toIntOrNull()

                                            if (rating != null && rating in 1..5) {
                                                viewModel.updateRating(book, rating)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("Guardar calificación")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}