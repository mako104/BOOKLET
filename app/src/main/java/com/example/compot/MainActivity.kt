package com.example.compot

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
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.compot.data.AppDatabase
import com.example.compot.data.UserRepository
import com.example.compot.data.UserRepositoryFirebase
import com.example.compot.ui.theme.CompotTheme
import com.example.compot.ui.screens.LoginScreen
import com.example.compot.ui.screens.RegisterScreen
import com.example.compot.ui.theme.screens.*
import com.example.compot.viewmodel.AuthViewModel
import com.example.compot.viewmodule.AuthViewModelFactory
import com.example.compot.viewmodule.BookViewModel
import com.example.compot.viewmodule.BookViewModelFactory
import com.example.compot.viewmodule.ThemeViewModel
import com.example.compot.viewmodule.ThemeViewModelFactory
import com.example.compot.viewmodule.ProfileViewModel
import com.example.compot.viewmodule.ProfileViewModelFactory
import com.google.firebase.auth.FirebaseAuth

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
                val auth = FirebaseAuth.getInstance()
                val firestoreRepository = UserRepositoryFirebase()

                // Инициализация базы данных и репозиториев
                val database = AppDatabase.getDatabase(this)
                val userRepository = UserRepository(database.userDao(), this)
                val bookDao = database.bookDao()
// ✅ 3. Создайте AuthViewModel один раз здесь, используя созданную выше Factory
                val authViewModelFactory = AuthViewModelFactory(
                    auth = auth,
                    firestoreRepository = firestoreRepository,
                    localRepository = userRepository
                )
                // Использование `val` здесь гарантирует, что ViewModel будет создана и сохранена
                val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)

                // Определяем стартовый экран: если не авторизован - Login, иначе - Home
                val startDestination = if (auth.currentUser == null) "auth" else "home"

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Экраны, где нижняя панель навигации не показывается
                val routesWithoutBottomBar = setOf(
                    "login",
                    "register",
                    "book_detail/{bookId}",
                    "reader/{bookId}",
                    "edit_profile"
                )
                val bottomBarVisible = currentRoute !in routesWithoutBottomBar

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (bottomBarVisible) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = {
                                        navController.navigate("home") {
                                            popUpTo("home") { inclusive = true }
                                        }
                                    },
                                    label = { Text("Каталог") },
                                    icon = { Icon(Icons.Default.Home, contentDescription = null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "favorites",
                                    onClick = { navController.navigate("favorites") },
                                    label = { Text("Моё") },
                                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "search",
                                    onClick = { navController.navigate("search") },
                                    label = { Text("Поиск") },
                                    icon = { Icon(Icons.Default.Search, contentDescription = null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "book",
                                    onClick = { navController.navigate("book") },
                                    label = { Text("Книги") },
                                    icon = { Icon(Icons.Default.Book, contentDescription = null) }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "profile",
                                    onClick = { navController.navigate("profile") },
                                    label = { Text("Профиль") },
                                    icon = { Icon(Icons.Default.Person, contentDescription = null) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // ===================================
                        // АВТОРИЗАЦИЯ
                        // ===================================

                        navigation(startDestination = "login", route = "auth") {
                            composable("login") {
                                // ✅ Просто передаем созданную ViewModel
                                LoginScreen(
                                    navController = navController,
                                    authViewModel = authViewModel // <-- ИСПОЛЬЗУЕМ СУЩЕСТВУЮЩУЮ VM
                                )
                            }

                            composable("register") {
                                // ✅ Просто передаем созданную ViewModel
                                RegisterScreen(
                                    navController = navController,
                                    authViewModel = authViewModel // <-- ИСПОЛЬЗУЕМ СУЩЕСТВУЮЩУЮ VM
                                )
                            }
                        }                        // ===================================
                        // ОСНОВНЫЕ ЭКРАНЫ
                        // ===================================

                        composable("home") {
                            val bookViewModel: BookViewModel = viewModel(
                                factory = BookViewModelFactory(application)
                            )
                            HomeScreen(
                                viewModel = bookViewModel,
                                navController = navController
                            )
                        }

                        composable("favorites") {
                            val bookViewModel: BookViewModel = viewModel(
                                factory = BookViewModelFactory(application)
                            )
                            FavoritesScreen(
                                viewModel = bookViewModel,
                                navController = navController
                            )
                        }

                        composable("search") {
                            val bookViewModel: BookViewModel = viewModel(
                                factory = BookViewModelFactory(application)
                            )
                            SearchScreen(
                                viewModel = bookViewModel,
                                navController = navController
                            )
                        }

                        composable("book") {
                            val bookViewModel: BookViewModel = viewModel(
                                factory = BookViewModelFactory(application)
                            )
                            BookScreen(
                                viewModel = bookViewModel,
                                navController = navController
                            )
                        }

                        // ===================================
                        // ПРОФИЛЬ
                        // ===================================

                        composable("profile") {
                            val uid = auth.currentUser?.uid ?: ""
                            val profileViewModel: ProfileViewModel = viewModel(
                                factory = ProfileViewModelFactory(
                                    firestoreRepository = firestoreRepository,
                                    userRepository = userRepository,
                                    bookDao = bookDao,
                                    context = applicationContext,
                                    auth = auth
                                )
                            )
                            ProfileScreen(
                                profileViewModel = profileViewModel,
                                themeViewModel = themeViewModel,
                                navController = navController
                            )
                        }

                        composable("edit_profile") {
                            val uid = auth.currentUser?.uid ?: ""
                            val profileViewModel: ProfileViewModel = viewModel(
                                factory = ProfileViewModelFactory(
                                    firestoreRepository = firestoreRepository,
                                    userRepository = userRepository,
                                    bookDao = bookDao,
                                    context = applicationContext,
                                    auth = auth
                                )
                            )
                            EditProfileScreen(
                                navController = navController,
                                profileViewModel = profileViewModel
                            )
                        }

                        // ===================================
                        // ДЕТАЛИ КНИГИ И ЧТЕНИЕ
                        // ===================================

                        composable(
                            route = "book_detail/{bookId}",
                            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val bookViewModel: BookViewModel = viewModel(
                                factory = BookViewModelFactory(application)
                            )
                            val bookId = backStackEntry.arguments?.getInt("bookId")
                            if (bookId != null) {
                                BookDetailScreen(
                                    viewModel = bookViewModel,
                                    bookId = bookId,
                                    onNavigateUp = { navController.navigateUp() },
                                    onReadClick = { book ->
                                         navController.navigate("reader/$bookId")
                                    }
                                )
                            }
                        }
                        composable(
                        route = "reader/{bookId}",
                        arguments = listOf(navArgument("bookId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val bookViewModel: BookViewModel = viewModel(
                                factory = BookViewModelFactory(application)
                            )
                        val bookId = backStackEntry.arguments?.getInt("bookId")
                        if (bookId != null) {
                            ReaderScreen(
                                bookViewModel = bookViewModel,
                                themeViewModel = themeViewModel,
                                bookId = bookId, // Передаем ID в экран
                                onNavigateUp = { navController.navigateUp() }
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}