/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.animation.core.CubicBezierEasing

/**
 * How everything big moves: it answers on the first frame, but gathers speed over the next few, so
 * the eye can follow it from where it was. A steeper start looks like a jump on a 60 Hz phone.
 */
val Glide = CubicBezierEasing(0.32f, 0.35f, 0.2f, 1f)

/** How long a page takes to cross the screen, in milliseconds. */
const val GLIDE = 360
