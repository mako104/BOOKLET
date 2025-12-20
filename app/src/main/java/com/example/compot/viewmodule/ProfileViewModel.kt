package com.example.compot.viewmodule

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compot.data.UserRepositoryFirebase
import com.example.compot.data.BookDao
import com.example.compot.data.UserEntity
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
    private val firestoreRepository: UserRepositoryFirebase,
    private val userRepository: UserRepository,
    private val bookDao: BookDao,
    private val context: Context,
    private val auth: FirebaseAuth
) : ViewModel() {
    private val uid = auth.currentUser!!.uid
    private val firestoreUserFlow = firestoreRepository.getUser(uid)
    private val _localPhotoPath = MutableStateFlow<String?>(null)
    private val _favoriteCount = MutableStateFlow(0)
    val favoriteCount: StateFlow<Int> = _favoriteCount
    private val _profileImageUri = MutableStateFlow<Uri?>(null)
    val profileImageUri: StateFlow<Uri?> = _profileImageUri

    val user: StateFlow<UserEntity?> = combine(
        firestoreUserFlow,
        _localPhotoPath
    ) { firestoreData, localPath ->
        if (firestoreData == null) return@combine null
        firestoreData.copy(photoUri = localPath)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    init {
        loadLocalData()
    }

    fun loadLocalData() {
        viewModelScope.launch {
            // Загружаем локальные данные пользователя
            val userLocalData = userRepository.getUser(uid)
            val localPath = userLocalData?.photoUri

            // Обновляем путь к фото
            _localPhotoPath.value = localPath

            // Проверяем существование файла и обновляем URI
            if (localPath != null) {
                val file = File(localPath)
                if (file.exists()) {
                    _profileImageUri.value = Uri.fromFile(file)
                } else {
                    _profileImageUri.value = null
                    // Очищаем несуществующий путь из базы
                    userLocalData?.copy(photoUri = null)?.let {
                        userRepository.updateUser(it)
                    }
                }
            } else {
                _profileImageUri.value = null
            }

            loadFavorites()
        }
    }

    private suspend fun loadFavorites() {
        try {
            _favoriteCount.value = bookDao.getFavoritesCount()
        } catch (e: Exception) {
            e.printStackTrace()
            _favoriteCount.value = 0
        }
    }

    fun updateProfile(nickname: String, description: String, favoriteGenre: String) {
        val current = user.value ?: return
        val updatedFirestoreUser = current.copy(
            nickname = nickname,
            description = description,
            favoriteGenre = favoriteGenre,
            photoUri = null  // Не сохраняем путь в Firestore
        )

        viewModelScope.launch {
            firestoreRepository.updateUser(updatedFirestoreUser)
        }
    }

    fun updateProfilePicture(imageUri: Uri) {
        viewModelScope.launch {
            try {
                // Сохраняем фото локально
                val savedPath = userRepository.saveProfileImage(uid, imageUri)

                // Получаем текущего пользователя из локальной БД
                val currentUserLocal = userRepository.getUser(uid)

                if (currentUserLocal != null) {
                    // Обновляем существующего пользователя
                    val updatedLocalUser = currentUserLocal.copy(photoUri = savedPath)
                    userRepository.updateUser(updatedLocalUser)
                } else {
                    // Создаем нового пользователя в локальной БД
                    val firestoreUser = user.value
                    if (firestoreUser != null) {
                        val newLocalUser = UserEntity(
                            uid = uid,
                            email = firestoreUser.email,
                            nickname = firestoreUser.nickname,
                            description = firestoreUser.description,
                            favoriteGenre = firestoreUser.favoriteGenre,
                            photoUri = savedPath
                        )
                        userRepository.insertUser(newLocalUser)
                    }
                }

                // Обновляем UI
                _localPhotoPath.value = savedPath
                _profileImageUri.value = Uri.fromFile(File(savedPath))

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun removeUserPhoto() {
        viewModelScope.launch {
            try {
                // Удаляем файл
                userRepository.deleteProfileImage(uid)

                // Обновляем локальную БД
                val currentUserLocal = userRepository.getUser(uid)
                currentUserLocal?.copy(photoUri = null)?.let { updatedLocalUser ->
                    userRepository.updateUser(updatedLocalUser)
                }

                // Обновляем UI
                _localPhotoPath.value = null
                _profileImageUri.value = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deleteAccount(password: String): Result<Unit> {
        val firebaseUser = auth.currentUser
            ?: return Result.failure(Exception("Пользователь не авторизован"))

        return try {
            val email = firebaseUser.email ?: return Result.failure(Exception("Email не доступен"))
            val credential = EmailAuthProvider.getCredential(email, password)
            firebaseUser.reauthenticate(credential).await()

            // Удаляем из Firestore
            firestoreRepository.deleteUser(uid)

            // Удаляем локальные данные
            userRepository.deleteUserAndImage(uid)

            // Удаляем Firebase Auth
            firebaseUser.delete().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        viewModelScope.launch {
            auth.signOut()

            // НЕ УДАЛЯЕМ локальные данные при выходе!
            // Данные пользователя и фото остаются на устройстве

            // Только сбрасываем UI состояние
            _localPhotoPath.value = null
            _profileImageUri.value = null
            _favoriteCount.value = 0
        }
    }
}