package com.example.compot

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.compot.ui.theme.CompotTheme
import com.example.compot.ui.theme.screens.ProfileScreen
import com.example.compot.ui.theme.screens.BookDetailScreen
import com.example.compot.ui.theme.screens.BookScreen
import com.example.compot.ui.theme.screens.FavoritesScreen
import com.example.compot.ui.theme.screens.HomeScreen
import com.example.compot.ui.theme.screens.ReaderScreen
import com.example.compot.ui.theme.screens.SearchScreen
import com.example.compot.viewmodule.BookViewModel
import com.example.compot.viewmodule.BookViewModelFactory
import com.example.compot.viewmodule.ThemeViewModel
import com.example.compot.viewmodule.ThemeViewModelFactory
import java.net.URLEncoder
import java.nio.charset.StandardCharsets


class MainActivity : ComponentActivity() {

    private val themeViewModel by viewModels<ThemeViewModel> {
        ThemeViewModelFactory(applicationContext)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsState()
            CompotTheme(darkTheme = isDarkTheme) {

                val navController = rememberNavController()
                val bookViewModel: BookViewModel = viewModel(
                    factory = BookViewModelFactory(application)
                )
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val routesWithoutBottomBar = setOf("book_detail/{bookId}", "reader")
                val bottomBarVisible = currentRoute !in routesWithoutBottomBar
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (bottomBarVisible) {
                            NavigationBar {
                                // 2. УЛУЧШЕНО: Теперь активный элемент подсвечивается
                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = { navController.navigate("home") },
                                    label = { Text("Каталог") },
                                    icon = { Icon(Icons.Default.Home, null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "favorites",
                                    onClick = { navController.navigate("favorites") },
                                    label = { Text("Моё") },
                                    icon = { Icon(Icons.Default.Favorite, null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "search",
                                    onClick = { navController.navigate("search") },
                                    label = { Text("Поиск") },
                                    icon = { Icon(Icons.Default.Search, null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "book",
                                    onClick = { navController.navigate("book") },
                                    label = { Text("Книги") },
                                    icon = { Icon(Icons.Default.Book, null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "profile",
                                    onClick = { navController.navigate("profile") },
                                    label = { Text("Профиль") },
                                    icon = { Icon(Icons.Default.Person, null) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(viewModel = bookViewModel, navController = navController)
                        }
                        composable("favorites") {
                            FavoritesScreen(viewModel = bookViewModel, navController = navController)
                        }
                        composable("search") {
                             SearchScreen(viewModel = bookViewModel, navController = navController)
                        }
                        composable("book") {
                             BookScreen(viewModel = bookViewModel, navController = navController)
                        }
                        composable("profile") {
                            ProfileScreen(viewModel = themeViewModel, navController = navController)
                        }
                        composable(
                            route = "book_detail/{bookId}",
                            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val bookId = backStackEntry.arguments?.getInt("bookId")
                            if (bookId != null) {
                                BookDetailScreen(
                                    viewModel = bookViewModel,
                                    bookId = bookId,
                                    onNavigateUp = { navController.navigateUp() },
                                    onReadClick = { book ->
                                        bookViewModel.selectBookForReading(book)
                                        navController.navigate("reader")
                                    }
                                )
                            }
                        }
                        composable(
                            route = "reader"
                        ) { ReaderScreen(
                                    bookViewModel = bookViewModel,
                                    themeViewModel = themeViewModel,
                                    onNavigateUp = { navController.navigateUp() }
                                )
                            }
                        }
                    }
                        }
                    }
                }
            }



