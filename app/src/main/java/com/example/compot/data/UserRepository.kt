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

    // 🔥 Новый метод — копирует фото в память приложения
    suspend fun saveProfileImage(imageUri: Uri): String = withContext(Dispatchers.IO) {

        val inputStream: InputStream? =
            context.contentResolver.openInputStream(imageUri)

        val outputFile = File(context.filesDir, "profile_photo.jpg")
        val outputStream: OutputStream = outputFile.outputStream()

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return@withContext outputFile.absolutePath
    }
}
