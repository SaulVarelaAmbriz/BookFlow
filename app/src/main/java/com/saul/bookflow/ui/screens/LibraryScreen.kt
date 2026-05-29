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
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.ui.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    navController: NavController
) {
    val viewModel: BookViewModel = hiltViewModel()

    val readingBooks by viewModel.readingBooks.collectAsState(initial = emptyList())
    val finishedBooks by viewModel.finishedBooks.collectAsState(initial = emptyList())
    val pendingBooks by viewModel.pendingBooks.collectAsState(initial = emptyList())

    var selectedTab by remember {
        mutableStateOf(0)
    }

    val tabs = listOf(
        "Leyendo",
        "Pendientes",
        "Terminados"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "📚 Biblioteca",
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
                    selected = true,
                    onClick = { },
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
                    selected = false,
                    onClick = {
                        navController.navigate("finished") {
                            launchSingleTop = true
                        }
                    },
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

            TabRow(
                selectedTabIndex = selectedTab
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        text = {
                            Text(title)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> {
                    if (readingBooks.isEmpty()) {
                        EmptyLibraryMessage(
                            message = "No tienes libros en lectura."
                        )
                    } else {
                        LazyColumn {
                            items(readingBooks) { book ->
                                LibraryBookCard(
                                    book = book,
                                    statusText = "Leyendo",
                                    onClick = {
                                        navController.navigate("reading_detail/${book.id}") {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (pendingBooks.isEmpty()) {
                        EmptyLibraryMessage(
                            message = "No tienes libros pendientes."
                        )
                    } else {
                        LazyColumn {
                            items(pendingBooks) { book ->
                                LibraryBookCard(
                                    book = book,
                                    statusText = "Pendiente",
                                    onClick = { }
                                )

                                Button(
                                    onClick = {
                                        viewModel.moveToReading(book)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Text("Mover a lectura actual")
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        viewModel.deleteBook(book)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Text("Eliminar pendiente")
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }

                2 -> {
                    if (finishedBooks.isEmpty()) {
                        EmptyLibraryMessage(
                            message = "No tienes libros terminados."
                        )
                    } else {
                        LazyColumn {
                            items(finishedBooks) { book ->
                                LibraryBookCard(
                                    book = book,
                                    statusText = "Terminado",
                                    onClick = {
                                        navController.navigate("finished_detail/${book.id}") {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryBookCard(
    book: BookEntity,
    statusText: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp)
        ) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 92.dp, height = 130.dp)
                    .clip(RoundedCornerShape(14.dp))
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

                Text(book.author)

                Spacer(modifier = Modifier.height(6.dp))

                Text("Estado: $statusText")

                if (book.status == "reading") {
                    Text("Progreso: ${book.pagesRead}/${book.totalPages}")
                }

                if (book.status == "finished") {
                    Text("Calificación: ${book.rating ?: "Sin calificar"} / 5")
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryMessage(
    message: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(20.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}