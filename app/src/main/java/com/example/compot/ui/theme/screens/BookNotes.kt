package com.example.compot.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.compot.data.BookEntity
import com.example.compot.viewmodule.BookViewModel
@Composable
fun BookNotes(
    book: BookEntity?,
    viewModel: BookViewModel
) {
    if (book == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Получаем актуальные заметки из StateFlow
    val selectedBook by viewModel.selectedBook.collectAsState()
    val currentNotes = selectedBook?.notes ?: book.notes

    var notesText by remember { mutableStateOf(currentNotes) }
    var isEditing by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    // Синхронизируем при изменении книги в ViewModel
    LaunchedEffect(selectedBook) {
        notesText = selectedBook?.notes ?: ""
    }

    // Синхронизируем при изменении локального book
    LaunchedEffect(book) {
        notesText = book.notes
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Сохранить изменения") },
            text = { Text("Сохранить заметки?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        // ✅ Обновляем через ViewModel
                        viewModel.updateNotes(book.id, notesText)
                        isEditing = false
                        showSaveDialog = false
                    }
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Заметки к книге", style = MaterialTheme.typography.headlineSmall)

            Row {
                if (isEditing) {
                    IconButton(
                        onClick = {
                            // ✅ Используем актуальные заметки из ViewModel
                            notesText = selectedBook?.notes ?: ""
                            isEditing = false
                        }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }

                    IconButton(
                        onClick = {
                            // ✅ Сравниваем с актуальными данными
                            val currentBookNotes = selectedBook?.notes ?: ""
                            if (notesText.trim() != currentBookNotes.trim()) {
                                showSaveDialog = true
                            } else {
                                isEditing = false
                            }
                        },
                        enabled = notesText.trim() != (selectedBook?.notes ?: "").trim()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                    }
                } else {
                    IconButton(onClick = { isEditing = true }) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }

                    if (notesText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                // ✅ Обновляем через ViewModel
                                viewModel.updateNotes(book.id, "")
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isEditing) {
            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                label = { Text("Ваши заметки") },
                maxLines = 20,
                singleLine = false
            )
        } else {
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                if (notesText.isNotBlank()) {
                    Text(
                        text = notesText,
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.NoteAdd,
                                contentDescription = null,
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("Заметок пока нет")
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { isEditing = true }) {
                                Text("Добавить заметки")
                            }
                        }
                    }
                }
            }
        }
    }
}