package com.example.compot.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.compot.R
import com.example.compot.data.BookEntity
import com.example.compot.data.ReadingStatus
import com.example.compot.viewmodule.BookViewModel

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
    val tabs = listOf("Детали", "Заметки")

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
        // --- ГЛАВНОЕ ИСПРАВЛЕНИЕ: BottomAppBar вынесен из TopAppBar ---
        bottomBar = {
            // Кнопка "Читать" будет видна только если у книги есть ссылка на файл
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
                1 -> BookNotes(book = book)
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
                val status = book.status ?: ReadingStatus.NOT_STARTED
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
fun BookNotes(book: BookEntity?) {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Text(
            "Раздел заметок для книги '${book?.name ?: ""}' в разработке.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
