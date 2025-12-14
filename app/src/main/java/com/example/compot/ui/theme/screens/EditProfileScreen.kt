package com.example.compot.ui.theme.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBackIosNew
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
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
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

    // Синхронизация с данными пользователя
    LaunchedEffect(user) {
        user?.let {
            nickname = it.nickname
            description = it.description
            genre = it.favoriteGenre
        }
    }

    // Выбор фото из галереи
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            profileViewModel.updateProfilePicture(uri)
        }
    }

    // CHANGE PASSWORD DIALOG
    var showPasswordDialog by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
                currentPassword = ""
                newPassword = ""
                confirmNewPassword = ""
                passwordError = null
            },
            title = { Text("Изменить пароль") },
            text = {
                Column {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Текущий пароль") },
                        placeholder = { Text("Введите текущий пароль") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Новый пароль") },
                        placeholder = { Text("Минимум 6 символов") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirmNewPassword,
                        onValueChange = { confirmNewPassword = it },
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Повторите новый пароль") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (passwordError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = passwordError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Валидация
                        when {
                            currentPassword.isBlank() -> {
                                passwordError = "Введите текущий пароль"
                            }
                            newPassword.length < 6 -> {
                                passwordError = "Новый пароль должен содержать минимум 6 символов"
                            }
                            newPassword != confirmNewPassword -> {
                                passwordError = "Пароли не совпадают"
                            }
                            else -> {
                                scope.launch {
                                    try {
                                        val firebaseUser = FirebaseAuth.getInstance().currentUser
                                        val email = firebaseUser?.email

                                        if (firebaseUser == null || email == null) {
                                            passwordError = "Пользователь не авторизован"
                                            return@launch
                                        }

                                        // 1. Реаутентификация
                                        val credential = EmailAuthProvider.getCredential(email, currentPassword)
                                        firebaseUser.reauthenticate(credential).await()

                                        // 2. Обновление пароля
                                        firebaseUser.updatePassword(newPassword).await()

                                        showPasswordDialog = false
                                        Toast.makeText(context, "Пароль успешно изменён", Toast.LENGTH_SHORT).show()

                                        // Очистка полей
                                        currentPassword = ""
                                        newPassword = ""
                                        confirmNewPassword = ""
                                        passwordError = null

                                    } catch (e: Exception) {
                                        passwordError = when {
                                            e.message?.contains("password is invalid") == true ->
                                                "Неверный текущий пароль"
                                            e.message?.contains("network") == true ->
                                                "Ошибка сети. Проверьте подключение"
                                            else ->
                                                "Ошибка: ${e.message}"
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text("Изменить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasswordDialog = false
                        currentPassword = ""
                        newPassword = ""
                        confirmNewPassword = ""
                        passwordError = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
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
                        Icon(Icons.Default.ArrowBackIosNew , contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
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
            }

            Spacer(Modifier.height(12.dp))

            // Кнопка удаления фото
            if (profileImage != null) {
                TextButton(
                    onClick = {
                        profileViewModel.removeUserPhoto()
                        Toast.makeText(context, "Фото удалено", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Удалить фото", color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---------- EMAIL (ТОЛЬКО ЧТЕНИЕ) ----------
            OutlinedTextField(
                value = user?.email ?: "",
                onValueChange = { },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(Modifier.height(12.dp))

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
                    scope.launch {
                        profileViewModel.updateProfile(
                            nickname = nickname.trim(),
                            description = description.trim(),
                            favoriteGenre = genre.trim()
                        )
                        Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                }
            ) {
                Text("Сохранить")
            }

            Spacer(Modifier.height(24.dp))

            // ---------- ИЗМЕНИТЬ ПАРОЛЬ ----------
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(0.7f),
                onClick = {
                    showPasswordDialog = true
                    currentPassword = ""
                    newPassword = ""
                    confirmNewPassword = ""
                    passwordError = null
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