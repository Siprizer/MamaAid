/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.ui.beads.Glass

private val Corner = RoundedCornerShape(9.dp)

/**
 * The main action on a page. It has coloured bands at both ends, like the long bead in the middle of
 * the baby's necklace in the photo. They close in on the word while it is pressed.
 */
@Composable
fun BandedButton(
    label: String,
    onClick: () -> Unit,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    bands: List<Color> = listOf(Glass.Red.color, Glass.Yellow.color),
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val squeeze by animateFloatAsState(
        if (pressed) 1f else 0f,
        spring(dampingRatio = 0.5f, stiffness = 900f),
        label = "bands",
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = Corner,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp),
        interactionSource = interactions,
        modifier = modifier
            .clip(Corner)
            .drawWithContent {
                drawContent()
                if (!enabled) return@drawWithContent
                val band = 7.dp.toPx()
                val gap = 8.dp.toPx() + 6.dp.toPx() * squeeze
                bands.forEachIndexed { index, color ->
                    val left = gap + index * band
                    drawRect(color, Offset(left, 0f), Size(band, size.height))
                    drawRect(color, Offset(size.width - left - band, 0f), Size(band, size.height))
                }
            }
            .heightIn(min = 54.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}
