package com.zero.amaraty.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zero.amaraty.SettingsViewModel
import com.zero.amaraty.ui.navigation.AboutRoute
import com.zero.amaraty.ui.navigation.DashboardRoute
import com.zero.amaraty.ui.navigation.MoneyToolRoute
import com.zero.amaraty.ui.navigation.PropertiesRoute
import com.zero.amaraty.ui.navigation.PropertyDetailRoute
import com.zero.amaraty.ui.navigation.SettingsRoute
import com.zero.amaraty.ui.screens.AboutScreen
import com.zero.amaraty.ui.screens.DashboardScreen
import com.zero.amaraty.ui.screens.MoneyToolScreen
import com.zero.amaraty.ui.screens.PropertiesScreen
import com.zero.amaraty.ui.screens.PropertyDetailScreen
import com.zero.amaraty.ui.screens.SettingsScreen

/**
 * Navigation graph. Theme, system bars, layout direction and the lock gate are owned by MainActivity;
 * layout direction follows the app locale (Arabic = RTL, English = LTR) instead of being forced.
 */
@Composable
fun AmaratyApp(settingsViewModel: SettingsViewModel) {
    val ui by settingsViewModel.state.collectAsStateWithLifecycle()
    val settings = ui.settings
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = DashboardRoute) {
        composable<DashboardRoute> {
            DashboardScreen(
                onProperties = { navController.navigate(PropertiesRoute) },
                onMoneyTool = { navController.navigate(MoneyToolRoute) },
                onSettings = { navController.navigate(SettingsRoute) },
                onAbout = { navController.navigate(AboutRoute) },
            )
        }
        composable<PropertiesRoute> {
            PropertiesScreen(
                useArabicDigits = settings.useArabicDigits,
                onOpenProperty = { id -> navController.navigate(PropertyDetailRoute(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<PropertyDetailRoute> {
            PropertyDetailScreen(
                useArabicDigits = settings.useArabicDigits,
                onBack = { navController.popBackStack() },
            )
        }
        composable<MoneyToolRoute> {
            MoneyToolScreen(
                useArabicDigits = settings.useArabicDigits,
                onBack = { navController.popBackStack() },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                settings = settings,
                failure = ui.failure,
                onClearFailure = settingsViewModel::clearFailure,
                onArabicDigitsChanged = settingsViewModel::setArabicDigits,
                onThemeModeChanged = settingsViewModel::setThemeMode,
                onAppLockChanged = settingsViewModel::setAppLock,
                onSecureScreensChanged = settingsViewModel::setSecureScreens,
                onBack = { navController.popBackStack() },
            )
        }
        composable<AboutRoute> {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
