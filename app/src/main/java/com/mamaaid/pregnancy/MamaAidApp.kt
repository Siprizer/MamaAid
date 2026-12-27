/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.navigation.BottomNavigation
import com.mamaaid.pregnancy.navigation.Tab
import com.mamaaid.pregnancy.ui.components.LocalLanguage
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.LocalToggleLanguage
import com.mamaaid.pregnancy.ui.screens.ChildScreen
import com.mamaaid.pregnancy.ui.screens.DangerSignsScreen
import com.mamaaid.pregnancy.ui.screens.DateKind
import com.mamaaid.pregnancy.ui.screens.DatesScreen
import com.mamaaid.pregnancy.ui.screens.HelpScreen
import com.mamaaid.pregnancy.ui.screens.HomeScreen
import com.mamaaid.pregnancy.ui.screens.MotherScreen
import com.mamaaid.pregnancy.ui.screens.PrivacyScreen
import java.time.LocalDate

private const val DANGER = "danger"
private const val PRIVACY = "privacy"
private const val DATES = "dates"

@Composable
fun MamaAidApp(
    languageManager: LanguageManager,
    profile: ProfileStore,
    today: LocalDate,
    startRoute: String = Tab.HOME.route,
) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: startRoute

    CompositionLocalProvider(
        LocalLanguage provides languageManager.current,
        LocalToggleLanguage provides { languageManager.set(languageManager.current.other) },
        LocalToday provides today,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (Tab.entries.any { it.route == route }) {
                    BottomNavigation(route) { navController.openTab(it) }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startRoute,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { fadeIn(tween(160)) },
                exitTransition = { fadeOut(tween(100)) },
            ) {
                composable(Tab.HOME.route) {
                    HomeScreen(
                        profile = profile,
                        onEditDates = { navController.navigate("$DATES/none") },
                        onBabyBorn = { navController.navigate("$DATES/${DateKind.BIRTH.name}") },
                        onOpenMother = { navController.openTab(Tab.MOTHER) },
                        onOpenChild = { navController.openTab(Tab.CHILD) },
                        onOpenDangerSigns = { navController.navigate(DANGER) },
                    )
                }
                composable(Tab.MOTHER.route) {
                    MotherScreen(profile, onOpenDangerSigns = { navController.navigate(DANGER) })
                }
                composable(Tab.CHILD.route) {
                    ChildScreen(
                        profile,
                        onAddBirthDate = { navController.navigate("$DATES/${DateKind.BIRTH.name}") },
                    )
                }
                composable(Tab.HELP.route) {
                    HelpScreen(
                        onOpenDangerSigns = { navController.navigate(DANGER) },
                        onOpenPrivacy = { navController.navigate(PRIVACY) },
                    )
                }
                composable("$DATES/{kind}") { backStackEntry ->
                    val name = backStackEntry.arguments?.getString("kind")
                    DatesScreen(
                        profile = profile,
                        initial = DateKind.entries.firstOrNull { it.name == name },
                        onDone = { navController.popBackStack() },
                    )
                }
                composable(DANGER) { DangerSignsScreen(onBack = { navController.popBackStack() }) }
                composable(PRIVACY) { PrivacyScreen(onBack = { navController.popBackStack() }) }
            }
        }
    }
}

/** Tabs keep their scroll position, and Back from any tab returns to Home. */
private fun NavController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(Tab.HOME.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
