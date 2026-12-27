/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class LanguageManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("language_prefs", Context.MODE_PRIVATE)

    var current: Language by mutableStateOf(
        Language.fromSavedName(prefs.getString(KEY, null))
    )
        private set

    fun set(language: Language) {
        current = language
        prefs.edit().putString(KEY, language.savedName).apply()
    }

    private companion object {
        const val KEY = "current_language"
    }
}
