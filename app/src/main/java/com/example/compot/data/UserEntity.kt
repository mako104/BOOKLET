package com.example.compot.data

import androidx.room.Entity
import androidx.room.PrimaryKey
//ulpan
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String = "", // Firebase UID
    val email: String = "",
    val nickname: String = "",
    val description: String = "",
    val favoriteGenre: String = "",
    val photoUri: String? = null // локальный путь к фото
)
