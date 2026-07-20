package com.lafryhi.videofactory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.ui.components.CinematicBackdrop
import com.lafryhi.videofactory.ui.components.StatusChip
import com.lafryhi.videofactory.ui.screens.AboutScreen
import com.lafryhi.videofactory.ui.screens.AudioScreen
import com.lafryhi.videofactory.ui.screens.ExportScreen
import com.lafryhi.videofactory.ui.screens.HomeScreen
import com.lafryhi.videofactory.ui.screens.PreviewScreen
import com.lafryhi.videofactory.ui.screens.SettingsScreen
import com.lafryhi.videofactory.ui.screens.StoryboardScreen

private data class Destination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

private val destinations = listOf(
    Destination("home", com.lafryhi.videofactory.R.string.nav_home, Icons.Outlined.Home),
    Destination("storyboard", com.lafryhi.videofactory.R.string.nav_storyboard, Icons.Outlined.Timeline),
    Destination("audio", com.lafryhi.videofactory.R.string.nav_audio, Icons.Outlined.MusicNote),
    Destination("settings", com.lafryhi.videofactory.R.string.nav_settings, Icons.Outlined.Settings),
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LafryhiVideoFactoryApp(viewModel: ProjectViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    CinematicBackdrop(
        modifier = Modifier.fillMaxSize(),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    modifier = Modifier.statusBarsPadding(),
                    title = {
                        androidx.compose.foundation.layout.Column {
                            Text(
                                text = stringResource(com.lafryhi.videofactory.R.string.app_name),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = stringResource(com.lafryhi.videofactory.R.string.app_version),
                                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        StatusChip(text = uiState.exportStatus)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
            },
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding(),
                    shape = RoundedCornerShape(28.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                    ) {
                        destinations.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateSingleTop(destination.route) },
                                label = { Text(stringResource(destination.labelRes)) },
                                icon = { BottomNavIcon(icon = destination.icon, selected = selected) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                    unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                color = Color.Transparent,
            ) {
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") { HomeScreen(viewModel = viewModel, onNavigate = navController::navigateSingleTop) }
                    composable("storyboard") { StoryboardScreen(viewModel = viewModel, onNavigate = navController::navigateSingleTop) }
                    composable("audio") { AudioScreen(viewModel = viewModel) }
                    composable("settings") { SettingsScreen(viewModel = viewModel) }
                    composable("preview") { PreviewScreen(viewModel = viewModel) }
                    composable("export") { ExportScreen(viewModel = viewModel) }
                    composable("about") { AboutScreen(onNavigate = navController::navigateSingleTop) }
                }
            }
        }
    }
}

@Composable
private fun BottomNavIcon(
    icon: ImageVector,
    selected: Boolean,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) {
                    androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                } else {
                    androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                },
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) {
                androidx.compose.material3.MaterialTheme.colorScheme.primary
            } else {
                androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
    }
}
