package com.jarvispro.assistant.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.jarvispro.feature.chat.ChatRoot
import com.jarvispro.feature.home.HomeRoot
import com.jarvispro.feature.models.ModelsRoot
import com.jarvispro.feature.settings.SettingsRoot
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer

@Serializable
object HomeRoute

@Serializable
data class ChatRoute(
    val conversationId: String? = null,
    val initialMessage: String? = null,
)

@Serializable
object ModelsRoute

@Serializable
object SettingsRoute

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    /** Checks whether a back stack destination belongs to this tab, using the typed route class. */
    val matches: (NavDestination) -> Boolean,
)

/**
 * Type-safe routes use their serial name as the route string, optionally followed by
 * "/?arg={arg}" for arguments. Matching on that name avoids depending on a specific
 * navigation API overload.
 */
private inline fun <reified T : Any> NavDestination.isRoute(): Boolean {
    val baseRoute = route?.substringBefore('/')?.substringBefore('?') ?: return false
    return baseRoute == serializer<T>().descriptor.serialName
}

private val topLevelDestinations = listOf(
    TopLevelDestination(HomeRoute, "Home", Icons.Filled.Home) { it.isRoute<HomeRoute>() },
    TopLevelDestination(ChatRoute(), "Chat", Icons.AutoMirrored.Filled.Chat) { it.isRoute<ChatRoute>() },
    TopLevelDestination(ModelsRoute, "Models", Icons.Filled.SmartToy) { it.isRoute<ModelsRoute>() },
    TopLevelDestination(SettingsRoute, "Settings", Icons.Filled.Settings) { it.isRoute<SettingsRoute>() },
)

@Composable
fun JarvisRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                topLevelDestinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any(destination.matches) == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> {
                HomeRoot(
                    onNavigateToChat = { conversationId, initialMessage ->
                        navController.navigate(ChatRoute(conversationId, initialMessage))
                    },
                    onNavigateToModels = { navController.navigate(ModelsRoute) },
                    onNavigateToSettings = { navController.navigate(SettingsRoute) },
                )
            }
            composable<ChatRoute> { entry ->
                val route: ChatRoute = entry.toRoute()
                ChatRoot(
                    conversationId = route.conversationId,
                    initialMessage = route.initialMessage,
                    onNavigateToModels = { navController.navigate(ModelsRoute) },
                )
            }
            composable<ModelsRoute> { ModelsRoot() }
            composable<SettingsRoute> { SettingsRoot() }
        }
    }
}
