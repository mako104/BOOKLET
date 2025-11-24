package com.example.compot.ui.theme.screens

import android.net.Uri // 1. ДОБАВЛЕН ИМПОРТ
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.compot.data.BookEntity // 2. ДОБАВЛЕН ИМПОРТ
import com.example.compot.ui.components.BookItem // 3. ДОБАВЛЕН ИМПОРТ
import com.example.compot.viewmodule.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(viewModel: BookViewModel, navController: NavController) {
    val books by viewModel.books.collectAsState()

    var name by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    // 4. ИЗМЕНЕНО: Храним Uri, а не String, чтобы было проще работать с файлами
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var coverImageUri by remember { mutableStateOf<Uri?>(null) }

    var editingBook by remember { mutableStateOf<BookEntity?>(null) }

    

    // Средство для выбора PDF
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        pdfUri = uri
    }
    // Средство для выбора обложки
    val coverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        coverImageUri = uri
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Моя библиотека") },
            )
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

             Button(
                onClick = {
                    val currentPdfUri = pdfUri
                    if (name.isNotBlank()) {
                        val bookToEdit = editingBook
                        if (bookToEdit != null) {
                             viewModel.updateBook(
                                bookToEdit.copy(
                                    name = name,
                                    author = author,
                                    description = description,
                                     fileUri = bookToEdit.fileUri,
                                    coverImageUri = bookToEdit.coverImageUri
                                )
                            )
                        } else if (currentPdfUri != null) {
                             viewModel.addBook(
                                BookEntity(
                                    name = name,
                                    author = author,
                                    description = description,
                                    fileUri = currentPdfUri.toString(),
                                    coverImageUri = coverImageUri?.toString()
                                )
                            )
                        }

                         editingBook = null
                        name = ""
                        author = ""
                        description = ""
                        pdfUri = null
                        coverImageUri = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (editingBook != null) "Сохранить изменения" else "Добавить книгу")
            }

            Spacer(Modifier.height(24.dp))
            Text("Список книг:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

             LazyColumn(modifier = Modifier.fillMaxSize()) {
                 items(books) { bookEntity ->
                     BookItem(
                         book = bookEntity,
                         onToggleFavorite = { viewModel.toggleFavorite(it) },
                         onCycleStatus = { viewModel.cycleReadingStatus(it) },
                         onItemClick = { bookId -> navController.navigate("book_detail/$bookId") }
                     )
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = {
                            editingBook = bookEntity
                            name = bookEntity.name
                            author = bookEntity.author
                            description = bookEntity.description
                             pdfUri = null
                            coverImageUri = null
                        }) {
                            Icon(Icons.Default.Create, contentDescription = "Редактировать")
                        }

                        IconButton(onClick = { viewModel.deleteBook(bookEntity) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                }
            }
        }
    }

 }
