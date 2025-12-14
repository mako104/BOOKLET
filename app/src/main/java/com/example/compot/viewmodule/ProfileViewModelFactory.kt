package com.example.compot.viewmodule

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.compot.data.BookDao
import com.example.compot.data.UserRepository
import com.example.compot.data.UserRepositoryFirebase
import com.google.firebase.auth.FirebaseAuth

class ProfileViewModelFactory(
    private val firestoreRepository: UserRepositoryFirebase,
    private val userRepository: UserRepository,
    private val bookDao: BookDao,
    private val context: Context,
    private val auth: FirebaseAuth
) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(
                    firestoreRepository,
                    userRepository,
                    bookDao,
                    context,
                    auth
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }