package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.StudioTopHeader
import com.example.ui.screens.AvatarsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectorScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HyperOsScreen
import com.example.ui.screens.ImageLabScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoStudioScreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoLight
import com.example.ui.theme.LunaCardBg
import com.example.ui.theme.LunaDarkBg
import com.example.ui.theme.LunaSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

object LunaRoutes {
    const val DASHBOARD = "dashboard"
    const val IMAGE_LAB = "image_lab"
    const val VIDEO_STUDIO = "video_studio"
    const val DIRECTOR = "director"
    const val GALLERY = "gallery"
    const val AVATARS = "avatars"
    const val HYPER_OS = "hyper_os"
    const val SETTINGS = "settings"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val primaryNavItems = listOf(
    BottomNavItem(LunaRoutes.DASHBOARD, "Inicio", Icons.Outlined.Home, Icons.Rounded.Home),
    BottomNavItem(LunaRoutes.IMAGE_LAB, "Imagen", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    BottomNavItem(LunaRoutes.VIDEO_STUDIO, "Vídeo", Icons.Outlined.SmartDisplay, Icons.Rounded.SmartDisplay),
    BottomNavItem(LunaRoutes.DIRECTOR, "Director", Icons.Outlined.Movie, Icons.Rounded.Movie),
    BottomNavItem(LunaRoutes.GALLERY, "Galería", Icons.Outlined.PhotoLibrary, Icons.Rounded.PhotoLibrary)
)

@Composable
fun LunaStudioApp(viewModel: LunaStudioViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val creations by viewModel.creations.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val imageLabState by viewModel.imageLab.collectAsStateWithLifecycle()
    val videoStudioState by viewModel.videoStudio.collectAsStateWithLifecycle()
    val directorState by viewModel.director.collectAsStateWithLifecycle()
    val galleryFilter by viewModel.galleryFilter.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(LunaDarkBg)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = LunaDarkBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                StudioTopHeader(
                    hyperOsEnabled = settings.hyperOsTurboEnabled,
                    onBrandClick = { navigateTab(LunaRoutes.DASHBOARD) },
                    onHyperOsClick = {
                        viewModel.refreshTelemetry()
                        navController.navigate(LunaRoutes.HYPER_OS) { launchSingleTop = true }
                    },
                    onSettingsClick = {
                        navController.navigate(LunaRoutes.SETTINGS) { launchSingleTop = true }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = LunaSurface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        primaryNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.icon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AccentIndigoLight,
                                    selectedTextColor = AccentIndigoLight,
                                    indicatorColor = AccentIndigo.copy(alpha = 0.2f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = LunaCardBg,
                        contentColor = TextPrimary,
                        actionColor = AccentIndigoLight
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = LunaSurface) {
                        primaryNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.icon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AccentIndigoLight,
                                    selectedTextColor = AccentIndigoLight,
                                    indicatorColor = AccentIndigo.copy(alpha = 0.2f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = LunaRoutes.DASHBOARD,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(LunaRoutes.DASHBOARD) {
                            DashboardScreen(
                                recentCreations = creations,
                                onNavigateImageLab = { navigateTab(LunaRoutes.IMAGE_LAB) },
                                onNavigateVideoStudio = { navigateTab(LunaRoutes.VIDEO_STUDIO) },
                                onNavigateDirector = { navigateTab(LunaRoutes.DIRECTOR) },
                                onNavigateAvatars = {
                                    navController.navigate(LunaRoutes.AVATARS) { launchSingleTop = true }
                                },
                                onNavigateGallery = { navigateTab(LunaRoutes.GALLERY) },
                                onAvatarQuickStart = { avatar ->
                                    viewModel.useAvatarInImageLab(avatar)
                                    navigateTab(LunaRoutes.IMAGE_LAB)
                                }
                            )
                        }

                        composable(LunaRoutes.IMAGE_LAB) {
                            ImageLabScreen(
                                state = imageLabState,
                                onSelectTab = viewModel::setImageTab,
                                onPromptChange = viewModel::updateImagePrompt,
                                onEnhancePrompt = viewModel::enhanceImagePrompt,
                                onSelectAvatar = viewModel::selectImageAvatar,
                                onSelectStyle = viewModel::selectImageStyle,
                                onSelectAspect = viewModel::selectImageAspect,
                                onGenerate = { viewModel.generateImagePreview(saveIfAuto = false) },
                                onSaveToGallery = viewModel::saveCurrentImageToGallery
                            )
                        }

                        composable(LunaRoutes.VIDEO_STUDIO) {
                            VideoStudioScreen(
                                state = videoStudioState,
                                onPromptChange = viewModel::updateVideoPrompt,
                                onDialogueChange = viewModel::updateVideoDialogue,
                                onSelectAvatar = viewModel::selectVideoAvatar,
                                onSelectMotion = viewModel::selectCameraMotion,
                                onSelectVoice = viewModel::selectVoicePreset,
                                onFocalLengthChange = viewModel::setFocalLength,
                                onDurationChange = viewModel::setVideoDuration,
                                onFpsChange = viewModel::setVideoFps,
                                onTogglePreview = viewModel::toggleVideoPreview,
                                onGeneratePlan = viewModel::generateVideoPlanAndSave
                            )
                        }

                        composable(LunaRoutes.DIRECTOR) {
                            DirectorScreen(
                                state = directorState,
                                onIdeaChange = viewModel::updateDirectorIdea,
                                onSelectGenre = viewModel::selectDirectorGenre,
                                onSelectAvatar = viewModel::selectDirectorAvatar,
                                onShotCountChange = viewModel::setDirectorShotCount,
                                onGenerateScript = viewModel::generateDirectorScript,
                                onSaveScript = viewModel::saveDirectorScriptToGallery,
                                onSendShotToImage = { prompt ->
                                    viewModel.sendShotToImageLab(prompt)
                                    navigateTab(LunaRoutes.IMAGE_LAB)
                                },
                                onSendShotToVideo = { prompt, voiceover, motion ->
                                    viewModel.sendShotToVideoStudio(prompt, voiceover, motion)
                                    navigateTab(LunaRoutes.VIDEO_STUDIO)
                                }
                            )
                        }

                        composable(LunaRoutes.GALLERY) {
                            GalleryScreen(
                                creations = creations,
                                activeFilter = galleryFilter,
                                onSelectFilter = viewModel::setGalleryFilter,
                                onDelete = viewModel::deleteCreation,
                                onCreateNew = { navigateTab(LunaRoutes.IMAGE_LAB) }
                            )
                        }

                        composable(LunaRoutes.AVATARS) {
                            AvatarsScreen(
                                onUseInImageLab = { avatar ->
                                    viewModel.useAvatarInImageLab(avatar)
                                    navigateTab(LunaRoutes.IMAGE_LAB)
                                },
                                onUseInVideoStudio = { avatar ->
                                    viewModel.useAvatarInVideoStudio(avatar)
                                    navigateTab(LunaRoutes.VIDEO_STUDIO)
                                }
                            )
                        }

                        composable(LunaRoutes.HYPER_OS) {
                            HyperOsScreen(
                                telemetry = telemetry,
                                turboEnabled = settings.hyperOsTurboEnabled,
                                onToggleTurbo = viewModel::setHyperOsTurbo,
                                onRefresh = viewModel::refreshTelemetry
                            )
                        }

                        composable(LunaRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                savedCount = creations.size,
                                onSetAspect = viewModel::setDefaultAspectRatio,
                                onSetQuality = viewModel::setExportQuality,
                                onSetWatermark = viewModel::setAddWatermark,
                                onSetAutoSave = viewModel::setAutoSaveToGallery,
                                onClearGallery = viewModel::clearGallery
                            )
                        }
                    }
                }
            }
        }
    }
}
