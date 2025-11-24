package com.example.compot.ui.theme.screens

import android.net.Uri
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.compot.viewmodule.BookViewModel
import com.example.compot.viewmodule.ThemeViewModel
import com.github.barteksc.pdfviewer.PDFView
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookViewModel: BookViewModel,
    themeViewModel: ThemeViewModel,
    onNavigateUp: () -> Unit
) {
    Log.d("DEBUG_PDF", "[ReaderScreen] Composable recomposed.")

    val bookUriState = bookViewModel.selectedBookUri
    val bookTitleState = bookViewModel.selectedBookTitle

    val currentBookUri = bookUriState.value
    val currentBookTitle = bookTitleState.value

    Log.d("DEBUG_PDF", "[ReaderScreen] URI from ViewModel: $currentBookUri")
    Log.d("DEBUG_PDF", "[ReaderScreen] Title from ViewModel: $currentBookTitle")

    if (currentBookUri == null || currentBookTitle == null) {
        Log.w("DEBUG_PDF", "[ReaderScreen] Data is not ready. Showing CircularProgressIndicator.")
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Log.d("DEBUG_PDF", "[ReaderScreen] Data is ready. Proceeding to display PDF.")

    val context = LocalContext.current
    val isDark by themeViewModel.isDarkTheme.collectAsState()
    var zoom by remember { mutableFloatStateOf(1f) }
    var pdfViewReference by remember { mutableStateOf<PDFView?>(null) }

    LaunchedEffect(pdfViewReference, currentBookUri, isDark) {
        Log.d("DEBUG_PDF", "[ReaderScreen.LaunchedEffect] Effect has been launched.")
        val view = pdfViewReference
        if (view == null) {
            Log.w("DEBUG_PDF", "[ReaderScreen.LaunchedEffect] PDFView is null. Aborting.")
            return@LaunchedEffect
        }

        try {
            Log.d("DEBUG_PDF", "[ReaderScreen.LaunchedEffect] Opening InputStream for URI: $currentBookUri")
            val inputStream: InputStream? = context.contentResolver.openInputStream(currentBookUri)
            if (inputStream == null) {
                Log.e("DEBUG_PDF", "[ReaderScreen.LaunchedEffect] FATAL: InputStream is null!")
                return@LaunchedEffect
            }

            Log.d("DEBUG_PDF", "[ReaderScreen.LaunchedEffect] InputStream opened. Loading into PDFView.")
            view.recycle()
            view.fromStream(inputStream)
                .enableSwipe(true)
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)
                .nightMode(isDark)
                .onLoad { nbPages -> Log.d("DEBUG_PDF", "[PDFView.onLoad] SUCCESS! Pages loaded: $nbPages") }
                .onError { throwable -> Log.e("DEBUG_PDF", "[PDFView.onError] FAILED to load PDF: ${throwable.message}", throwable) }
                .load()

        } catch (e: Exception) {
            Log.e("DEBUG_PDF", "[ReaderScreen.LaunchedEffect] EXCEPTION while opening or loading PDF", e)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = currentBookTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { if (zoom > 0.5f) zoom -= 0.2f }) { Icon(Icons.Default.ZoomOut, "Уменьшить") }
                    IconButton(onClick = { if (zoom < 3f) zoom += 0.2f }) { Icon(Icons.Default.ZoomIn, "Увеличить") }
                    IconButton(onClick = { themeViewModel.toggleTheme(!isDark) }) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.WbSunny else Icons.Default.DarkMode,
                            contentDescription = "Сменить тему"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    Log.d("DEBUG_PDF", "[ReaderScreen.AndroidView] Factory called. Creating PDFView.")
                    PDFView(context, null).apply {
                        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        pdfViewReference = this
                    }
                },
                update = { view ->
                    if (view.zoom != zoom) {
                        Log.d("DEBUG_PDF", "[ReaderScreen.AndroidView] Update called for zoom.")
                        view.zoomTo(zoom)
                    }
                }
            )
        }
    }
}
