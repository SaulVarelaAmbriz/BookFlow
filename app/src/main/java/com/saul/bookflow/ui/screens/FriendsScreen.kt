package com.saul.bookflow.ui.screens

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
import com.saul.bookflow.data.local.entity.UserEntity
import com.saul.bookflow.ui.viewmodel.FriendsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    navController: NavController
) {
    val viewModel: FriendsViewModel = hiltViewModel()

    val searchResults by viewModel.searchResults.collectAsState()
    val friends by viewModel.friends.collectAsState()
    val friendBooks by viewModel.friendBooks.collectAsState()
    val message by viewModel.message.collectAsState()

    var searchText by remember {
        mutableStateOf("")
    }

    var selectedFriend by remember {
        mutableStateOf<UserEntity?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🤝 Amigos",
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
                    selected = true,
                    onClick = { },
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
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Buscar usuarios",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = searchText,
                            onValueChange = {
                                searchText = it
                                viewModel.searchUsers(it)
                            },
                            label = {
                                Text("Buscar por usuario o correo")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (message.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (searchResults.isNotEmpty()) {
                item {
                    Text(
                        text = "Resultados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(searchResults) { user ->
                    UserSearchCard(
                        user = user,
                        onAddClick = {
                            viewModel.addFriend(user.userId)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            item {
                Text(
                    text = "Mis amigos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (friends.isEmpty()) {
                item {
                    EmptyLibraryMessage(
                        message = "Todavía no tienes amigos agregados."
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                items(friends) { friend ->
                    FriendCard(
                        friend = friend,
                        onViewBooks = {
                            selectedFriend = friend
                            viewModel.loadFriendBooks(friend.userId)
                        },
                        onRemove = {
                            if (selectedFriend?.userId == friend.userId) {
                                selectedFriend = null
                            }
                            viewModel.removeFriend(friend.userId)
                        }
                    )
                }
            }

            if (selectedFriend != null) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "${selectedFriend?.username} está leyendo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (friendBooks.isEmpty()) {
                    item {
                        EmptyLibraryMessage(
                            message = "${selectedFriend?.username} no tiene libros en lectura actualmente."
                        )
                    }
                } else {
                    items(friendBooks) { book ->
                        FriendReadingBookCard(
                            friend = selectedFriend!!,
                            book = book
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun UserSearchCard(
    user: UserEntity,
    onAddClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = user.username,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onAddClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Agregar amigo")
            }
        }
    }
}

@Composable
fun FriendCard(
    friend: UserEntity,
    onViewBooks: () -> Unit,
    onRemove: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = friend.username,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = friend.email,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onViewBooks,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Ver qué está leyendo")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onRemove,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Eliminar amigo")
            }
        }
    }
}

@Composable
fun FriendReadingBookCard(
    friend: UserEntity,
    book: BookEntity
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp)
        ) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 86.dp, height = 124.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${friend.username} está leyendo",
                    style = MaterialTheme.typography.bodyMedium
                )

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
                    text = "Lleva ${book.pagesRead} de ${book.totalPages} páginas"
                )

                if (book.totalPages > 0) {
                    LinearProgressIndicator(
                        progress = (book.pagesRead.toFloat() / book.totalPages.toFloat())
                            .coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        }
    }
}