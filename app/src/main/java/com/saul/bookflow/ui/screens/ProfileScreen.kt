package com.saul.bookflow.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.saul.bookflow.LoginActivity
import com.saul.bookflow.ui.viewmodel.AuthViewModel
import com.saul.bookflow.ui.viewmodel.BookViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController
) {
    val viewModel: BookViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()

    val readingBooks by viewModel.readingBooks.collectAsState(initial = emptyList())
    val finishedBooks by viewModel.finishedBooks.collectAsState(initial = emptyList())

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            "bookflow_preferences",
            android.content.Context.MODE_PRIVATE
        )
    }

    var yearlyGoalText by remember {
        mutableStateOf(preferences.getInt("yearly_goal", 12).toString())
    }

    val yearlyGoal = yearlyGoalText.toIntOrNull() ?: 12
    val booksFinished = finishedBooks.size

    val goalProgress =
        if (yearlyGoal > 0) {
            booksFinished.toFloat() / yearlyGoal.toFloat()
        } else {
            0f
        }.coerceIn(0f, 1f)

    val pagesRead =
        finishedBooks.sumOf { it.pagesRead } +
                readingBooks.sumOf { it.pagesRead }

    val averageRating =
        finishedBooks
            .mapNotNull { it.rating }
            .takeIf { it.isNotEmpty() }
            ?.average()

    val currentlyReading = readingBooks.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "👤 Perfil lector",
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
                    selected = true,
                    onClick = { },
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
                .verticalScroll(rememberScrollState())
        ) {

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Editar meta anual",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = yearlyGoalText,
                        onValueChange = {
                            yearlyGoalText = it
                        },
                        label = {
                            Text("Meta de libros por año")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val newGoal = yearlyGoalText.toIntOrNull() ?: 12

                            preferences.edit()
                                .putInt("yearly_goal", newGoal)
                                .apply()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar meta")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Reto de lectura anual",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$booksFinished de $yearlyGoal libros leídos"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = goalProgress,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${(goalProgress * 100).toInt()}% completado",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfileStatCard(
                    title = "Leyendo",
                    value = "$currentlyReading",
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                ProfileStatCard(
                    title = "Leídos",
                    value = "$booksFinished",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfileStatCard(
                    title = "Páginas",
                    value = "$pagesRead",
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                ProfileStatCard(
                    title = "Promedio",
                    value = averageRating?.let {
                        String.format(Locale.getDefault(), "%.1f", it)
                    } ?: "-",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Resumen",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Actualmente tienes $currentlyReading libro(s) en lectura."
                    )

                    Text(
                        text = "Has terminado $booksFinished libro(s)."
                    )

                    Text(
                        text = "Has leído $pagesRead páginas en total."
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    authViewModel.logout()

                    val intent = Intent(context, LoginActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Cerrar sesión")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProfileStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}