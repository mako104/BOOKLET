package com.example.compot.ui.theme.screens // 1. ИСПРАВЛЕНО: Пакет теперь совпадает с путем к файлу

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // 2. ДОБАВЛЕН импорт для items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.compot.ui.components.BookItem
import com.example.compot.viewmodule.BookViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: BookViewModel,
               navController: NavController) {
     val books by viewModel.books.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Каталог книг") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            items(books) { bookEntity ->
                BookItem(
                    book = bookEntity,
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onCycleStatus = { viewModel.cycleReadingStatus(it) } ,
                    onItemClick = { bookId ->
                        navController.navigate("book_detail/$bookId")}
                )
            }
        }
    }
}
