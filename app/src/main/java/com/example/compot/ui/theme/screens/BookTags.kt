package com.example.compot.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Label
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.compot.data.BookEntity
import com.example.compot.data.BookTag
import com.example.compot.viewmodule.BookViewModel

@Composable
fun BookTags(
    book: BookEntity?,
    viewModel: BookViewModel
) {
    // Показываем загрузку если книга не загружена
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
        // Заголовок
        Text(
            text = "Теги книги",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Текущий тег
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Label,
                    contentDescription = "Тег",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Текущий тег",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = book.tag.displayName,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Выбор нового тега
        Text(
            text = "Выберите новый тег:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопки выбора тега
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BookTag.values().forEach { tag ->
                val isCurrentTag = book.tag == tag

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        // Меняем тег только если он отличается
                        if (!isCurrentTag) {
                            viewModel.updateBookTag(book.id, tag)
                        }
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrentTag) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Иконка
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Label,
                                contentDescription = tag.displayName,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Название тега
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = tag.displayName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            when (tag) {
                                BookTag.WORK -> Text(
                                    text = "Рабочая литература, документы",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                BookTag.UNIVERSITY -> Text(
                                    text = "Учебники, курсы, лекции",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                BookTag.HOBBY -> Text(
                                    text = "Хобби, развлечения, художественная литература",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Индикатор текущего тега
                        if (isCurrentTag) {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Подсказка
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "О тегах",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Теги помогают организовать вашу библиотеку. " +
                            "Используйте их для фильтрации книг в поиске.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}