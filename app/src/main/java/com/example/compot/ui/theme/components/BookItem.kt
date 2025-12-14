package com.example.compot.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Label
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.compot.R
import com.example.compot.data.BookEntity
import com.example.compot.data.ReadingStatus

@Composable
fun BookItem(
    book: BookEntity,
    onToggleFavorite: (BookEntity) -> Unit,
    onCycleStatus: (BookEntity) -> Unit,
    onItemClick: (Int) -> Unit
) {
    val statusIcon: ImageVector
    val statusIconColor: Color
    val statusContentDescription: String

    when (book.status) {
        ReadingStatus.IN_PROGRESS -> {
            statusIcon = Icons.Default.PlayCircleFilled
            statusIconColor = MaterialTheme.colorScheme.tertiary
            statusContentDescription = "Статус: В процессе"
        }
        ReadingStatus.COMPLETED -> {
            statusIcon = Icons.Default.CheckCircle
            statusIconColor = Color(0xFF4CAF50)
            statusContentDescription = "Статус: Завершено"
        }
        ReadingStatus.NOT_STARTED -> {
            statusIcon = Icons.Default.Circle
            statusIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            statusContentDescription = "Статус: Не начато"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onItemClick(book.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            AsyncImage(
                model = book.coverImageUri,
                contentDescription = "Обложка книги ${book.name}",
                placeholder = painterResource(id = R.drawable.ic_launcher_background),
                error = painterResource(id = R.drawable.ic_launcher_background),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(100.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = book.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Row {
                        IconButton(
                            onClick = { onCycleStatus(book) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = statusContentDescription,
                                tint = statusIconColor
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(book) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (book.isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Добавить в избранное",
                                tint = if (book.isFavorite) MaterialTheme.colorScheme.primary else LocalContentColor.current
                            )
                        }
                    }
                }

                // 👇 ИСПРАВЛЕНО: Отображение тега
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Label,
                        contentDescription = "Тег",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = book.tag.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (book.author.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (book.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}