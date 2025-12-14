package com.example.compot.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

data class Book(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val author: String = "",
    val description: String = "",
    @get:Exclude var isFavorite: Boolean = false,
    val fileUrl: String = "",
    val coverImageUrl: String? = null
)
