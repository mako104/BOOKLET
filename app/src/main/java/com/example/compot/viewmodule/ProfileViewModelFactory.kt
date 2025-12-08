package com.example.compot.viewmodule

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.compot.data.BookDao
import com.example.compot.data.UserRepository
import com.example.compot.data.UserRepositoryFirebase // <-- НОВЫЙ ИМПОРТ
import com.google.firebase.auth.FirebaseAuth // <-- НОВЫЙ ИМПОРТ

class ProfileViewModelFactory(
    // 1. Обновлено
    private val firestoreRepository: UserRepositoryFirebase,
    // 2. Локальный репозиторий (старый UserRepository)
    private val userRepository: UserRepository,
    // 3. DAO
    private val bookDao: BookDao,
    // 4. Контекст
    private val context: Context,
    // 5. Firebase Auth (В ViewModel теперь используется auth.currentUser)
    private val auth: FirebaseAuth
) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            // ПЕРЕДАЕМ АРГУМЕНТЫ В ПРАВИЛЬНОМ ПОРЯДКЕ, КАК ОЖИДАЕТСЯ В КОНСТРУКТОРЕ VIEWMODEL
            if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(
                    firestoreRepository, // UserRepositoryFirebase
                    userRepository,      // UserRepository (Local)
                    bookDao,             // BookDao
                    context,             // Context
                    auth                 // FirebaseAuth
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }