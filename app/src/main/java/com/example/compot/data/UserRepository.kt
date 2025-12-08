package com.example.compot.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream

class UserRepository(
    private val userDao: UserDao,
    private val context: Context
) {

    suspend fun getUser(uid: String) = userDao.getUser(uid)

    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)

    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)

    suspend fun deleteUser(uid: String) = userDao.deleteUser(uid)

    /**
     * Сохраняет выбранное изображение в internal storage приложения
     * и возвращает абсолютный путь к файлу.
     * Файл называется profile_photo_{uid}.jpg
     */
    suspend fun saveProfileImage(uid: String, imageUri: Uri): String = withContext(Dispatchers.IO) {
        val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
        val outputFile = File(context.filesDir, "profile_photo_$uid.jpg")
        val outputStream: OutputStream = outputFile.outputStream()

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return@withContext outputFile.absolutePath
    }

    /**
     * Удаляет фото профиля файла profile_photo_{uid}.jpg, если он существует.
     * Возвращает true если файл был удалён или не существовал, false при ошибке удаления.
     */
    suspend fun deleteProfileImage(uid: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "profile_photo_$uid.jpg")
        return@withContext if (file.exists()) {
            file.delete()
        } else {
            true // Файл не существует - считаем успехом
        }
    }

    /**
     * Удаляет данные пользователя из Room и локальное фото.
     */
    suspend fun deleteUserAndImage(uid: String) = withContext(Dispatchers.IO) {
        deleteProfileImage(uid)
        deleteUser(uid)
    }
}