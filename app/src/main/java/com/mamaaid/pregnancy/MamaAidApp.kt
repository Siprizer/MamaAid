/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy

import android.app.Activity
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.ui.components.DangerBands
import com.mamaaid.pregnancy.ui.components.GLIDE
import com.mamaaid.pregnancy.ui.components.Glide
import com.mamaaid.pregnancy.ui.components.LocalDangerBands
import com.mamaaid.pregnancy.ui.components.LocalLanguage
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.LocalToggleLanguage
import com.mamaaid.pregnancy.ui.components.PageOver
import com.mamaaid.pregnancy.ui.components.Tab
import com.mamaaid.pregnancy.ui.components.TabBar
import com.mamaaid.pregnancy.ui.components.TabStrip
import com.mamaaid.pregnancy.ui.components.rememberWayback
import com.mamaaid.pregnancy.ui.components.silentIf
import com.mamaaid.pregnancy.ui.screens.ChildScreen
import com.mamaaid.pregnancy.ui.screens.CreditsScreen
import com.mamaaid.pregnancy.ui.screens.DangerSignsScreen
import com.mamaaid.pregnancy.ui.screens.DateKind
import com.mamaaid.pregnancy.ui.screens.DatesScreen
import com.mamaaid.pregnancy.ui.screens.HelpScreen
import com.mamaaid.pregnancy.ui.screens.HomeScreen
import com.mamaaid.pregnancy.ui.screens.MotherScreen
import com.mamaaid.pregnancy.ui.screens.PrivacyScreen
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

private const val DANGER = "danger/"
private const val DATES = "dates/"
private const val PRIVACY = "privacy"
private const val CREDITS = "credits"

/** The tab that is open, and the page over it if there is one. */
private class Place(tab: Tab, over: String?) {
    var tab by mutableStateOf(tab)
    var over by mutableStateOf(over)

    fun openDangerSigns() {
        over = DANGER + tab.route
    }

    fun openDates(kind: DateKind?) {
        over = DATES + kind?.name.orEmpty()
    }

    companion object {
        val Saver = listSaver<Place, String?>(
            save = { listOf(it.tab.name, it.over) },
            restore = { (tab, over) -> Place(Tab.valueOf(tab!!), over) },
        )

        fun at(route: String): Place {
            val tab = Tab.entries.firstOrNull { it.route == route.substringAfter(DANGER) }
            return Place(tab ?: Tab.HOME, route.takeIf { tab?.route != it })
        }
    }
}

@Composable
fun MamaAidApp(
    languageManager: LanguageManager,
    profile: ProfileStore,
    today: LocalDate,
    startRoute: String = Tab.HOME.route,
) {
    val place = rememberSaveable(saver = Place.Saver) { Place.at(startRoute) }
    // How far the page over the tabs covers them: 0 is not at all, 1 is completely
    val open = remember { Animatable(if (place.over == null) 0f else 1f) }
    val bands = remember { DangerBands() }
    val wayback = rememberWayback()

    BackGesture(place, open)
    CompositionLocalProvider(
        LocalLanguage provides languageManager.current,
        LocalToggleLanguage provides { languageManager.set(languageManager.current.other) },
        LocalToday provides today,
        LocalDangerBands provides bands,
        // English and Luganda are both read from left to right, whatever the phone is set to.
        LocalLayoutDirection provides LayoutDirection.Ltr,
    ) {
        StatusBarIcons(light = place.over?.startsWith(DANGER) == true || isSystemInDarkTheme())
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithContent { if (open.value < 1f) drawContent() }
                    .silentIf(place.over != null),
            ) {
                TabStrip(place.tab, isCovered = { place.over != null || open.value > 0f }) { tab ->
                    when (tab) {
                        Tab.HOME -> HomeScreen(
                            profile = profile,
                            onEditDates = { place.openDates(null) },
                            onBabyBorn = { place.openDates(DateKind.BIRTH) },
                            onOpenMother = { place.tab = Tab.MOTHER },
                            onOpenChild = { place.tab = Tab.CHILD },
                            onOpenDangerSigns = place::openDangerSigns,
                        )
                        Tab.MOTHER -> MotherScreen(profile, place::openDangerSigns)
                        Tab.CHILD -> ChildScreen(profile, onAddBirthDate = { place.openDates(DateKind.BIRTH) })
                        Tab.HELP -> HelpScreen(
                            place::openDangerSigns,
                            onOpenPrivacy = { place.over = PRIVACY },
                            onOpenCredits = { place.over = CREDITS },
                        )
                    }
                }
                TabBar(
                    place.tab,
                    onSelect = {
                        if (it == Tab.HELP) wayback.tap()
                        place.tab = it
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            PageOver(
                route = place.over,
                open = open,
                opening = { route -> if (route.startsWith(DANGER)) bands.find(route.removePrefix(DANGER)) else null },
            ) { route ->
                val close = { place.over = null }
                when {
                    route == PRIVACY -> PrivacyScreen(onBack = close)
                    route == CREDITS -> CreditsScreen(onBack = close)
                    route.startsWith(DANGER) -> DangerSignsScreen(onBack = close)
                    else -> DatesScreen(
                        profile = profile,
                        initial = DateKind.entries.firstOrNull { it.name == route.removePrefix(DATES) },
                        onDone = close,
                    )
                }
            }
        }
        wayback.Message()
    }
}

/** Back closes the page over the tabs, then returns to Home. The page follows the finger a little. */
@Composable
private fun BackGesture(place: Place, open: Animatable<Float, AnimationVector1D>) {
    val scope = rememberCoroutineScope()
    PredictiveBackHandler(enabled = place.over != null || place.tab != Tab.HOME) { gesture ->
        val covered = place.over != null
        try {
            gesture.collect { if (covered) open.snapTo(1f - it.progress * 0.2f) }
            if (covered) place.over = null else place.tab = Tab.HOME
        } catch (letGo: CancellationException) {
            if (covered) scope.launch { open.animateTo(1f, tween(GLIDE, easing = Glide)) }
            throw letGo
        }
    }
}

/** The clock and battery are dark on bright fields and light on red or at night. */
@Composable
private fun StatusBarIcons(light: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !light
    }
}
