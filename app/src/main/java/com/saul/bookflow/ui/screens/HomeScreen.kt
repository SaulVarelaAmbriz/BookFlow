package com.saul.bookflow.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.saul.bookflow.data.local.BookEntity
import com.saul.bookflow.ui.viewmodel.BookApiViewModel
import com.saul.bookflow.ui.viewmodel.BookViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController
) {
    val apiViewModel: BookApiViewModel = viewModel()
    val bookViewModel: BookViewModel = hiltViewModel()

    var searchText by remember { mutableStateOf("") }

    val searchResults by apiViewModel.books.collectAsState()
    val readingBooks by bookViewModel.readingBooks.collectAsState(initial = emptyList())
    val finishedBooks by bookViewModel.finishedBooks.collectAsState(initial = emptyList())

    val focusManager = LocalFocusManager.current

    val totalFinished = finishedBooks.size
    val totalPagesRead =
        finishedBooks.sumOf { it.pagesRead } +
                readingBooks.sumOf { it.pagesRead }

    val activeReadingDays =
        if (readingBooks.isNotEmpty()) {
            readingBooks.maxOf { daysReading(it.startDate) }
        } else {
            0
        }

    val averageRating =
        finishedBooks
            .mapNotNull { it.rating }
            .takeIf { it.isNotEmpty() }
            ?.average()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "📚 BookFlow",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "Resumen lector",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    )
                ) {
                    StatCard("Leídos", "$totalFinished", "libros")
                    Spacer(modifier = Modifier.width(12.dp))

                    StatCard("Páginas", "$totalPagesRead", "leídas")
                    Spacer(modifier = Modifier.width(12.dp))

                    StatCard("Días", "$activeReadingDays", "leyendo")
                    Spacer(modifier = Modifier.width(12.dp))

                    StatCard(
                        title = "Promedio",
                        value = averageRating?.let {
                            String.format(Locale.getDefault(), "%.1f", it)
                        } ?: "-",
                        subtitle = "rating"
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Leyendo ahora",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (readingBooks.isEmpty()) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text(
                            text = "Todavía no tienes libros en lectura. Busca uno y agrégalo para comenzar.",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        )
                    ) {
                        readingBooks.forEach { book ->
                            ReadingBookCard(
                                book = book,
                                onClick = {
                                    navController.navigate(
                                        "reading_detail/${book.id}"
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.width(14.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Buscar nuevo libro",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                    },
                    label = {
                        Text("Título, autor o ISBN")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchText.isNotBlank()) {
                                apiViewModel.searchBooks(searchText)
                            }

                            focusManager.clearFocus()
                        }
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (searchResults.isEmpty()) {
                item {
                    Text(
                        text = "Busca un libro para mostrar resultados.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            items(searchResults) { book ->

                val title = book.volumeInfo.title ?: "Sin título"

                val author = book.volumeInfo.authors
                    ?.joinToString(", ")
                    ?: "Autor desconocido"

                val totalPages = book.volumeInfo.pageCount ?: 0

                val coverUrl = book.volumeInfo.imageLinks
                    ?.thumbnail
                    ?.replace("http://", "https://")

                SearchResultCard(
                    title = title,
                    author = author,
                    totalPages = totalPages,
                    coverUrl = coverUrl,
                    onAddReading = {
                        bookViewModel.addBook(
                            title = title,
                            author = author,
                            totalPages = totalPages,
                            coverUrl = coverUrl,
                            description = book.volumeInfo.description,
                            publisher = book.volumeInfo.publisher,
                            publishedDate = book.volumeInfo.publishedDate,
                            categories = book.volumeInfo.categories?.joinToString(", "),
                            language = book.volumeInfo.language,
                            previewLink = book.volumeInfo.previewLink,
                            infoLink = book.volumeInfo.infoLink
                        )
                    },
                    onAddPending = {
                        bookViewModel.addPendingBook(
                            title = title,
                            author = author,
                            totalPages = totalPages,
                            coverUrl = coverUrl,
                            description = book.volumeInfo.description,
                            publisher = book.volumeInfo.publisher,
                            publishedDate = book.volumeInfo.publishedDate,
                            categories = book.volumeInfo.categories?.joinToString(", "),
                            language = book.volumeInfo.language,
                            previewLink = book.volumeInfo.previewLink,
                            infoLink = book.volumeInfo.infoLink
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String
) {
    ElevatedCard(
        modifier = Modifier
            .width(135.dp)
            .height(105.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(title)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun ReadingBookCard(
    book: BookEntity,
    onClick: () -> Unit
) {
    val progress = if (book.totalPages > 0) {
        book.pagesRead.toFloat() / book.totalPages.toFloat()
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900),
        label = "progressAnimation"
    )

    ElevatedCard(
        modifier = Modifier
            .width(330.dp)
            .height(215.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp)
        ) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 105.dp, height = 150.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.fillMaxHeight()
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Desde ${formatDate(book.startDate)}")
                Text("Día ${daysReading(book.startDate)}")
                Text("Pág. ${book.pagesRead}/${book.totalPages}")

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${(animatedProgress * 100).toInt()}% leído",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun SearchResultCard(
    title: String,
    author: String,
    totalPages: Int,
    coverUrl: String?,
    onAddReading: () -> Unit,
    onAddPending: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp)
        ) {
            AsyncImage(
                model = coverUrl,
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = author,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Páginas: $totalPages",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onAddReading,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Leer ahora")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onAddPending,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar a pendientes")
                }
            }
        }
    }
}

fun formatDate(time: Long): String {
    return SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date(time))
}

fun daysReading(startDate: Long): Long {
    return TimeUnit.MILLISECONDS
        .toDays(System.currentTimeMillis() - startDate) + 1
}