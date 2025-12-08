package com.example.compot.ui.theme.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.compot.R
import com.example.compot.viewmodule.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel
) {
    val user by profileViewModel.user.collectAsState()
    val profileImage by profileViewModel.profileImageUri.collectAsState()

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Локальные editable поля
    var nickname by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var localPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // Синхронизация с данными пользователя
    LaunchedEffect(user) {
        user?.let {
            nickname = it.nickname
            description = it.description
            genre = it.favoriteGenre
            localPhotoUri = it.photoUri?.let { path -> Uri.fromFile(File(path)) }
        }
    }

    // Выбор фото из галереи
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            // Сохраняем в internal storage и обновляем сущность
            profileViewModel.updateProfilePicture(uri)
            // Локально показываем выбранную картинку
            localPhotoUri = uri
        }
    }

    // DELETE ACCOUNT DIALOG
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deletePassword by remember { mutableStateOf("") }
    var deleteError by remember { mutableStateOf<String?>(null) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                deletePassword = ""
                deleteError = null
            },
            title = { Text("Удалить аккаунт") },
            text = {
                Column {
                    Text("Это действие нельзя отменить. Введите пароль для подтверждения:")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = deletePassword,
                        onValueChange = { deletePassword = it },
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Пароль") },
                        placeholder = { Text("Введите пароль") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (deleteError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = deleteError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (deletePassword.isBlank()) {
                            deleteError = "Введите пароль"
                            return@TextButton
                        }
                        scope.launch {
                            val result = profileViewModel.deleteAccount(deletePassword)
                            if (result.isSuccess) {
                                showDeleteDialog = false
                                Toast.makeText(context, "Аккаунт удалён", Toast.LENGTH_SHORT).show()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            } else {
                                deleteError = result.exceptionOrNull()?.message
                                    ?: "Ошибка удаления. Проверьте пароль"
                            }
                        }
                    }
                ) {
                    Text("Удалить", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        deletePassword = ""
                        deleteError = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Редактировать профиль") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ---------- ФОТО ПРОФИЛЯ ----------
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { imagePicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                when {
                    // Приоритет: актуальное фото из ViewModel
                    profileImage != null -> {
                        AsyncImage(
                            model = profileImage,
                            contentDescription = "Фото профиля",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    // Локальное фото (временное)
                    localPhotoUri != null -> {
                        AsyncImage(
                            model = localPhotoUri,
                            contentDescription = "Фото профиля",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    // Заглушка
                    else -> {
                        Image(
                            painter = painterResource(id = R.drawable.reader),
                            contentDescription = "Фото профиля",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Кнопка удаления фото
            if (profileImage != null || localPhotoUri != null) {
                TextButton(
                    onClick = {
                        profileViewModel.removeUserPhoto()
                        localPhotoUri = null
                        Toast.makeText(context, "Фото удалено", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Удалить фото", color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---------- ПОЛЯ ВВОДА ----------
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Никнейм") },
                placeholder = { Text("Введите никнейм") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                placeholder = { Text("Расскажите о себе") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text("Любимый жанр") },
                placeholder = { Text("Например: Фантастика") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(24.dp))

            // ---------- КНОПКА СОХРАНИТЬ ----------
            Button(
                modifier = Modifier.fillMaxWidth(0.7f),
                onClick = {
                    // ИСПРАВЛЕНИЕ 2: Используем updateProfile вместо updateUser
                    // и передаем только необходимые поля.
                    profileViewModel.updateProfile(
                        nickname = nickname.trim(),
                        description = description.trim(),
                        favoriteGenre = genre.trim()
                    )
                    Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            ) {
                Text("Сохранить")
            }

            Spacer(Modifier.height(24.dp))

            // ---------- ИЗМЕНИТЬ ПАРОЛЬ ----------
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(0.7f),
                onClick = {
                    val email = user?.email
                    if (!email.isNullOrBlank()) {
                        FirebaseAuth.getInstance()
                            .sendPasswordResetEmail(email)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    context,
                                    "Письмо для смены пароля отправлено на $email",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    context,
                                    "Ошибка: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        Toast.makeText(context, "Email не найден", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Изменить пароль")
            }

            Spacer(Modifier.height(12.dp))

            // ---------- УДАЛИТЬ АККАУНТ ----------
            TextButton(
                onClick = {
                    showDeleteDialog = true
                    deletePassword = ""
                    deleteError = null
                }
            ) {
                Text("Удалить аккаунт", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}