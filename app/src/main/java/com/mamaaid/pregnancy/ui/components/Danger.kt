/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.ui.theme.LocalFields

/** Knows where the red band is on each tab, so that the danger signs can open out of it. */
class DangerBands {
    private val bands = mutableMapOf<String, LayoutCoordinates>()

    fun place(tab: String, band: LayoutCoordinates) {
        bands[tab] = band
    }

    /** Asked for on every frame, so it is right even after the page has scrolled or turned. */
    fun find(tab: String): Rect? = bands[tab]?.takeIf { it.isAttached }?.let { band ->
        val top = band.positionInRoot().y
        Rect(Offset(0f, top), Offset(band.size.width.toFloat(), top + band.size.height))
    }
}

val LocalDangerBands = staticCompositionLocalOf { DangerBands() }

/** The red band that opens into the danger signs. [from] is the route of the tab it is on. */
@Composable
fun DangerBand(from: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val fields = LocalFields.current
    val bands = LocalDangerBands.current
    Box(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { bands.place(from, it) }
            .background(fields.danger)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.TopCenter,
    ) {
        Section {
            Column(Modifier.padding(start = Edge, end = Edge, top = 14.dp, bottom = 16.dp)) {
                Text(Strings.dangerSigns.text, style = MaterialTheme.typography.headlineSmall, color = fields.onDanger)
                Text(Strings.dangerTeaser.text, style = MaterialTheme.typography.bodyMedium, color = fields.onDanger)
            }
        }
    }
}
