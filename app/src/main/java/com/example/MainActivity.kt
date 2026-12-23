package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.DrawingMode
import com.example.ui.screens.FreeDrawCanvasScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyArtworkScreen
import com.example.ui.screens.ProfilePickerScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TapFillCanvasScreen
import com.example.ui.theme.TinyCrayonClubTheme
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CanvasViewModel

object Routes {
    const val SPLASH = "splash"
    const val PROFILES = "profiles"
    const val HOME = "home"
    const val GALLERY = "gallery"
    const val MY_ARTWORK = "my_artwork"
    const val TAP_FILL = "tap_fill/{pageId}?artworkId={artworkId}"
    const val FREE_DRAW = "free_draw?artworkId={artworkId}"

    fun tapFill(pageId: String, artworkId: String? = null): String {
        val encodedArt = artworkId?.let { Uri.encode(it) } ?: ""
        return "tap_fill/${Uri.encode(pageId)}?artworkId=$encodedArt"
    }

    fun freeDraw(artworkId: String? = null): String {
        val encodedArt = artworkId?.let { Uri.encode(it) } ?: ""
        return "free_draw?artworkId=$encodedArt"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TinyCrayonApp

        setContent {
            TinyCrayonClubTheme {
                val navController = rememberNavController()
                val appViewModel: AppViewModel = viewModel(
                    factory = AppViewModel.factory(app.repository, app.soundManager)
                )

                val profiles by appViewModel.profiles.collectAsStateWithLifecycle()
                val activeProfile by appViewModel.activeProfile.collectAsStateWithLifecycle()
                val settings by appViewModel.settings.collectAsStateWithLifecycle()
                val savedArtworks by appViewModel.savedArtworks.collectAsStateWithLifecycle()
                val latestFillByPageId by appViewModel.latestFillByPageId.collectAsStateWithLifecycle()
                val selectedCategory by appViewModel.selectedCategory.collectAsStateWithLifecycle()

                NavHost(
                    navController = navController,
                    startDestination = Routes.SPLASH
                ) {
                    composable(Routes.SPLASH) {
                        SplashScreen(
                            onPlayClick = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.PROFILES) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Routes.PROFILES) {
                        val canGoBack = navController.previousBackStackEntry != null
                        ProfilePickerScreen(
                            profiles = profiles,
                            activeProfileId = activeProfile?.id,
                            canGoBack = canGoBack,
                            onBack = { navController.popBackStack() },
                            onSelectProfile = { profile ->
                                appViewModel.selectProfile(profile.id)
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.PROFILES) { inclusive = true }
                                }
                            },
                            onCreateProfile = { name, colorArgb, iconIndex ->
                                appViewModel.createProfile(name, colorArgb, iconIndex)
                            },
                            onDeleteProfile = { id -> appViewModel.deleteProfile(id) }
                        )
                    }

                    composable(Routes.HOME) {
                        HomeScreen(
                            activeProfile = activeProfile,
                            soundEnabled = settings.soundEnabled,
                            savedCount = savedArtworks.size,
                            onSwitchProfile = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.PROFILES)
                            },
                            onToggleSound = { appViewModel.toggleSound() },
                            onOpenTapFill = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.GALLERY)
                            },
                            onOpenFreeDraw = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.freeDraw())
                            },
                            onOpenMyArtwork = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.MY_ARTWORK)
                            }
                        )
                    }

                    composable(Routes.GALLERY) {
                        GalleryScreen(
                            selectedCategory = selectedCategory,
                            latestFillByPageId = latestFillByPageId,
                            onSelectCategory = { appViewModel.selectCategory(it) },
                            onSelectPage = { pageId, existingArtworkId ->
                                app.soundManager.playTap()
                                navController.navigate(Routes.tapFill(pageId, existingArtworkId))
                            },
                            onBack = {
                                app.soundManager.playTap()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = Routes.TAP_FILL,
                        arguments = listOf(
                            navArgument("pageId") { type = NavType.StringType },
                            navArgument("artworkId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = ""
                            }
                        )
                    ) { backStackEntry ->
                        val pageId = backStackEntry.arguments?.getString("pageId") ?: "happy_cat"
                        val artworkId = backStackEntry.arguments?.getString("artworkId")?.takeIf { it.isNotBlank() }
                        val canvasViewModel: CanvasViewModel = viewModel(
                            factory = CanvasViewModel.factory(app.repository, app.soundManager)
                        )
                        TapFillCanvasScreen(
                            profileId = activeProfile?.id ?: 1L,
                            pageId = pageId,
                            artworkId = artworkId,
                            viewModel = canvasViewModel,
                            onBack = {
                                app.soundManager.playTap()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = Routes.FREE_DRAW,
                        arguments = listOf(
                            navArgument("artworkId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = ""
                            }
                        )
                    ) { backStackEntry ->
                        val artworkId = backStackEntry.arguments?.getString("artworkId")?.takeIf { it.isNotBlank() }
                        val canvasViewModel: CanvasViewModel = viewModel(
                            factory = CanvasViewModel.factory(app.repository, app.soundManager)
                        )
                        FreeDrawCanvasScreen(
                            profileId = activeProfile?.id ?: 1L,
                            artworkId = artworkId,
                            viewModel = canvasViewModel,
                            onBack = {
                                app.soundManager.playTap()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.MY_ARTWORK) {
                        MyArtworkScreen(
                            artworks = savedArtworks,
                            onBack = {
                                app.soundManager.playTap()
                                navController.popBackStack()
                            },
                            onOpenArtwork = { art ->
                                app.soundManager.playTap()
                                if (art.mode == DrawingMode.TAP_FILL.id && art.pageId != null) {
                                    navController.navigate(Routes.tapFill(art.pageId, art.id))
                                } else {
                                    navController.navigate(Routes.freeDraw(art.id))
                                }
                            },
                            onDeleteArtwork = { id -> appViewModel.deleteArtwork(id) },
                            onStartTapFill = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.GALLERY)
                            },
                            onStartFreeDraw = {
                                app.soundManager.playTap()
                                navController.navigate(Routes.freeDraw())
                            }
                        )
                    }
                }
            }
        }
    }
}
