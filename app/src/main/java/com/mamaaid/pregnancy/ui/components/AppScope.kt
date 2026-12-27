/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.compositionLocalOf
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

val LocalDate.text: String
    @Composable @ReadOnlyComposable
    get() = DateText.full(this, LocalLanguage.current)
