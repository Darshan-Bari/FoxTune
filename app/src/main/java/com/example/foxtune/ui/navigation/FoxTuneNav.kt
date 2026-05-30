package com.example.foxtune.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.screens.BrowserScreen
import com.example.foxtune.ui.screens.HomeScreen
import com.example.foxtune.ui.screens.SettingsScreen

object Routes {
    const val HOME = "home"
    const val BROWSER = "browser/{serviceId}"
    const val SETTINGS = "settings"

    fun browser(serviceId: String) = "browser/$serviceId"
}

@Composable
fun FoxTuneNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onServiceClick = { service ->
                    navController.navigate(Routes.browser(service.id))
                },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            route = Routes.BROWSER,
            arguments = listOf(navArgument("serviceId") { type = NavType.StringType }),
        ) { entry ->
            val serviceId = entry.arguments?.getString("serviceId") ?: return@composable
            val service = MusicService.findById(serviceId) ?: return@composable
            BrowserScreen(
                service = service,
                onClose = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
