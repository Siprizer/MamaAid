/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.TipKind
import com.mamaaid.pregnancy.data.Tr

/** Space between the text and the edge of the screen. */
val ScreenPadding = 20.dp

/** A scrolling page. Content stays a comfortable reading width on tablets. */
@Composable
fun Page(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            content()
            Spacer(Modifier.size(28.dp))
        }
    }
}

/** The page title with the language button. [onBack] adds a back arrow. */
@Composable
fun PageHeader(title: String, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(start = if (onBack == null) ScreenPadding else 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), Strings.back.text)
            }
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
                .semantics { heading() },
        )
        LanguageButton()
    }
}

/** Shows the name of the other language, so a reader of either one knows what it does. */
@Composable
private fun LanguageButton() {
    val toggle = LocalToggleLanguage.current
    TextButton(onClick = toggle, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)) {
        Icon(painterResource(R.drawable.ic_translate), null, Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(LocalLanguage.current.other.label)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier
            .padding(start = ScreenPadding, end = ScreenPadding, top = 28.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

/** A tappable band that leads to another page. */
@Composable
fun LinkCard(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), null, Modifier.size(28.dp), tint = iconTint)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.width(8.dp))
            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(24.dp))
        }
    }
}

/** Danger signs are one tap away from every tab that needs them, always in the same red. */
@Composable
fun DangerSignsLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    LinkCard(
        icon = R.drawable.ic_warning,
        title = Strings.dangerSigns.text,
        body = Strings.dangerTeaser.text,
        onClick = onClick,
        modifier = modifier,
        container = MaterialTheme.colorScheme.errorContainer,
        content = MaterialTheme.colorScheme.onErrorContainer,
        iconTint = MaterialTheme.colorScheme.error,
    )
}

@Composable
fun TipRow(kind: TipKind, text: Tr, modifier: Modifier = Modifier) {
    val (icon, tint) = when (kind) {
        TipKind.FOOD -> R.drawable.ic_food to MaterialTheme.colorScheme.tertiary
        TipKind.WATER -> R.drawable.ic_water to MaterialTheme.colorScheme.primary
        TipKind.REST -> R.drawable.ic_rest to MaterialTheme.colorScheme.primary
        TipKind.MEDICINE -> R.drawable.ic_medicine to MaterialTheme.colorScheme.secondary
        TipKind.BODY -> R.drawable.ic_body to MaterialTheme.colorScheme.secondary
        TipKind.PLAN -> R.drawable.ic_plan to MaterialTheme.colorScheme.primary
        TipKind.CLINIC -> R.drawable.ic_clinic to MaterialTheme.colorScheme.primary
        TipKind.BABY -> R.drawable.ic_child_care to MaterialTheme.colorScheme.secondary
    }
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 10.dp),
    ) {
        Icon(painterResource(icon), null, Modifier.size(26.dp), tint = tint)
        Spacer(Modifier.width(16.dp))
        Text(text.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

/** A row that opens to show more. */
@Composable
fun Expandable(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = ScreenPadding, vertical = 14.dp),
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val action = if (expanded) Strings.showLess.text else Strings.showMore.text
    val turn by animateFloatAsState(if (expanded) 180f else 0f, label = "arrow")
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = action, onClick = onToggle)
                .heightIn(min = 52.dp)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) { title() }
            Spacer(Modifier.width(12.dp))
            Icon(
                painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(turn),
            )
        }
        AnimatedVisibility(expanded) { content() }
    }
}
