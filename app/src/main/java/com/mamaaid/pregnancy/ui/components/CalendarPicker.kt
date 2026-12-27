/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.domain.DateText
import java.time.LocalDate

private fun LocalDate.monthIndex() = year * 12 + monthValue - 1

/**
 * A calendar in the app's own language. Android's date picker only knows the phone's language,
 * and most phones do not offer Luganda.
 */
@Composable
fun CalendarPicker(
    selected: LocalDate?,
    range: ClosedRange<LocalDate>,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalToday.current
    val language = LocalLanguage.current
    val first = range.start.monthIndex()
    val last = range.endInclusive.monthIndex()
    var shown by rememberSaveable {
        mutableIntStateOf((selected ?: today).monthIndex().coerceIn(first, last))
    }
    val year = shown / 12
    val month = shown % 12 + 1

    Column(modifier.fillMaxWidth()) {
        Stepper(
            label = "$year",
            name = Strings.year.text,
            canGoBack = first / 12 < year,
            canGoForward = last / 12 > year,
            onStep = { shown = (shown + it * 12).coerceIn(first, last) },
        )
        Stepper(
            label = DateText.month(month, language),
            name = Strings.month.text,
            canGoBack = shown > first,
            canGoForward = shown < last,
            onStep = { shown = (shown + it).coerceIn(first, last) },
        )
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            DateText.weekdays(language).forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).clearAndSetSemantics { },
                )
            }
        }

        AnimatedContent(
            targetState = shown,
            transitionSpec = {
                val side = if (targetState > initialState) 1 else -1
                slideInHorizontally(tween(GLIDE, easing = Glide)) { it * side }
                    .togetherWith(slideOutHorizontally(tween(GLIDE, easing = Glide)) { -it * side })
                    .using(SizeTransform(clip = true))
            },
            label = "month",
        ) { Month(LocalDate.of(it / 12, it % 12 + 1, 1), selected, range, today, onSelect) }
    }
}

@Composable
private fun Month(
    firstDay: LocalDate,
    selected: LocalDate?,
    range: ClosedRange<LocalDate>,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
) {
    Column {
        val blanks = firstDay.dayOfWeek.value - 1
        val weeks = (blanks + firstDay.lengthOfMonth() + 6) / 7
        for (week in 0 until weeks) {
            Row(Modifier.fillMaxWidth()) {
                for (weekday in 0 until 7) {
                    val day = week * 7 + weekday - blanks + 1
                    Box(Modifier.weight(1f).height(48.dp), contentAlignment = Alignment.Center) {
                        if (day in 1..firstDay.lengthOfMonth()) {
                            val date = firstDay.withDayOfMonth(day)
                            Day(
                                date = date,
                                selected = date == selected,
                                isToday = date == today,
                                enabled = date in range,
                                onClick = { onSelect(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(
    date: LocalDate,
    selected: Boolean,
    isToday: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val description = date.text
    val grown by animateFloatAsState(
        if (selected) 1f else 0f,
        if (selected) spring(dampingRatio = 0.55f, stiffness = 520f) else tween(110),
        label = "chosen day",
    )
    Box(
        modifier = Modifier
            .size(46.dp)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null, // the diamond growing is the answer to the tap
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { contentDescription = description }
            .drawBehind {
                if (isToday) drawPath(diamond(size.minDimension * 0.94f), colors.onSurface, style = Stroke(2.dp.toPx()))
                if (grown > 0f) drawPath(diamond(size.minDimension * grown), colors.onSurface)
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "${date.dayOfMonth}",
            style = MaterialTheme.typography.labelMedium,
            color = when {
                selected -> colors.background
                enabled -> colors.onSurface
                else -> colors.onSurface.copy(alpha = 0.36f)
            },
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}

private fun DrawScope.diamond(across: Float) = Path().apply {
    moveTo(center.x, center.y - across / 2)
    lineTo(center.x + across / 2, center.y)
    lineTo(center.x, center.y + across / 2)
    lineTo(center.x - across / 2, center.y)
    close()
}

@Composable
private fun Stepper(
    label: String,
    name: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onStep: (Int) -> Unit,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        StepButton(R.drawable.ic_chevron_left, "${Strings.previous.text}: $name", canGoBack) { onStep(-1) }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        StepButton(R.drawable.ic_chevron_right, "${Strings.next.text}: $name", canGoForward) { onStep(1) }
    }
}

@Composable
private fun StepButton(@DrawableRes icon: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(painterResource(icon), description)
    }
}
