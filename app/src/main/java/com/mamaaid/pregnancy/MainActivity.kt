/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.ui.theme.MamaAidTheme
import com.mamaaid.pregnancy.ui.theme.Thread
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private var today by mutableStateOf(LocalDate.now())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(navigationBarStyle = SystemBarStyle.dark(Thread.ground.toArgb()))
        super.onCreate(savedInstanceState)
        val languageManager = LanguageManager(this)
        val profile = ProfileStore(this)
        setContent {
            MamaAidTheme {
                MamaAidApp(languageManager, profile, today)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Phones often keep an app open for days, so the week must not go stale.
        today = LocalDate.now()
    }
}
