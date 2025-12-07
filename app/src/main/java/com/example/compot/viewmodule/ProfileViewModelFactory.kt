package com.example.compot.viewmodule

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.compot.data.BookDao
import com.example.compot.data.UserRepository

class ProfileViewModelFactory(
    private val repository: UserRepository,
    private val bookDao: BookDao,
    private val context: Context,
    private val uid: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(repository, bookDao, context, uid) as T
    }
}
