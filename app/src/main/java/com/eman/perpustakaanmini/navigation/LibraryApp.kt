
package com.eman.perpustakaanmini.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eman.perpustakaanmini.data.BookRepository
import com.eman.perpustakaanmini.data.local.LibraryDatabase
import com.eman.perpustakaanmini.data.remote.RemoteCatalogRepository
import com.eman.perpustakaanmini.notifications.LibraryNotifier
import com.eman.perpustakaanmini.ui.BookDetailScreen
import com.eman.perpustakaanmini.ui.BookFormScreen
import com.eman.perpustakaanmini.ui.BookListScreen
import com.eman.perpustakaanmini.ui.FavoritesScreen
import com.eman.perpustakaanmini.ui.HomeScreen
import com.eman.perpustakaanmini.ui.OnlineCatalogScreen
import com.eman.perpustakaanmini.ui.OnlineBookDetailScreen
import com.eman.perpustakaanmini.viewmodel.LibraryViewModel
import com.eman.perpustakaanmini.viewmodel.LibraryViewModelFactory
import com.eman.perpustakaanmini.viewmodel.OnlineCatalogViewModel
import com.eman.perpustakaanmini.viewmodel.OnlineCatalogViewModelFactory
import kotlinx.coroutines.launch

private const val HOME = "home"
private const val CATALOG = "catalog"
private const val FAVORITES = "favorites"
private const val DETAIL = "detail/{bookId}"
private const val FORM = "form?bookId={bookId}"

private const val ONLINE = "online"
private const val ONLINE_DETAIL = "onlineDetail/{workId}"

private data class MainTab(
    val route: String,
    val label: String,
    val marker: String
)

private val mainTabs = listOf(
    MainTab(HOME, "Beranda", "B"),
    MainTab(CATALOG, "Katalog", "K"),
    MainTab(FAVORITES, "Favorit", "F"),
    MainTab(ONLINE, "Online", "O")
)

@Composable
fun LibraryApp() {

    val context = LocalContext.current
    val appContext = context.applicationContext

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val coroutineScope = rememberCoroutineScope()

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    var pendingMessage by remember {
        mutableStateOf<Pair<String, String>?>(null)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        val message = pendingMessage
        pendingMessage = null

        if (granted && message != null) {
            val success = LibraryNotifier.show(
                context,
                message.first,
                message.second
            )

            if (!success) {
                showMessage("Notifikasi tidak dapat ditampilkan. Periksa pengaturan notifikasi HP.")
            }
        } else if (!granted) {
            showMessage(
                "Izin notifikasi ditolak. Aplikasi tetap dapat digunakan."
            )
        }
    }

    fun notifyOrRequest(
        title: String,
        message: String
    ) {
        if (LibraryNotifier.hasPermission(context)) {

            val success = LibraryNotifier.show(
                context,
                title,
                message
            )

            if (!success) {
                showMessage(
                    "Notifikasi tidak aktif. Periksa pengaturan notifikasi HP."
                )
            }

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            pendingMessage = title to message

            permissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    // Repository untuk database Room Modul 5
    val repository = remember(appContext) {
        BookRepository(
            LibraryDatabase.getInstance(appContext).bookDao()
        )
    }

    val vm: LibraryViewModel = viewModel(
        factory = LibraryViewModelFactory(repository)
    )

    val state by vm.uiState.collectAsStateWithLifecycle()

    // Repository untuk Open Library Modul 6
    val remoteRepository = remember {
        RemoteCatalogRepository.create()
    }

    val onlineFactory = remember(remoteRepository) {
        OnlineCatalogViewModelFactory(remoteRepository)
    }

    val onlineVm: OnlineCatalogViewModel = viewModel(
        factory = onlineFactory
    )

    val onlineState by onlineVm.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    MaterialTheme {

        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState
                )
            },
            bottomBar = {
                if (mainTabs.any { it.route == currentRoute }) {
                    NavigationBar {
                        mainTabs.forEach { tab ->

                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = {
                                    navigateTab(tab.route)
                                },
                                icon = {
                                    Text(tab.marker)
                                },
                                label = {
                                    Text(tab.label)
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->

            NavHost(
                navController = navController,
                startDestination = HOME,
                modifier = Modifier.padding(innerPadding)
            ) {

                // BERANDA
                composable(HOME) {
                    HomeScreen(
                        totalBooks = state.books.size,
                        totalFavorites = state.favoriteBooks.size,

                        onOpenCatalog = {
                            navigateTab(CATALOG)
                        },

                        onAddBook = {
                            navController.navigate("form")
                        },

                        onSeedDemo = vm::loadDemoBooks,

                        onTestNotification = {
                            notifyOrRequest(
                                "Demo Perpustakaan",
                                "Notifikasi lokal sudah aktif"
                            )

                            showMessage(
                                "Perintah notifikasi diproses"
                            )
                        }
                    )
                }

                // KATALOG LOKAL ROOM
                composable(CATALOG) {
                    BookListScreen(
                        books = state.visibleBooks,
                        searchQuery = state.searchQuery,
                        favoriteIds = state.favoriteIds,
                        onQueryChange = vm::updateSearchQuery,

                        onBookClick = {
                            navController.navigate("detail/$it")
                        },

                        onToggleFavorite = vm::toggleFavorite,

                        onAddBook = {
                            navController.navigate("form")
                        }
                    )
                }

                // FAVORIT
                composable(FAVORITES) {
                    FavoritesScreen(
                        favoriteBooks = state.favoriteBooks,

                        onBookClick = {
                            navController.navigate("detail/$it")
                        },

                        onRemoveFavorite = vm::toggleFavorite
                    )
                }

                // DETAIL BUKU LOKAL
                composable(
                    DETAIL,
                    arguments = listOf(
                        navArgument("bookId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val bookId = entry.arguments?.getString("bookId")

                    val book = state.books.firstOrNull {
                        it.id == bookId
                    }

                    BookDetailScreen(
                        book = book,

                        isFavorite = book != null &&
                                book.id in state.favoriteIds,

                        onBack = {
                            navController.popBackStack()
                        },

                        onEdit = {
                            navController.navigate("form?bookId=$it")
                        },

                        onDelete = { id ->
                            vm.deleteBookWithResult(
                                id = id,

                                onSuccess = {
                                    navController.popBackStack()
                                    showMessage("Buku berhasil dihapus")
                                },

                                onFailure = { error ->
                                    showMessage("Gagal menghapus buku: $error")
                                }
                            )
                        },

                        onToggleFavorite = vm::toggleFavorite
                    )
                }

                // FORM TAMBAH DAN EDIT BUKU
                composable(
                    FORM,
                    arguments = listOf(
                        navArgument("bookId") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { entry ->

                    val bookId = entry.arguments
                        ?.getString("bookId")
                        .orEmpty()

                    val selected = state.books.firstOrNull {
                        it.id == bookId
                    }

                    if (bookId.isNotEmpty() && selected == null) {

                        Text(
                            if (state.isLoading) {
                                "Memuat buku..."
                            } else {
                                "Buku tidak ditemukan"
                            }
                        )

                    } else {

                        BookFormScreen(
                            book = selected,

                            onSave = { book ->

                                val isEditing = selected != null

                                vm.saveBookWithResult(
                                    book = book,

                                    onSuccess = {
                                        navController.popBackStack()

                                        val title = if (isEditing) {
                                            "Buku Berhasil Diperbarui"
                                        } else {
                                            "Buku Berhasil Disimpan"
                                        }

                                        val snackbar = if (isEditing) {
                                            "Buku ${book.title} berhasil diperbarui"
                                        } else {
                                            "Buku ${book.title} berhasil disimpan ke Room"
                                        }

                                        showMessage(snackbar)

                                        notifyOrRequest(
                                            title,
                                            "Judul buku: ${book.title}"
                                        )
                                    },

                                    onFailure = { error ->
                                        showMessage(
                                            "Gagal menyimpan buku: $error"
                                        )
                                    }
                                )
                            },

                            onCancel = {
                                navController.popBackStack()
                            }
                        )
                    }
                }

                // KATALOG ONLINE MODUL 6
                composable(ONLINE) {

                    OnlineCatalogScreen(
                        state = onlineState,
                        onQueryChange = onlineVm::updateQuery,
                        onSearch = onlineVm::searchBooks,

                        onBookClick = { workId ->
                            navController.navigate(
                                "onlineDetail/$workId"
                            )
                        }
                    )
                }

                // DETAIL BUKU ONLINE
                composable(
                    ONLINE_DETAIL,
                    arguments = listOf(
                        navArgument("workId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val workId = entry.arguments
                        ?.getString("workId")

                    val onlineBook = onlineState.books.firstOrNull {
                        it.workId == workId
                    }

                    OnlineBookDetailScreen(
                        book = onlineBook,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
