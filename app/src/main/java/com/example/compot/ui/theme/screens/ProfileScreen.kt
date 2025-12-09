package com.example.compot.ui.theme.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import coil.compose.AsyncImage
import com.example.compot.R
import com.example.compot.viewmodule.ProfileViewModel
import com.example.compot.viewmodule.ThemeViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    themeViewModel: ThemeViewModel,
    profileViewModel: ProfileViewModel,
    navController: NavController
) {
    val isDark = themeViewModel.isDarkTheme.collectAsState()
    val user by profileViewModel.user.collectAsState()
    val favoriteCount by profileViewModel.favoriteCount.collectAsState()
    val profileImage by profileViewModel.profileImageUri.collectAsState()

    // Загружаем локальные данные (фото и избранное) при открытии экрана
    LaunchedEffect(Unit) {
        profileViewModel.loadLocalData()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Профиль") },
                actions = {
                    IconButton(onClick = {
                        themeViewModel.toggleTheme(!isDark.value)
                    }) {
                        Icon(
                            imageVector = if (isDark.value) Icons.Default.WbSunny else Icons.Default.DarkMode,
                            contentDescription = "Сменить тему"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --------- ФОТО ПРОФИЛЯ ---------
            if (profileImage != null) {
                AsyncImage(
                    model = profileImage,
                    contentDescription = "Фото профиля",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.reader),
                    contentDescription = "Фото профиля",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(12.dp))

            // --------- ТЕКСТОВЫЕ ДАННЫЕ ---------
            Text(
                text = user?.nickname ?: "Гость",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = user?.description ?: "Описание отсутствует",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Email: ${user?.email ?: "Не указан"}")
                    Spacer(Modifier.height(8.dp))
                    Text("Любимый жанр: ${user?.favoriteGenre?.takeIf { it.isNotBlank() } ?: "Не указан"}")
                    Spacer(Modifier.height(8.dp))
                    Text("Избранные книги: $favoriteCount")
                }
            }

            Spacer(Modifier.height(24.dp))

            // --------- РЕДАКТИРОВАТЬ ---------
            Button(
                modifier = Modifier.fillMaxWidth(0.7f),
                onClick = { navController.navigate("app/edit_profile") } // Используйте полный маршрут
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Редактировать профиль")
            }

            Spacer(Modifier.height(12.dp))

            // --------- ВЫЙТИ (LOGOUT) ---------
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(0.7f),
                onClick = {
                    profileViewModel.logout() // Разлогиниваемся

                    // Навигация на экран логина
                    navController.navigate("auth/login") {
                        popUpTo(0) { inclusive = true } // очистка стека
                    }
                }
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Выйти из аккаунта")
            }
        }
    }
}