package com.example.compot.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.compot.R
import com.example.compot.data.BookEntity
import com.example.compot.data.BookTag
import com.example.compot.viewmodule.BookViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    viewModel: BookViewModel,
    bookId: Int,
    onNavigateUp: () -> Unit,
    onReadClick: (BookEntity) -> Unit
) {
    val book by viewModel.selectedBook.collectAsState()
    val pageCount by viewModel.pageCount.collectAsState()

    LaunchedEffect(key1 = bookId) {
        viewModel.loadBookById(bookId)
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Детали", "Заметки", "Теги")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = book?.name ?: "Загрузка...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        },
        bottomBar = {
            book?.let { currentBook ->
                if (currentBook.fileUri.isNotEmpty()) {
                    BottomAppBar {
                        Spacer(Modifier.weight(1f))
                        Button(onClick = { onReadClick(currentBook) }) {
                            Text("Читать")
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> BookInfo(book = book, pageCount = pageCount)
                1 -> BookNotesTab(book = book, viewModel = viewModel) // Используем простую версию
                2 -> BookTagsTab(book = book, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BookInfo(book: BookEntity?, pageCount: Int) {
    if (book == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .height(250.dp)
                .fillMaxWidth(0.6f),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            AsyncImage(
                model = book.coverImageUri,
                contentDescription = "Обложка книги ${book.name}",
                placeholder = painterResource(id = R.drawable.ic_launcher_background),
                error = painterResource(id = R.drawable.ic_launcher_background),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (book.author.isNotBlank()) {
            Text(
                text = book.author,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val status = book.status
                Icon(
                    imageVector = status.icon,
                    contentDescription = "Статус",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = status.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (pageCount > 0) "Страниц: $pageCount" else "Подсчет страниц...",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (book.description.isNotBlank()) {
            Text(
                text = "Описание:",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = book.description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
@Composable
fun BookNotesTab(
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
    var originalNotes by remember { mutableStateOf(currentNotes) }

    LaunchedEffect(currentBook.notes) {
        notesText = currentBook.notes
        originalNotes = currentBook.notes
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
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
                                // Очищаем все заметки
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
                            val template = """
                                Простая заметка: ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())}
                                
                                Текст вашей заметки...
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("📝 Заметка") }
                    )

                    AssistChip(
                        onClick = {
                            val template = """
                                Цитата от ${SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())}
                                "Ваша цитата здесь..."
                                
                                Комментарий к цитате...
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("📖 Цитата") }
                    )
                    AssistChip(
                        onClick = {
                            val template = """
                                💡 Идея: ${SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())}
                                
                                Описание идеи...
                            """.trimIndent()

                            val newNotes = if (notesText.isBlank()) template else "$notesText\n\n$template"
                            notesText = newNotes
                        },
                        label = { Text("💡 Идея") }
                    )
                }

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
                            "Добавьте свои мысли, цитаты и идеи по этой книге",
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

@Composable
fun BookTagsTab(
    book: BookEntity?,
    viewModel: BookViewModel
) {
    if (book == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Тег книги",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Label,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    book.tag.displayName,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "Выберите новый тег:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BookTag.values().forEach { tag ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        viewModel.updateBookTag(book.id, tag)
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (book.tag == tag)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Label,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Text(
                            tag.displayName,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}