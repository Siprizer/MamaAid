/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.mamaaid.pregnancy.data.Language
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.DateText
import java.time.LocalDate

val LocalLanguage = compositionLocalOf { Language.ENGLISH }

/** Switches the whole app to the other language. */
val LocalToggleLanguage = staticCompositionLocalOf<() -> Unit> { {} }

/** Today's date. The activity refreshes it whenever the app comes back to the screen. */
val LocalToday = compositionLocalOf<LocalDate> { LocalDate.now() }

/** The text in the language the app is showing. */
val Tr.text: String
    @Composable @ReadOnlyComposable
    get() = this[LocalLanguage.current]

@Composable
@ReadOnlyComposable
fun Tr.with(vararg args: Any): String = format(LocalLanguage.current, *args)

/** "18 April 2027" */
val LocalDate.text: String
    @Composable @ReadOnlyComposable
    get() = DateText.full(this, LocalLanguage.current)

/** "18 April", for dates that can only be in the coming months. */
val LocalDate.shortText: String
    @Composable @ReadOnlyComposable
    get() = DateText.short(this, LocalLanguage.current)

/** For numbers and labels that are already large, or that have a fixed amount of room. */
@Composable
fun CapFontScale(max: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(max)),
        content = content,
    )
}
