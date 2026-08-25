package com.culturaraiz.mobile.ui

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.culturaraiz.mobile.presentation.CulturaRaizViewModel
import com.culturaraiz.mobile.ui.screens.ContentDetailScreen
import com.culturaraiz.mobile.ui.screens.ContentListScreen
import com.culturaraiz.mobile.ui.screens.CreateContentScreen
import com.culturaraiz.mobile.ui.screens.HomeScreen

@Composable
fun CulturaRaizApp(
    viewModel: CulturaRaizViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    CulturaRaizTheme {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    HomeScreen(
                        contentPadding = padding,
                        uiState = uiState,
                        onExplore = { navController.navigate("explore") },
                        onCreate = { navController.navigate("create") },
                        onOpenContent = { id -> navController.navigate("detail/$id") }
                    )
                }

                composable("explore") {
                    ContentListScreen(
                        contentPadding = padding,
                        contents = uiState.contents,
                        onBack = { navController.popBackStack() },
                        onCreate = { navController.navigate("create") },
                        onOpenContent = { id -> navController.navigate("detail/$id") }
                    )
                }

                composable("create") {
                    CreateContentScreen(
                        contentPadding = padding,
                        isLoading = uiState.isLoading,
                        onBack = { navController.popBackStack() },
                        onSave = { title, description, category, imageUri, videoUri ->
                            viewModel.createContent(
                                title = title,
                                description = description,
                                category = category,
                                imageUri = imageUri,
                                videoUri = videoUri,
                                onSuccess = {
                                    navController.navigate("explore") {
                                        popUpTo("create") { inclusive = true }
                                    }
                                }
                            )
                        }
                    )
                }

                composable(
                    route = "detail/{contentId}",
                    arguments = listOf(
                        navArgument("contentId") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("contentId")
                    val content = uiState.contents.firstOrNull { it.id == id }

                    if (content != null) {
                        ContentDetailScreen(
                            contentPadding = padding,
                            content = content,
                            tvConnected = uiState.tvConnected,
                            isActiveContent = uiState.activeContentId == content.id,
                            playbackState = uiState.playbackState,
                            onBack = { navController.popBackStack() },
                            onShowOnTv = { viewModel.sendContentToTv(content) },
                            onCommand = viewModel::sendPlaybackCommand
                        )
                    }
                }
            }
        }
    }
}
