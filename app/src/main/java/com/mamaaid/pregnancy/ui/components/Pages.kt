/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.mamaaid.pregnancy.ui.theme.Night

/** True once the page has stopped moving and nothing lies over it. */
val LocalArrived = staticCompositionLocalOf<() -> Boolean> { { true } }

private val Travel = tween<Float>(GLIDE, easing = Glide)

/**
 * The tabs lie side by side on one long strip, and the screen looks at one part of it.
 *
 * A new page is laid beside the one before it, and the view moves along. Because only the view moves,
 * it can be sent somewhere else at any moment and carries on from where it is.
 */
@Composable
fun TabStrip(current: Tab, isCovered: () -> Boolean, page: @Composable (Tab) -> Unit) {
    val saved = rememberSaveableStateHolder()
    val places = remember { mutableStateMapOf(current to 0) }
    val view = remember { Animatable(0f) }
    var last by remember { mutableStateOf(current) }

    LaunchedEffect(current) {
        if (current !in places) {
            val step = if (current > last) 1 else -1
            var place = places.getValue(last) + step
            while (place in places.values) place += step
            places[current] = place
            // Building the page can take a slow phone a moment. The clock starts after that.
            withFrameNanos { }
        }
        last = current
        view.animateTo(places.getValue(current).toFloat(), Travel)
        (places.keys - current).forEach(places::remove)
    }

    Tab.entries.forEach { tab ->
        val place = places[tab]
        if (place != null) {
            key(tab) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = (place - view.value) * size.width }
                        .silentIf(tab != current),
                ) {
                    val arrived = remember(place) { { view.value == place.toFloat() && !isCovered() } }
                    CompositionLocalProvider(LocalArrived provides arrived) {
                        saved.SaveableStateProvider(tab.name) { page(tab) }
                    }
                    if (tab != current) Box(Modifier.fillMaxSize().ignoreTouches())
                }
            }
        }
    }
}

/**
 * One page that covers the tabs, and uncovers them again.
 *
 * [open] goes from 0 to 1 as the page covers the screen. [opening] is the part of the screen that the
 * page opens out of. Without one it slides up from the bottom.
 */
@Composable
fun PageOver(
    route: String?,
    open: Animatable<Float, AnimationVector1D>,
    opening: (String) -> Rect?,
    page: @Composable (String) -> Unit,
) {
    val saved = rememberSaveableStateHolder()
    var shown by remember { mutableStateOf(route) }

    LaunchedEffect(route) {
        if (route == null) {
            open.animateTo(0f, Travel)
            shown?.let(saved::removeState)
            shown = null
        } else {
            if (shown != route) {
                open.snapTo(0f)
                shown = route
                withFrameNanos { }
            }
            open.animateTo(1f, Travel)
        }
    }

    // Nothing under the page can be tapped from the moment it is asked for.
    if (route != null) Box(Modifier.fillMaxSize().ignoreTouches())

    val here = shown ?: return
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val from = opening(here)
                if (from == null) {
                    translationY = (1f - open.value) * size.height
                } else {
                    val top = lerp(from.top, 0f, open.value)
                    translationY = top
                    clip = true
                    shape = TopPart(lerp(from.bottom, size.height, open.value) - top)
                    // The words change over while it is still the size of what it opens from
                    alpha = (open.value / 0.04f).coerceAtMost(1f)
                }
            }
            // A dark hem, only on the screen while the page moves. It tells one gold page from another.
            .drawBehind {
                val hem = 7.dp.toPx()
                drawRect(Night, topLeft = Offset(0f, -hem), size = Size(size.width, hem))
            }
            .silentIf(route == null),
    ) {
        saved.SaveableStateProvider(here) { page(here) }
        // The dark of the tab bar carries on behind the system buttons
        Spacer(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Night)
                .windowInsetsBottomHeight(WindowInsets.navigationBars),
        )
    }
}

/** The top of something, [height] pixels tall. */
private class TopPart(private val height: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rectangle(Rect(0f, 0f, size.width, height.coerceIn(0f, size.height)))
}

/**
 * Hides something from screen readers while another page is on top of it.
 *
 * This has to stay an ordinary function. Written out as an "if" beside the other modifiers, Compose
 * builds the page again each time the answer changes, and everything on it starts from the beginning.
 */
fun Modifier.silentIf(isCovered: Boolean): Modifier = if (isCovered) clearAndSetSemantics { } else this

private fun Modifier.ignoreTouches() = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}
