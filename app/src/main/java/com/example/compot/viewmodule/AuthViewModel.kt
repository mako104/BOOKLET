package com.example.compot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// Импорты Firebase и Coroutines
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
// Импорты репозиториев
import com.example.compot.data.UserEntity
import com.example.compot.data.UserRepositoryFirebase
import com.example.compot.data.UserRepository // Локальный репозиторий
// ... (остальные импорты)
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nickname: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(
    // 1. Убираем AuthRepository, добавляем явные зависимости
    private val auth: FirebaseAuth,
    private val firestoreRepository: UserRepositoryFirebase,
    private val localRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) { _uiState.value = _uiState.value.copy(email = email) }
    fun onPasswordChange(password: String) { _uiState.value = _uiState.value.copy(password = password) }
    fun onConfirmPasswordChange(password: String) { _uiState.value = _uiState.value.copy(confirmPassword = password) }
    fun onNicknameChange(nickname: String) { _uiState.value = _uiState.value.copy(nickname = nickname) }

    // ВНИМАНИЕ: Для login и sendPasswordReset теперь нужно использовать Auth
    // Предполагаем, что вам нужно будет перенести логику signIn и sendPasswordReset
    // из AuthRepository в AuthViewModel, используя FirebaseAuth (auth).

    // ПЕРЕПИСАННАЯ ФУНКЦИЯ LOGIN
    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Введите email и пароль")
            return
        }
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            try {
                auth.signInWithEmailAndPassword(state.email.trim(), state.password).await()
                _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    // НОВАЯ/ОБНОВЛЕННАЯ ФУНКЦИЯ REGISTER
    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank() || state.confirmPassword.isBlank() || state.nickname.isBlank()) {
            _uiState.value = state.copy(error = "Заполните все поля")
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.value = state.copy(error = "Пароли не совпадают")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)

            try {
                // 1. Создаём аккаунт в Firebase Auth
                val result = auth.createUserWithEmailAndPassword(
                    _uiState.value.email,
                    _uiState.value.password
                ).await()

                val uid = result.user?.uid ?: throw Exception("UID не получен")

                // 2. Создаём запись в Firestore
                val userEntity = UserEntity(
                    uid = uid,
                    email = _uiState.value.email,
                    nickname = _uiState.value.nickname,
                    description = "",
                    favoriteGenre = "",
                    photoUri = null
                )

                firestoreRepository.createUser(userEntity) // Метод должен быть в UserRepositoryFirebase

                // 3. Создаём пустую локальную запись в Room
                localRepository.insertUser(userEntity)

                _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                onSuccess()

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Ошибка регистрации"
                )
            }
        }
    }

    // ПЕРЕПИСАННАЯ ФУНКЦИЯ SEND PASSWORD RESET
    fun sendPasswordReset(onComplete: (success: Boolean, message: String) -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank()) {
            onComplete(false, "Введите email")
            return
        }
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(state.email.trim()).await()
                onComplete(true, "Письмо отправлено")
            } catch (e: Exception) {
                onComplete(false, e.message ?: "Ошибка")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}