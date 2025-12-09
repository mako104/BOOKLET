package com.example.compot.viewmodule

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// Импорт репозитория Firestore
import com.example.compot.data.UserRepositoryFirebase
// Импорт локального репозитория (или старого UserRepository) и DAO
import com.example.compot.data.BookDao
import com.example.compot.data.UserEntity // Используйте UserEntity для Firestore и Local
import com.example.compot.data.UserRepository
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File

class ProfileViewModel(
    // Репозиторий для Firestore (основные данные)
    private val firestoreRepository: UserRepositoryFirebase,
    // Репозиторий для локальных данных (фото, Room)
    private val userRepository: UserRepository,
    private val bookDao: BookDao,
    private val context: Context,
    private val auth: FirebaseAuth
) : ViewModel() {

    // ID пользователя
    private val uid = auth.currentUser!!.uid

    // 1. ДАННЫЕ ИЗ FIRESTORE (nickname, description, genre)
    // Эти данные обновляются автоматически через StateFlow/Flow
    private val firestoreUserFlow = firestoreRepository.getUser(uid)

    // 2. ДАННЫЕ ИЗ ЛОКАЛЬНОГО ХРАНИЛИЩА (photoUri)
    // Эти данные будут храниться в Room, который управляется через localRepository
    private val _localPhotoPath = MutableStateFlow<String?>(null)

    // 3. КОЛИЧЕСТВО ИЗБРАННЫХ (из Room/BookDao)
    private val _favoriteCount = MutableStateFlow(0)
    val favoriteCount: StateFlow<Int> = _favoriteCount

    // 4. URI ФОТО ДЛЯ ИНТЕРФЕЙСА (преобразуется из локального пути)
    private val _profileImageUri = MutableStateFlow<Uri?>(null)
    val profileImageUri: StateFlow<Uri?> = _profileImageUri

    // ОБЪЕДИНЕННЫЙ ПОТОК (UserEntity - для UI)
    val user: StateFlow<UserEntity?> = combine(
        firestoreUserFlow,
        _localPhotoPath
    ) { firestoreData, localPath ->
        if (firestoreData == null) return@combine null

        // Создаем финальный объект UserEntity для UI
        firestoreData.copy(photoUri = localPath)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    init {
        // Запускаем загрузку локальных данных (фото и избранное)
        loadLocalData()
    }

    // -----------------------------
    // ЗАГРУЗКА ЛОКАЛЬНЫХ ДАННЫХ
    // -----------------------------
    fun loadLocalData() {
        viewModelScope.launch {
            // Загрузка локального пути фото из Room
            val userLocalData = userRepository.getUser(uid)
            val localPath = userLocalData?.photoUri
            _localPhotoPath.value = localPath

            // Обновление UI Uri из локального пути
            localPath?.let { path ->
                val file = File(path)
                _profileImageUri.value = if (file.exists()) Uri.fromFile(file) else null
            } ?: run {
                _profileImageUri.value = null
            }

            // Количество избранных
            loadFavorites()
        }
    }

    // -----------------------------
    // ЗАГРУЗКА КОЛ-ВА ИЗБРАННОГО (ИЗ ROOM)
    // -----------------------------
    private suspend fun loadFavorites() {
        try {
            _favoriteCount.value = bookDao.getFavoritesCount()
        } catch (e: Exception) {
            e.printStackTrace()
            _favoriteCount.value = 0
        }
    }

    // -----------------------------
    // ОБНОВЛЕНИЕ ПРОФИЛЯ (Отправляется только в Firestore)
    // -----------------------------
    fun updateProfile(nickname: String, description: String, favoriteGenre: String) {
        val current = user.value ?: return

        // Создаем объект только с данными для Firestore
        val updatedFirestoreUser = current.copy(
            nickname = nickname,
            description = description,
            favoriteGenre = favoriteGenre,
            photoUri = null // photoUri не сохраняем в Firestore
        )

        viewModelScope.launch {
            firestoreRepository.updateUser(updatedFirestoreUser)
        }
    }
    // В ProfileViewModel
    suspend fun saveProfileImageAndGetPath(uri: Uri): String {
        // вызывает UserRepository.saveProfileImage(uid, uri)
        return userRepository.saveProfileImage(uid, uri)
    }

    // -----------------------------
    // СОХРАНЕНИЕ ВЫБРАННОГО ФОТО (Локально)
    // -----------------------------
    fun updateProfilePicture(imageUri: Uri) {
        viewModelScope.launch {
            try {
                // 1. Сохраняем файл локально и получаем путь
                val savedPath = userRepository.saveProfileImage(uid, imageUri)

                // 2. Обновляем локальную запись Room с новым путём
                val currentUserLocal = userRepository.getUser(uid)
                currentUserLocal?.copy(photoUri = savedPath)?.let { updatedLocalUser ->
                    userRepository.updateUser(updatedLocalUser)
                }

                // 3. Обновляем локальные потоки данных в ViewModel
                _localPhotoPath.value = savedPath
                _profileImageUri.value = Uri.fromFile(File(savedPath))

                // В Firestore ничего не отправляем!

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // -----------------------------
    // УДАЛЕНИЕ ФОТО ПРОФИЛЯ (Локально)
    // -----------------------------
    fun removeUserPhoto() {
        viewModelScope.launch {
            try {
                // 1. Удаляем файл с диска
                userRepository.deleteProfileImage(uid)

                // 2. Обновляем локальную запись Room
                val currentUserLocal = userRepository.getUser(uid)
                currentUserLocal?.copy(photoUri = null)?.let { updatedLocalUser ->
                    userRepository.updateUser(updatedLocalUser)
                }

                // 3. Обновляем локальные потоки данных в ViewModel
                _localPhotoPath.value = null
                _profileImageUri.value = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // -----------------------------
    // УДАЛЕНИЕ АККАУНТА (Firestore + Local)
    // -----------------------------
    suspend fun deleteAccount(password: String): Result<Unit> {
        val firebaseUser = auth.currentUser
            ?: return Result.failure(Exception("Пользователь не авторизован"))

        return try {
            // 1. Реаутентификация
            val email = firebaseUser.email ?: return Result.failure(Exception("Email не доступен"))
            val credential = EmailAuthProvider.getCredential(email, password)
            firebaseUser.reauthenticate(credential).await()

            // 2. Удаляем данные из Firestore и локально
            firestoreRepository.deleteUser(uid) // Удаляем данные из Firestore
            userRepository.deleteUserAndImage(uid) // Удаляем данные (Room + Photo)

            // 3. Удаляем аккаунт Firebase
            firebaseUser.delete().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // -----------------------------
    // ВЫХОД ИЗ СИСТЕМЫ
    // -----------------------------
    fun logout() {
        viewModelScope.launch {
            // 1. Выход из Firebase
            auth.signOut()

            // 2. Очистка локальных данных (Удаление пользователя из Room и, если нужно, фото)
            // Используем метод, который очищает Room, но не удаляет фото с диска (поскольку при полном удалении аккаунта мы это делали).
            // Если вы хотите, чтобы фото удалялось при logout, используйте deleteUserAndImage.
            try {
                // Предполагаем, что этот метод просто очищает запись в Room, связанную с этим UID.
                // Если такого метода нет, используйте deleteUserAndImage или создайте метод:
                userRepository.deleteUser(uid) // <--- ЭТО САМОЕ ВАЖНОЕ
            } catch (e: Exception) {
                // Если пользователь уже удален, ничего страшного
                e.printStackTrace()
            }

            // 3. Сброс потоков данных в ViewModel
            _localPhotoPath.value = null
            _profileImageUri.value = null
            _favoriteCount.value = 0
        }
    }
}