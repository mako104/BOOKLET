package com.example.compot.viewmodule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.compot.data.UserRepository
import com.example.compot.data.UserRepositoryFirebase
import com.example.compot.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

class AuthViewModelFactory(
    private val auth: FirebaseAuth,
    private val firestoreRepository: UserRepositoryFirebase,
    private val localRepository: UserRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(auth, firestoreRepository, localRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}