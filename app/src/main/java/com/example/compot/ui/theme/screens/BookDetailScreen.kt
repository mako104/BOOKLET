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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.compot.R
import com.example.compot.data.BookEntity
import com.example.compot.data.BookTag
import com.example.compot.viewmodule.BookViewModel

// ============================================
// ГЛАВНЫЙ ЭКРАН ДЕТАЛЕЙ КНИГИ
// ============================================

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
                1 -> BookNotesScreen(book = book, viewModel = viewModel)
                2 -> BookTagsScreen(book = book, viewModel = viewModel)
            }
        }
    }
}

// ============================================
// ВКЛАДКА 1: ДЕТАЛИ КНИГИ
// ============================================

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

// ============================================
// ВКЛАДКА 2: ЗАМЕТКИ
// ============================================

// 📝 МОДЕЛЬ ЗАМЕТКИ
data class Note(
    val category: String,
    val icon: String,
    val timestamp: String,
    val quote: String,
    val content: String
)

@Composable
fun BookNotesScreen(
    book: BookEntity?,
    viewModel: BookViewModel
) {
    // Используем StateFlow из ViewModel для получения актуальных данных
    val currentBook by viewModel.selectedBook.collectAsState()
    val actualBook = currentBook ?: book

    // Получаем текущие заметки
    var notesText by remember { mutableStateOf(actualBook?.notes ?: "") }
    var isEditing by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showDeleteNoteDialog by remember { mutableStateOf<Note?>(null) }

    // Парсинг заметок - обновляется при изменении книги
    val parsedNotes = remember(actualBook?.notes) {
        parseNotes(actualBook?.notes ?: "")
    }

    // ✅ ВАЖНО: Обновляем notesText при изменении книги
    LaunchedEffect(actualBook?.notes) {
        notesText = actualBook?.notes ?: ""
    }

    // Показываем индикатор загрузки если книга не загружена
    if (actualBook == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Диалог подтверждения очистки
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Удалить все заметки?") },
            text = {
                Text("Это действие нельзя отменить. Все ваши заметки будут безвозвратно удалены.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // ✅ Очищаем заметки через ViewModel
                        viewModel.updateNotes(actualBook.id, "")
                        notesText = ""
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Удалить все")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Диалог удаления отдельной заметки
    showDeleteNoteDialog?.let { noteToDelete ->
        AlertDialog(
            onDismissRequest = { showDeleteNoteDialog = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("Удалить заметку?") },
            text = {
                Text("Заметка \"${noteToDelete.content.take(50)}...\" будет удалена.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updatedNotes = deleteNote(notesText, noteToDelete)
                        // ✅ Сохраняем обновленные заметки через ViewModel
                        viewModel.updateNotes(actualBook.id, updatedNotes)
                        notesText = updatedNotes
                        showDeleteNoteDialog = null
                    }
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteNoteDialog = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок и действия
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
                if (parsedNotes.isNotEmpty()) {
                    Text(
                        "${parsedNotes.size} ${getNoteWord(parsedNotes.size)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isEditing && notesText.isNotBlank()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.DeleteSweep, "Очистить все")
                    }
                }

                if (!isEditing) {
                    FilledTonalButton(
                        onClick = { isEditing = true },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Редактировать")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isEditing) {
            // Режим редактирования
            EditModeContent(
                notesText = notesText,
                onNotesChange = { notesText = it },
                onSave = {
                    // ✅ Сохраняем через ViewModel
                    viewModel.updateNotes(actualBook.id, notesText)
                    isEditing = false
                },
                onCancel = {
                    // Возвращаем оригинальные заметки
                    notesText = actualBook.notes
                    isEditing = false
                }
            )
        } else {
            // Режим просмотра
            if (parsedNotes.isEmpty()) {
                // ✅ Измененный EmptyNotesView
                EmptyNotesView(onAddClick = { isEditing = true })
            } else {
                NotesListView(
                    notes = parsedNotes,
                    onDeleteNote = { note -> showDeleteNoteDialog = note }
                )
            }
        }
    }
}

// 📝 СПИСОК ЗАМЕТОК
@Composable
private fun NotesListView(
    notes: List<Note>,
    onDeleteNote: (Note) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(notes) { note ->
            NoteCard(
                note = note,
                onDelete = { onDeleteNote(note) }
            )
        }

        item {
            Spacer(Modifier.height(16.dp))
        }
    }
}

// 🎴 КАРТОЧКА ЗАМЕТКИ
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteCard(
    note: Note,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Заголовок с категорией и временем
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = getCategoryColor(note.icon),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = note.icon,
                            modifier = Modifier.padding(6.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Column {
                        Text(
                            note.category,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            note.timestamp,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Цитата
            if (note.quote.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.FormatQuote,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = note.quote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = if (expanded) Int.MAX_VALUE else 2
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Содержание заметки
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (expanded) Int.MAX_VALUE else 3,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Индикатор "развернуть"
            if (!expanded && note.content.length > 100) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        "Показать больше",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ✏ РЕЖИМ РЕДАКТИРОВАНИЯ
@Composable
private fun EditModeContent(
    notesText: String,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = notesText,
            onValueChange = onNotesChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = { Text("Редактировать заметки") },
            placeholder = {
                Text("Здесь вы можете вручную редактировать все заметки...")
            },
            supportingText = {
                Text("${notesText.length} символов")
            }
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Отмена")
            }
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Сохранить")
            }
        }
    }
}

// 📭 ПУСТОЙ ЭКРАН
@Composable
private fun EmptyNotesView(onAddClick: () -> Unit) {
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
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onAddClick,
                modifier = Modifier.width(200.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Добавить заметку")
            }
        }
    }
}

// ============================================
// ВКЛАДКА 3: ТЕГИ
// ============================================

@Composable
fun BookTagsScreen(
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

        // Текущий тег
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

        // Выбор тега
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

// ============================================
// ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ
// ============================================

// Парсинг заметок из текста
private fun parseNotes(notesText: String): List<Note> {
    if (notesText.isBlank()) return emptyList()

    val notes = mutableListOf<Note>()
    val noteBlocks = notesText.split("---").filter { it.isNotBlank() }

    for (block in noteBlocks) {
        try {
            val lines = block.trim().lines().filter { it.isNotBlank() }
            if (lines.size < 2) continue

            val headerLine = lines[0]
            val categoryMatch = """\[(.?)\]\s(.*)""".toRegex().find(headerLine)

            val (icon, category) = if (categoryMatch != null) {
                val iconAndCategory = categoryMatch.groupValues[1].split(" ", limit = 2)
                Pair(
                    iconAndCategory.getOrNull(0) ?: "📝",
                    iconAndCategory.getOrNull(1) ?: "Общее"
                )
            } else {
                Pair("📝", "Общее")
            }

            val timestamp = categoryMatch?.groupValues?.getOrNull(2) ?: ""

            val quoteLine = lines.find { it.startsWith("📖") }
            val quote = quoteLine?.removePrefix("📖")?.trim()?.removeSurrounding("\"") ?: ""

            val contentLine = lines.find { it.startsWith("💭") }
            val content = contentLine?.removePrefix("💭")?.trim() ?: ""

            if (content.isNotBlank()) {
                notes.add(
                    Note(
                        category = category,
                        icon = icon,
                        timestamp = timestamp.trim(),
                        quote = quote,
                        content = content
                    )
                )
            }
        } catch (e: Exception) {
            continue
        }
    }

    return notes.reversed()
}

// Удаление заметки из текста
private fun deleteNote(notesText: String, noteToDelete: Note): String {
    val blocks = notesText.split("---")
    val filteredBlocks = blocks.filter { block ->
        !block.contains(noteToDelete.content) ||
                !block.contains(noteToDelete.quote)
    }
    return filteredBlocks.joinToString("---").trim()
}

// Получение цвета по иконке категории
@Composable
private fun getCategoryColor(icon: String): Color {
    return when (icon) {
        "⭐" -> MaterialTheme.colorScheme.tertiaryContainer
        "❓" -> MaterialTheme.colorScheme.secondaryContainer
        "💬" -> MaterialTheme.colorScheme.primaryContainer
        "💡" -> Color(0xFFFFE082)
        "✅" -> Color(0xFFC8E6C9)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
}

// Склонение слова "заметка"
private fun getNoteWord(count: Int): String {
    return when {
        count % 10 == 1 && count % 100 != 11 -> "заметка"
        count % 10 in 2..4 && (count % 100 < 10 || count % 100 >= 20) -> "заметки"
        else -> "заметок"
    }
}