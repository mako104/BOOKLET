package com.example.compot.ui.theme.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.compot.data.BookEntity
import com.example.compot.viewmodule.BookViewModel
import com.example.compot.viewmodule.ThemeViewModel
import com.github.barteksc.pdfviewer.PDFView

enum class ReaderMode {
    PDF, TEXT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookViewModel: BookViewModel,
    themeViewModel: ThemeViewModel,
    onNavigateUp: () -> Unit,
    bookId: Int
) {
    LaunchedEffect(key1 = bookId) {
        bookViewModel.loadBookById(bookId)
    }

    val book by bookViewModel.selectedBook.collectAsState()
    val isDark by themeViewModel.isDarkTheme.collectAsState()
    val extractedText by bookViewModel.extractedText.collectAsState()
    var readerMode by remember { mutableStateOf(ReaderMode.PDF) }
    var fontSize by remember { mutableStateOf(16.sp) }
    var currentPage by remember { mutableIntStateOf(0) }
    val textScrollState = rememberLazyListState()
    var isHorizontalMode by remember { mutableStateOf(false) }

    val currentBook = book
    if (currentBook == null || currentBook.id != bookId) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LaunchedEffect(currentBook) {
        readerMode = try {
            ReaderMode.valueOf(currentBook.lastReadMode)
        } catch (e: IllegalArgumentException) {
            ReaderMode.PDF
        }
        currentPage = currentBook.lastReadPage
        isHorizontalMode = currentBook.isHorizontal
    }

    DisposableEffect(bookId, readerMode, isHorizontalMode) {
        onDispose {
            if (readerMode == ReaderMode.PDF) {
                bookViewModel.updateLastReadPage(bookId, currentPage)
                bookViewModel.updateHorizontalMode(bookId, isHorizontalMode)
            } else {
                if (!isHorizontalMode) {
                    bookViewModel.updateReaderState(
                        bookId = bookId,
                        mode = readerMode,
                        scrollOffset = textScrollState.firstVisibleItemScrollOffset
                    )
                }
                bookViewModel.updateHorizontalMode(bookId, isHorizontalMode)
            }
        }
    }

    val currentBookTitle = currentBook.name
    var pdfViewReference by remember { mutableStateOf<PDFView?>(null) }

    LaunchedEffect(isHorizontalMode) {
        if (readerMode == ReaderMode.TEXT) {
            if (isHorizontalMode) {
                 bookViewModel.updateReaderState(
                    bookId = bookId,
                    mode = readerMode,
                    scrollOffset = textScrollState.firstVisibleItemScrollOffset
                )
            } else {
                 bookViewModel.updateLastReadPage(bookId, currentPage)

                 val lastScrollOffset = currentBook.lastTextScrollOffset
                textScrollState.scrollToItem(0, lastScrollOffset)
            }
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
                    IconButton(onClick = {
                        readerMode = if (readerMode == ReaderMode.PDF) {
                            bookViewModel.extractTextFromBook(currentBook)
                            ReaderMode.TEXT
                        } else {
                            ReaderMode.PDF
                        }
                    }) {
                        Icon(
                            imageVector = if (readerMode == ReaderMode.PDF) Icons.Default.TextFields else Icons.Default.PictureAsPdf,
                            contentDescription = "Сменить режим чтения"
                        )
                    }
                    if (readerMode == ReaderMode.PDF) {
                        IconButton(onClick = { pdfViewReference?.zoomWithAnimation(pdfViewReference!!.zoom - 0.5f) }) { Icon(Icons.Default.ZoomOut, null) }
                        IconButton(onClick = { pdfViewReference?.zoomWithAnimation(pdfViewReference!!.zoom + 0.5f) }) { Icon(Icons.Default.ZoomIn, null) }
                    } else {
                        IconButton(onClick = { fontSize *= 0.9f }) { Icon(Icons.Default.TextDecrease, null) }
                        IconButton(onClick = { fontSize *= 1.1f }) { Icon(Icons.Default.TextIncrease, null) }
                    }

                    IconButton(onClick = { isHorizontalMode = !isHorizontalMode }) {
                        Icon(
                            imageVector = if (isHorizontalMode) Icons.Default.SwapVert else Icons.Default.SwapHoriz,
                            contentDescription = "Сменить режим прокрутки"
                        )
                    }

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
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (readerMode) {
                ReaderMode.PDF -> {
                    PdfReaderView(
                        book = currentBook,
                        isDark = isDark,
                        isHorizontal = isHorizontalMode,
                        bookViewModel = bookViewModel,
                        onPdfViewReady = { pdfViewReference = it },
                        onPageChanged = { currentPage = it }
                    )
                }
                ReaderMode.TEXT -> {
                    LaunchedEffect(currentBook, readerMode) {
                        if (extractedText == null) {
                            bookViewModel.extractTextFromBook(currentBook)
                        }
                    }

                    if (extractedText == null) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else {
                        if (isHorizontalMode) {
                            PaginatedTextReader(
                                text = extractedText!!,
                                fontSize = fontSize,
                                currentPage = currentPage,
                                onPageChange = { page -> currentPage = page }
                            )
                            DisposableEffect(bookId, readerMode, isHorizontalMode, currentPage) {
                                onDispose {
                                    if (readerMode == ReaderMode.TEXT && isHorizontalMode) {
                                        bookViewModel.updateLastReadPage(bookId, currentPage)
                                        bookViewModel.updateHorizontalMode(bookId, isHorizontalMode)
                                    }
                                }
                            }
                        } else {
                            LaunchedEffect(Unit) {
                                textScrollState.scrollToItem(0, currentBook.lastTextScrollOffset)
                                Log.d("ReaderScroll", "Прокрутка к позиции: ${currentBook.lastTextScrollOffset}")
                            }

                            TextReaderView(
                                text = extractedText!!,
                                fontSize = fontSize,
                                scrollState = textScrollState
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfReaderView(
    book: BookEntity,
    isDark: Boolean,
    isHorizontal: Boolean,
    bookViewModel: BookViewModel,
    onPdfViewReady: (PDFView) -> Unit,
    onPageChanged: (Int) -> Unit
) {
    val currentBookUri = remember(book) { bookViewModel.getUriForReading(book) }
    val viewTag = "${book.id}-${if (isHorizontal) "H" else "V"}"

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            PDFView(context, null).apply { onPdfViewReady(this) }
        },
        update = { view ->
            if (view.tag != viewTag) {
                Log.d("DEBUG_PDF", "Перезагрузка PDF. Новый тег: $viewTag")
                view.tag = viewTag
                view.fromUri(currentBookUri)
                    .enableSwipe(true)
                    .swipeHorizontal(isHorizontal)
                    .pageSnap(isHorizontal)
                    .enableDoubletap(true)
                    .defaultPage(book.lastReadPage)
                    .nightMode(isDark)
                    .onPageChange { page, _ -> onPageChanged(page) }
                    .onLoad { Log.d("DEBUG_PDF", "PDF для книги ${book.name} успешно загружен.") }
                    .onError { throwable -> Log.e("DEBUG_PDF", "Ошибка загрузки PDF", throwable) }
                    .load()
            } else {
                view.setNightMode(isDark)
            }
        }
    )
}

@Composable
private fun TextReaderView(
    text: String,
    fontSize: TextUnit,
    scrollState: androidx.compose.foundation.lazy.LazyListState
) {
    SelectionContainer {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            state = scrollState
        ) {
            item {
                Text(
                    text = text,
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.5
                )
            }
        }
    }
}
@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PaginatedTextReader(
    text: String,
    fontSize: TextUnit,
    currentPage: Int,
    onPageChange: (Int) -> Unit
) {
    val textMeasurer = rememberTextMeasurer()
    val pages = remember { mutableStateListOf<String>() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val style = TextStyle(fontSize = fontSize, lineHeight = fontSize * 1.5)
        val maxLinesPerPage = maxHeight.value / (fontSize.value * 1.5)

        LaunchedEffect(text, fontSize, maxLinesPerPage) {
            if (text.isEmpty()) return@LaunchedEffect
            pages.clear()

            val words = text.split(" ")
            var currentPageText = ""
            var lineCount = 0

            for (word in words) {
                val testText = if (currentPageText.isEmpty()) word else "$currentPageText $word"
                val result = textMeasurer.measure(text = testText, style = style)
                lineCount = result.lineCount

                if (lineCount > maxLinesPerPage) {
                    pages.add(currentPageText)
                    currentPageText = word
                } else {
                    currentPageText = testText
                }
            }

            if (currentPageText.isNotEmpty()) pages.add(currentPageText)
        }

        if (pages.isNotEmpty()) {
            val pagerState = rememberPagerState(
                initialPage = currentPage,
                pageCount = { pages.size }
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    SelectionContainer {
                        Text(
                            text = pages[pageIndex],
                            style = style
                        )
                    }
                }
            }
            LaunchedEffect(pagerState.currentPage) {
                onPageChange(pagerState.currentPage)
            }
        } else {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
    }
}

