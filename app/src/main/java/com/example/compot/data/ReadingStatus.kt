package com.example.compot.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.ui.graphics.vector.ImageVector

enum class ReadingStatus(val displayName: String, val icon: ImageVector) {
    NOT_STARTED(
        displayName = "Не начато",
        icon = Icons.Default.PlayCircleOutline
    ),
    IN_PROGRESS(
        displayName = "В процессе",
        icon = Icons.Default.HourglassTop
    ),
    COMPLETED(
        displayName = "Завершено",
        icon = Icons.Default.CheckCircle
    )
}
