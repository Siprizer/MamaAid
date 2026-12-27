/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.ui.theme.LocalFields

/** Space between the text and the edge of the screen. */
val Edge = 20.dp

/** Text and lists stop growing here, so lines stay readable on a tablet. */
private val ReadableWidth = 560.dp

/**
 * A page that opens with a field of colour and carries on in plain reading space.
 *
 * [bottomSpace] is the height of whatever sits at the bottom of the screen. The page scrolls above it,
 * so a row can never be hidden behind it.
 */
@Composable
fun FieldPage(
    field: Color,
    modifier: Modifier = Modifier,
    onField: Color = LocalFields.current.onField,
    bottomSpace: Dp = TabBarHeight,
    scroll: ScrollState = rememberScrollState(),
    header: @Composable BoxScope.() -> Unit,
    body: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = bottomSpace)
                .verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.fillMaxWidth().background(field),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                CompositionLocalProvider(LocalContentColor provides onField) {
                    Box(Modifier.widthIn(max = ReadableWidth).fillMaxWidth(), content = header)
                }
            }
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                body()
            }
            Spacer(Modifier.height(28.dp))
        }
        // The clock and battery keep the field behind them while the page scrolls.
        Spacer(Modifier.fillMaxWidth().background(field).windowInsetsTopHeight(WindowInsets.statusBars))
    }
}

/** A part of the page body, no wider than is comfortable to read. */
@Composable
fun Section(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.widthIn(max = ReadableWidth).fillMaxWidth().then(modifier), content = content)
}

/** The page name, or the way back, with the language button on the right. */
@Composable
fun TopRow(title: String, onBack: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = Edge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack == null) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        } else {
            Box(Modifier.weight(1f)) { TextLink(Strings.back.text, onBack, underline = false) }
        }
        // The name of the other language, so a reader of either one knows what it does.
        TextLink(LocalLanguage.current.other.label, LocalToggleLanguage.current, underline = false)
    }
}

/** Words you can tap. Underlined where nothing else would show it. */
@Composable
fun TextLink(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    underline: Boolean = true,
    color: Color = LocalContentColor.current,
) {
    Box(
        modifier
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            textDecoration = if (underline) TextDecoration.Underline else null,
        )
    }
}

@Composable
fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier
            .padding(start = Edge, end = Edge, top = 32.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}
