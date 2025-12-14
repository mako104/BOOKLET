package com.example.compot.ui.theme.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.compot.data.BookEntity
import com.example.compot.data.BookTag
import com.example.compot.ui.components.BookItem
import com.example.compot.viewmodule.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(viewModel: BookViewModel, navController: NavController) {
    val books by viewModel.books.collectAsState()

    // --- Состояния для полей ввода ---
    var name by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var coverImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedTag by remember { mutableStateOf(BookTag.HOBBY) } // 👈 ДОБАВЛЕНО: выбор тега

    var editingBook by remember { mutableStateOf<BookEntity?>(null) }

    // --- Лаунчеры для выбора файлов ---
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? -> pdfUri = uri }
    )
    val coverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? -> coverImageUri = uri }
    )

    // Функция для сброса всех полей ввода
    fun clearInputFields() {
        editingBook = null
        name = ""
        author = ""
        description = ""
        pdfUri = null
        coverImageUri = null
        selectedTag = BookTag.HOBBY // 👈 ДОБАВЛЕНО: сброс тега
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Моя библиотека") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // --- Поля для ввода данных ---
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Название книги") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Автор книги") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth()
            )

            // 👇 ДОБАВЛЕНО: Выбор тега
            Spacer(Modifier.height(12.dp))
            Text("Тег книги:", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BookTag.values().forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag.displayName) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // --- Кнопки для загрузки файлов ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { pdfLauncher.launch("application/pdf") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (pdfUri != null) "PDF выбран" else "Выбрать PDF")
                }
                Button(
                    onClick = { coverLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (coverImageUri != null) "Обложка выбрана" else "Выбрать обложку")
                }
            }
            Spacer(Modifier.height(16.dp))

            // --- Главная кнопка "Добавить" / "Сохранить" ---
            Button(
                onClick = {
                    val bookToEdit = editingBook
                    if (bookToEdit != null) {
                        // --- ЛОГИКА ОБНОВЛЕНИЯ ---
                        viewModel.updateBook(
                            bookToEdit.copy(
                                name = name,
                                author = author,
                                description = description,
                                tag = selectedTag // 👈 ДОБАВЛЕНО: обновляем тег
                                // Файлы при редактировании не меняем для простоты
                            )
                        )
                    } else {
                        // --- ЛОГИКА ДОБАВЛЕНИЯ ---
                        val currentPdfUri = pdfUri
                        if (name.isNotBlank() && currentPdfUri != null) {
                            viewModel.addBook(
                                name = name,
                                author = author,
                                description = description,
                                fileUri = currentPdfUri,
                                coverImageUri = coverImageUri,
                                tag = selectedTag // 👈 ДОБАВЛЕНО: передаем тег
                            )
                        }
                    }
                    clearInputFields()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (editingBook != null) "Сохранить изменения" else "Добавить книгу")
            }

            Spacer(Modifier.height(24.dp))
            Text("Список книг:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            // --- Список книг ---
            if (books.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text("Нет книг. Добавьте первую книгу.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(books) { book ->
                        Column {
                            BookItem(
                                book = book,
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCycleStatus = { viewModel.cycleReadingStatus(it) },
                                onItemClick = { bookId -> navController.navigate("book_detail/$bookId") }
                            )
                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = {
                                        // Заполняем поля для редактирования
                                        editingBook = book
                                        name = book.name
                                        author = book.author
                                        description = book.description
                                        selectedTag = book.tag // 👈 ДОБАВЛЕНО: загружаем текущий тег
                                        pdfUri = null // При редактировании не требуем выбирать PDF заново
                                        coverImageUri = null
                                    }
                                ) {
                                    Icon(Icons.Default.Create, contentDescription = "Редактировать")
                                }
                                IconButton(
                                    onClick = { viewModel.deleteBook(book) }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}