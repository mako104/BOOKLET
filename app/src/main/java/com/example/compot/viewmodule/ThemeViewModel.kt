package com.example.compot.viewmodule

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State

class ThemeViewModel(private val context: Context) : ViewModel() {

    private val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    private val _selectedBookUri = mutableStateOf<Uri?>(null)
    val selectedBookUri: State<Uri?> = _selectedBookUri

    fun selectBookUri(uri: String) {
        _selectedBookUri.value = Uri.parse(uri)
    }

        fun toggleTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
        viewModelScope.launch {
            prefs.edit().putBoolean("dark_theme", isDark).apply()
        }
    }
}

@Suppress("UNCHECKED_CAST")
class ThemeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ThemeViewModel(context) as T
    }
}
