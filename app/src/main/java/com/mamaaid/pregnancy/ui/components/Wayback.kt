/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay

/** The version 1 easter egg: tap the last tab six times. */
class Wayback {
    private var taps by mutableIntStateOf(0)
    private var showing by mutableStateOf(false)

    fun tap() {
        if (++taps >= 6) {
            showing = true
            taps = 0
        }
    }

    @Composable
    fun Message() {
        // Forget the taps after 3 seconds of inactivity
        LaunchedEffect(taps) {
            if (taps > 0) {
                delay(3000)
                taps = 0
            }
        }
        LaunchedEffect(showing) {
            if (showing) {
                delay(3000)
                showing = false
            }
        }
        if (showing) {
            Dialog(onDismissRequest = { showing = false }) {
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
}

@Composable
fun rememberWayback(): Wayback = remember { Wayback() }
