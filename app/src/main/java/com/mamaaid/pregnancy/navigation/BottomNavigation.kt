/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.ui.components.text
import kotlinx.coroutines.delay

enum class Tab(val route: String, val title: Tr, @DrawableRes val icon: Int) {
    HOME("home", Strings.home, R.drawable.ic_home),
    MOTHER("mother", Strings.mother, R.drawable.ic_pregnant_woman),
    CHILD("child", Strings.child, R.drawable.ic_child_care),
    HELP("help", Strings.help, R.drawable.ic_support),
}

/** The icons carry the meaning too, so the labels stop growing before they run into each other. */
@Composable
private fun TabLabel(title: String) {
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(1.15f))
    CompositionLocalProvider(LocalDensity provides capped) {
        Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
    }
}

@Composable
fun BottomNavigation(currentRoute: String?, onSelect: (Tab) -> Unit) {
    var helpTaps by remember { mutableIntStateOf(0) }
    var showWayback by remember { mutableStateOf(false) }

    // Forget the taps after 3 seconds of inactivity
    LaunchedEffect(helpTaps) {
        if (helpTaps > 0) {
            delay(3000)
            helpTaps = 0
        }
    }
    LaunchedEffect(showWayback) {
        if (showWayback) {
            delay(3000)
            showWayback = false
        }
    }

    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Tab.entries.forEach { tab ->
            val title = tab.title.text
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    if (tab == Tab.HELP && ++helpTaps >= 6) {
                        showWayback = true
                        helpTaps = 0
                    }
                    if (currentRoute != tab.route) onSelect(tab)
                },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { TabLabel(title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }

    // The version 1 easter egg: tap the last tab six times.
    if (showWayback) {
        Dialog(onDismissRequest = { showWayback = false }) {
            Surface(shape = MaterialTheme.shapes.medium) {
                Text(
                    text = "⏳Sherman — set the Wayback Machine to version 1.0⌛🌪️",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(20.dp),
                )
            }
        }
    }
}
