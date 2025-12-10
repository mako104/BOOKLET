package com.example.compot.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.compot.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    val state by authViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Диалог восстановления пароля
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetError by remember { mutableStateOf<String?>(null) }
    var isResetting by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
                resetEmail = ""
                resetError = null
            },
            title = { Text("Восстановление пароля") },
            text = {
                Column {
                    Text("Введите email, на который зарегистрирован аккаунт. Мы отправим письмо со ссылкой для сброса пароля.")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = {
                            resetEmail = it
                            resetError = null
                        },
                        label = { Text("Email") },
                        placeholder = { Text("example@mail.com") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isResetting
                    )
                    if (resetError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = resetError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (isResetting) {
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Валидация email
                        when {
                            resetEmail.isBlank() -> {
                                resetError = "Введите email"
                            }
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(resetEmail).matches() -> {
                                resetError = "Введите корректный email"
                            }
                            else -> {
                                scope.launch {
                                    isResetting = true
                                    try {
                                        FirebaseAuth.getInstance()
                                            .sendPasswordResetEmail(resetEmail.trim())
                                            .await()

                                        showResetDialog = false
                                        Toast.makeText(
                                            context,
                                            "Письмо отправлено на $resetEmail. Проверьте почту!",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        // Очистка полей
                                        resetEmail = ""
                                        resetError = null

                                    } catch (e: Exception) {
                                        resetError = when {
                                            e.message?.contains("no user record") == true ->
                                                "Пользователь с таким email не найден"
                                            e.message?.contains("network") == true ->
                                                "Ошибка сети. Проверьте подключение"
                                            else ->
                                                "Ошибка: ${e.message}"
                                        }
                                    } finally {
                                        isResetting = false
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isResetting
                ) {
                    Text("Отправить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        resetEmail = ""
                        resetError = null
                    },
                    enabled = !isResetting
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Вход", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = authViewModel::onEmailChange,
            label = { Text("Email") },
            placeholder = { Text("example@mail.com") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = authViewModel::onPasswordChange,
            label = { Text("Пароль") },
            placeholder = { Text("Минимум 6 символов") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )

        if (state.error != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = state.error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                authViewModel.login {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Войти")
            }
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = { navController.navigate("register") }) {
            Text("Создать аккаунт")
        }

        Spacer(Modifier.height(12.dp))

        TextButton(
            onClick = {
                // Предзаполняем email из поля входа, если есть
                resetEmail = state.email
                resetError = null
                showResetDialog = true
            }
        ) {
            Text("Забыли пароль?")
        }
    }
}