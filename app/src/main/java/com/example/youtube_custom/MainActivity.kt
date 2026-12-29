package com.example.youtube_custom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.youtube_custom.ui.components.YouTubeBottomBar
import com.example.youtube_custom.ui.navigation.Screen
import com.example.youtube_custom.ui.navigation.bottomNavItems
import com.example.youtube_custom.ui.screens.HomeScreen
import com.example.youtube_custom.ui.screens.LibraryScreen
import com.example.youtube_custom.ui.screens.ProfileScreen
import com.example.youtube_custom.ui.screens.SearchScreen
import com.example.youtube_custom.ui.screens.ShortsScreen
import com.example.youtube_custom.ui.screens.SubscriptionScreen
import com.example.youtube_custom.ui.screens.VideoDetailScreen
import com.example.youtube_custom.ui.theme.YouTubeCustomTheme
import com.example.youtube_custom.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YouTubeCustomApp()
        }
    }
}

@Composable
fun YouTubeCustomApp(mainViewModel: MainViewModel = viewModel()) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    YouTubeCustomTheme(darkTheme = uiState.isDarkMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    YouTubeBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            uiState = uiState,
                            onCategorySelected = mainViewModel::selectCategory,
                            onVideoClick = { videoId ->
                                navController.navigate(Screen.VideoDetail.createRoute(videoId))
                            },
                            onSearchClick = { navController.navigate(Screen.Search.route) },
                            onProfileClick = { navController.navigate(Screen.Profile.route) },
                            onToggleSave = { mainViewModel.toggleSaved(it) },
                            onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                            onShowMessage = showMessage
                        )
                    }

                    composable(Screen.Search.route) {
                        SearchScreen(
                            uiState = uiState,
                            onBackClick = { navController.popBackStack() },
                            onQueryChange = mainViewModel::updateSearchQuery,
                            onCommitSearch = mainViewModel::commitSearchKeyword,
                            onCategorySelected = mainViewModel::selectSearchCategory,
                            onRemoveHistory = mainViewModel::removeSearchHistoryItem,
                            onClearHistory = mainViewModel::clearSearchHistory,
                            onVideoClick = { videoId ->
                                navController.navigate(Screen.VideoDetail.createRoute(videoId))
                            }
                        )
                    }

                    composable(Screen.Shorts.route) {
                        ShortsScreen(
                            uiState = uiState,
                            onQueryChange = mainViewModel::updateShortsQuery,
                            onToggleLike = mainViewModel::toggleLike,
                            onToggleSubscribe = mainViewModel::toggleSubscription,
                            onAddComment = mainViewModel::addComment,
                            onShowMessage = showMessage
                        )
                    }

                    composable(Screen.Subscriptions.route) {
                        SubscriptionScreen(
                            uiState = uiState,
                            onVideoClick = { videoId ->
                                navController.navigate(Screen.VideoDetail.createRoute(videoId))
                            },
                            onUnsubscribe = { mainViewModel.toggleSubscription(it) },
                            onExploreHome = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onShowMessage = showMessage
                        )
                    }

                    composable(Screen.Library.route) {
                        LibraryScreen(
                            uiState = uiState,
                            onVideoClick = { videoId ->
                                navController.navigate(Screen.VideoDetail.createRoute(videoId))
                            },
                            onRemoveFavorite = { mainViewModel.toggleFavorite(it) },
                            onRemoveSaved = { mainViewModel.toggleSaved(it) },
                            onRemoveHistoryItem = mainViewModel::removeFromWatchHistory,
                            onClearWatchHistory = mainViewModel::clearWatchHistory,
                            onShowMessage = showMessage
                        )
                    }

                    composable(Screen.Profile.route) {
                        ProfileScreen(
                            uiState = uiState,
                            onBackClick = { navController.popBackStack() },
                            onUpdateProfile = mainViewModel::updateUserProfile,
                            onToggleDarkMode = mainViewModel::setDarkMode,
                            onToggleNotifications = mainViewModel::setNotificationsEnabled,
                            onShowMessage = showMessage
                        )
                    }

                    composable(
                        route = Screen.VideoDetail.route,
                        arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val videoId = backStackEntry.arguments?.getString("videoId").orEmpty()
                        VideoDetailScreen(
                            videoId = videoId,
                            uiState = uiState,
                            onBackClick = { navController.popBackStack() },
                            onVideoClick = { nextVideoId ->
                                navController.navigate(Screen.VideoDetail.createRoute(nextVideoId))
                            },
                            onRecordWatch = mainViewModel::recordVideoWatch,
                            onToggleLike = mainViewModel::toggleLike,
                            onToggleDislike = mainViewModel::toggleDislike,
                            onToggleSave = mainViewModel::toggleSaved,
                            onToggleFavorite = mainViewModel::toggleFavorite,
                            onToggleSubscribe = mainViewModel::toggleSubscription,
                            onAddComment = mainViewModel::addComment,
                            onShowMessage = showMessage
                        )
                    }
                }
            }
        }
    }
}
