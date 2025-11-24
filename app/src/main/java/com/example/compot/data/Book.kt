package com.example.compot.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

data class Book(
    @DocumentId // Автоматически подставит ID документа из Firestore
    val id: String = "",
    val name: String = "",
    val author: String = "",
    val description: String = "",
    @get:Exclude var isFavorite: Boolean = false,
    val fileUrl: String = "", // Ссылка на PDF в Firebase Storage
    val coverImageUrl: String? = null // Ссылка на обложку в Firebase Storage
)
