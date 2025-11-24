package com.example.compot.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.compot.data.BookEntity
import com.example.compot.ui.components.BookItem
import com.example.compot.viewmodule.BookViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: BookViewModel,
    navController: NavController
) {
    val allBooks by viewModel.books.collectAsState()
    val favoriteBooks = allBooks.filter { it.isFavorite }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Избранные книги") }
            )
        }
    ) { innerPadding ->
         if (favoriteBooks.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Пока нет избранных книг")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                items(favoriteBooks) { bookEntity ->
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
}
