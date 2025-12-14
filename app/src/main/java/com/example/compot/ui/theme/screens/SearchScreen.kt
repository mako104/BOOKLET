package com.example.compot.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.compot.data.BookTag
import com.example.compot.data.ReadingStatus
import com.example.compot.ui.components.BookItem
import com.example.compot.viewmodule.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: BookViewModel,
    navController: NavController
) {
    val books by viewModel.filteredBooks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTag by viewModel.selectedTag.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Поиск и фильтры") },
                actions = {
                    IconButton(
                        onClick = { viewModel.clearFilters() }
                    ) {
                        Icon(
                            Icons.Default.ClearAll,
                            contentDescription = "Очистить фильтры"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 🔍 ПОИСК ПО НАЗВАНИЮ
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                label = { Text("Поиск по названию или автору") },
                placeholder = { Text("Введите название книги...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { viewModel.setSearchQuery("") }
                        ) {
                            Icon(Icons.Default.Close, "Очистить")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // 🏷 ФИЛЬТР ПО ТЕГАМ
            Text("Теги:", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BookTag.values().forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = {
                            viewModel.setSelectedTag(
                                if (selectedTag == tag) null else tag
                            )
                        },
                        label = { Text(tag.displayName) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 📖 ФИЛЬТР ПО СТАТУСУ
            Text("Статус чтения:", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReadingStatus.values().forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = {
                            viewModel.setSelectedStatus(
                                if (selectedStatus == status) null else status
                            )
                        },
                        label = { Text(status.displayName) },
                        leadingIcon = {
                            Icon(
                                status.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 🔤 СОРТИРОВКА
            Text("Сортировка:", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = sortOrder == BookViewModel.SortOrder.ASC,
                    onClick = { viewModel.setSortOrder(BookViewModel.SortOrder.ASC) },
                    label = { Text("А → Я") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.SortByAlpha,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                FilterChip(
                    selected = sortOrder == BookViewModel.SortOrder.DESC,
                    onClick = { viewModel.setSortOrder(BookViewModel.SortOrder.DESC) },
                    label = { Text("Я → А") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.SortByAlpha,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            // 📚 РЕЗУЛЬТАТЫ ПОИСКА
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Найдено книг: ${books.size}",
                    style = MaterialTheme.typography.titleMedium
                )

                if (selectedTag != null || selectedStatus != null || searchQuery.isNotBlank()) {
                    AssistChip(
                        onClick = { viewModel.clearFilters() },
                        label = { Text("Сбросить фильтры") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // 📖 СПИСОК КНИГ
            if (books.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text("Книги не найдены")
                        Text(
                            "Попробуйте изменить параметры поиска",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(books) { book ->
                        BookItem(
                            book = book,
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onCycleStatus = { viewModel.cycleReadingStatus(it) },
                            onItemClick = { bookId ->
                                navController.navigate("book_detail/$bookId")
                            }
                        )
                    }
                }
            }
        }
    }
}