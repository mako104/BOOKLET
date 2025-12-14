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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.compot.data.BookEntity
import com.example.compot.viewmodule.BookViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.text.font.FontWeight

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

    val selectedBook by viewModel.selectedBook.collectAsState()
    val currentBook = selectedBook ?: book
    val currentNotes by remember(currentBook.notes) {
        derivedStateOf { currentBook.notes }
    }

    var notesText by remember { mutableStateOf(currentNotes) }
    var isEditing by remember { mutableStateOf(false) }
    var originalNotes by remember { mutableStateOf(currentNotes) } // Сохраняем оригинал для отмены

    LaunchedEffect(currentBook.notes) {
        notesText = currentBook.notes
        originalNotes = currentBook.notes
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
            Column {
                Text(
                    "Заметки",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (currentNotes.isNotBlank()) {
                    Text(
                        "${currentNotes.length} символов",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row {
                if (isEditing) {
                    IconButton(
                        onClick = {
                            notesText = originalNotes
                            isEditing = false
                        }
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Отмена",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.updateNotes(currentBook.id, notesText)
                            isEditing = false
                        },
                        enabled = notesText.trim() != originalNotes.trim()
                    ) {
                        Icon(
                            Icons.Default.Save,
                            contentDescription = "Сохранить",
                            tint = if (notesText.trim() != originalNotes.trim())
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        )
                    }
                } else {
                    IconButton(
                        onClick = { isEditing = true },
                        enabled = true
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Редактировать"
                        )
                    }

                    if (currentNotes.isNotBlank()) {
                        IconButton(
                            onClick = {
                                isEditing = false
                                viewModel.updateNotes(currentBook.id, "")
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить все заметки",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isEditing) {
            Column {
                Text(
                    "Быстрые шаблоны:",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = {
                            val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
                            val template = """
                                📝 Заметка от $currentDate
                                
                                Текст вашей заметки...
                                
                                ---
                                
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("📝 Заметка") }
                    )
                    AssistChip(
                        onClick = {
                            val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                            val template = """
                                📖 Цитата от $currentDate
                                
                                "Ваша цитата здесь..."
                                
                                📝 Комментарий:
                                
                                💭 Реакция/анализ:
                                
                                ---
                                
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("📖 Цитата") }
                    )

                    // 💡 Идея (улучшенный шаблон)
                    AssistChip(
                        onClick = {
                            val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                            val template = """
                                💡 Идея от $currentDate
                                
                                Описание идеи...
                                
                                🔗 Связано с главой/темой:
                                
                                ✅ Действия к реализации:
                                - 
                                - 
                                
                                ---
                                
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("💡 Идея") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = {
                            val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                            val template = """
                                📊 Прогресс от $currentDate
                                
                                📖 Прочитано страниц: [вставьте количество]
                                ⏱ Время чтения: [вставьте время]
                                📍 Текущая позиция: [глава/страница]
                                
                                ✨ Ключевые моменты:
                                • 
                                • 
                                • 
                                
                                ❓ Вопросы/непонятные моменты:
                                - 
                                - 
                                
                                📋 Планы на следующую сессию:
                                - 
                                - 
                                
                                ---
                                
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("📊 Прогресс") }
                    )

                    AssistChip(
                        onClick = {
                            val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                            val template = """
                                🎯 Резюме от $currentDate
                                
                                📌 Основная мысль главы/раздела:
                                
                                🔍 Что нового узнал:
                                
                                🤔 Как применить в жизни/работе:
                                
                                ⭐ Оценка материала: [1-5]
                                
                                ---
                                
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("🎯 Резюме") }
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    "💡 Совет: Шаблоны автоматически вставляют текущую дату. Вы можете редактировать текст после вставки.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    label = { Text("Ваши заметки") },
                    placeholder = {
                        Text("Начните писать или используйте шаблоны выше...")
                    },
                    supportingText = {
                        Text("${notesText.length} символов")
                    },
                    maxLines = 20,
                    singleLine = false
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            notesText = originalNotes
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Отмена")
                    }

                    Button(
                        onClick = {
                            viewModel.updateNotes(currentBook.id, notesText)
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f),
                        enabled = notesText.trim() != originalNotes.trim()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Сохранить")
                    }
                }
            }
        } else {
            if (currentNotes.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Ваши заметки",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "${currentNotes.length} симв.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = currentNotes,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(24.dp))

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = { isEditing = true },
                                modifier = Modifier.width(200.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Редактировать")
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Default.NoteAdd,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "Заметок пока нет",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Добавьте свои мысли, цитаты и идеи по этой книге.\n" +
                                    "Используйте готовые шаблоны для быстрого старта!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(32.dp))
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.width(200.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Добавить заметки")
                        }
                    }
                }
            }
        }
    }
}