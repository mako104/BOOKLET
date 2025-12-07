package com.example.compot.viewmodule

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compot.data.UserRepository
import com.example.compot.data.BookDao
import com.example.compot.data.UserEntity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class ProfileViewModel(
    private val repository: UserRepository,
    private val bookDao: BookDao,
    private val context: Context,
    private val uid: String
) : ViewModel() {

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user

    private val _favoriteCount = MutableStateFlow(0)
    val favoriteCount: StateFlow<Int> = _favoriteCount

    private val _profileImage = MutableStateFlow<Uri?>(null)
    val profileImage: StateFlow<Uri?> = _profileImage

    private val auth = FirebaseAuth.getInstance()

    init {
        loadProfile()
    }

    // -----------------------------
    // ЗАГРУЗКА ПРОФИЛЯ
    // -----------------------------
    fun loadProfile() {
        viewModelScope.launch {
            val userData = repository.getUser(uid)
            _user.value = userData

            // Загружаем изображение из photoUri, если оно есть
            userData?.photoUri?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    _profileImage.value = Uri.fromFile(file)
                }
            }

            loadFavorites()
        }
    }

    // -----------------------------
    // ЗАГРУЗКА КОЛ-ВА ИЗБРАННОГО
    // -----------------------------
    private suspend fun loadFavorites() {
        _favoriteCount.value = bookDao.getFavoritesCount()
    }

    // -----------------------------
    // ОБНОВЛЕНИЕ ПРОФИЛЯ
    // -----------------------------
    fun updateProfile(nickname: String, description: String, favoriteGenre: String) {
        viewModelScope.launch {
            _user.value?.let { currentUser ->
                val updatedUser = currentUser.copy(
                    nickname = nickname,
                    description = description,
                    favoriteGenre = favoriteGenre
                )
                repository.updateUser(updatedUser)
                _user.value = updatedUser
            }
        }
    }

    // -----------------------------
    // ОБНОВЛЕНИЕ ПОЛЬЗОВАТЕЛЯ (полное)
    // -----------------------------
    fun updateUser(user: UserEntity) {
        viewModelScope.launch {
            repository.updateUser(user)
            _user.value = user
        }
    }

    // -----------------------------
    // СОХРАНЕНИЕ ВЫБРАННОГО ФОТО
    // -----------------------------
    fun updateProfilePicture(imageUri: Uri) {
        viewModelScope.launch {
            try {
                // Сохраняем изображение через репозиторий
                val savedPath = repository.saveProfileImage(imageUri)

                // Обновляем пользователя с новым путём к фото
                _user.value?.let { currentUser ->
                    val updatedUser = currentUser.copy(photoUri = savedPath)
                    repository.updateUser(updatedUser)
                    _user.value = updatedUser
                    _profileImage.value = Uri.fromFile(File(savedPath))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // -----------------------------
    // ОБНОВЛЕНИЕ ФОТО (альтернативный метод)
    // -----------------------------
    fun updateUserPhoto(imageUri: Uri) {
        updateProfilePicture(imageUri)
    }

    // -----------------------------
    // СОЗДАНИЕ НОВОГО ПОЛЬЗОВАТЕЛЯ
    // -----------------------------
    fun createUser(email: String, nickname: String) {
        viewModelScope.launch {
            val newUser = UserEntity(
                uid = uid,
                email = email,
                nickname = nickname,
                description = "",
                favoriteGenre = "",
                photoUri = null
            )
            repository.insertUser(newUser)
            _user.value = newUser
        }
    }

    // -----------------------------
    // ВЫХОД ИЗ СИСТЕМЫ
    // -----------------------------
    fun logout() {
        auth.signOut()
    }
}