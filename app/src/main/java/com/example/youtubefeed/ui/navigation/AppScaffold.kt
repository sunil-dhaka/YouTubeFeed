package com.example.youtubefeed.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.youtubefeed.ui.screens.addchannel.AddChannelSheet
import com.example.youtubefeed.ui.screens.channeldetail.ChannelDetailScreen
import com.example.youtubefeed.ui.screens.channels.ChannelsScreen
import com.example.youtubefeed.ui.screens.home.HomeScreen
import com.example.youtubefeed.ui.screens.player.PlayerScreen
import com.example.youtubefeed.ui.screens.settings.SettingsScreen
import com.example.youtubefeed.ui.theme.Motion
import java.net.URLDecoder

private data class NavItem(
    val route: String,
    val label: String,
    val outlined: ImageVector,
    val filled: ImageVector,
)

private val bottomNavItems = listOf(
    NavItem(Routes.Home, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    NavItem(Routes.Channels, "Channels", Icons.Outlined.Subscriptions, Icons.Filled.Subscriptions),
    NavItem(Routes.Settings, "Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
)

@Composable
fun AppScaffold() {
    val navController: NavHostController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    val showBottomBar = currentRoute != null && bottomNavItems.any { it.route == currentRoute }

    var sheetOpen by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.filled else item.outlined,
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier.fillMaxSize().padding(padding),
            // A quiet fade-through: the outgoing screen settles away while the next eases in.
            enterTransition = {
                fadeIn(tween(Motion.medium, easing = Motion.easing)) +
                    scaleIn(initialScale = 0.97f, animationSpec = tween(Motion.medium, easing = Motion.easing))
            },
            exitTransition = { fadeOut(tween(Motion.quick, easing = Motion.easing)) },
            popEnterTransition = {
                fadeIn(tween(Motion.medium, easing = Motion.easing)) +
                    scaleIn(initialScale = 1.03f, animationSpec = tween(Motion.medium, easing = Motion.easing))
            },
            popExitTransition = {
                fadeOut(tween(Motion.quick, easing = Motion.easing)) +
                    scaleOut(targetScale = 0.97f, animationSpec = tween(Motion.quick, easing = Motion.easing))
            },
        ) {
            composable(Routes.Home) {
                HomeScreen(onVideoClick = { v ->
                    navController.navigate(Routes.player(v.videoId, v.title, v.author))
                })
            }
            composable(Routes.Channels) {
                ChannelsScreen(
                    onAddClick = { sheetOpen = true },
                    onChannelClick = { id -> navController.navigate(Routes.channelDetail(id)) },
                )
            }
            composable(
                Routes.ChannelDetail,
                arguments = listOf(navArgument("channelId") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("channelId").orEmpty()
                ChannelDetailScreen(
                    channelId = id,
                    onBack = { navController.popBackStack() },
                    onVideoClick = { v ->
                        navController.navigate(Routes.player(v.videoId, v.title, v.author))
                    },
                )
            }
            composable(Routes.Settings) {
                SettingsScreen()
            }
            composable(
                Routes.Player,
                arguments = listOf(
                    navArgument("videoId") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType },
                    navArgument("author") { type = NavType.StringType },
                ),
            ) { entry ->
                val videoId = entry.arguments?.getString("videoId").orEmpty()
                val title = URLDecoder.decode(entry.arguments?.getString("title").orEmpty(), "UTF-8")
                val author = URLDecoder.decode(entry.arguments?.getString("author").orEmpty(), "UTF-8")
                PlayerScreen(
                    videoId = videoId,
                    title = title,
                    author = author,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        if (sheetOpen) {
            AddChannelSheet(onDismiss = { sheetOpen = false })
        }
    }
}
