/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.ui.theme.LightFields
import com.mamaaid.pregnancy.ui.theme.Thread
import kotlin.math.abs
import kotlin.math.roundToInt

val TabBarHeight = 74.dp

enum class Tab(val route: String, val title: Tr, @DrawableRes val icon: Int, val color: Color) {
    HOME("home", Strings.home, R.drawable.ic_home, LightFields.home),
    MOTHER("mother", Strings.mother, R.drawable.ic_mother, LightFields.mother),
    CHILD("child", Strings.child, R.drawable.ic_child, LightFields.child),
    HELP("help", Strings.help, R.drawable.ic_help, LightFields.help),
}

/**
 * The tabs, on a strip of dark cloth. The diamond behind the current tab stretches into a weaver's
 * shuttle as it crosses to the next one.
 */
@Composable
fun TabBar(current: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val position by animateFloatAsState(
        current.ordinal.toFloat(),
        spring(dampingRatio = 0.78f, stiffness = 330f),
        label = "shuttle",
    )

    Column(
        modifier.fillMaxWidth().background(Thread.ground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .height(TabBarHeight)
                .selectableGroup()
                .drawBehind {
                    val tab = size.width / Tab.entries.size
                    val centerX = (position + 0.5f) * tab
                    val centerY = 26.dp.toPx()
                    // 0 when it rests on a tab, 1 when it is halfway between two
                    val travel = (abs(position - position.roundToInt()) * 2).coerceIn(0f, 1f)
                    val halfWidth = 24.dp.toPx() * (1f + 1.1f * travel)
                    val halfHeight = 24.dp.toPx() * (1f - 0.55f * travel)
                    drawPath(
                        Path().apply {
                            moveTo(centerX, centerY - halfHeight)
                            lineTo(centerX + halfWidth, centerY)
                            lineTo(centerX, centerY + halfHeight)
                            lineTo(centerX - halfWidth, centerY)
                            close()
                        },
                        // It leaves already carrying the thread of the tab it is going to
                        current.color,
                    )
                },
        ) {
            Tab.entries.forEach { tab ->
                val icon = painterResource(tab.icon)
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = tab == current,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null, // the shuttle is the answer to the tap
                            role = Role.Tab,
                            onClick = { onSelect(tab) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                ) {
                    Box(Modifier.height(50.dp), contentAlignment = Alignment.Center) {
                        // Drawn here so that a moving shuttle redraws the icons and nothing else
                        Spacer(
                            Modifier.size(25.dp).drawBehind {
                                val near = (1f - abs(position - tab.ordinal) * 1.6f).coerceIn(0f, 1f)
                                val tint = ColorFilter.tint(lerp(Color.White, Thread.ground, near))
                                with(icon) { draw(size, colorFilter = tint) }
                            },
                        )
                    }
                    CapFontScale(1.15f) {
                        Text(
                            tab.title.text,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}
