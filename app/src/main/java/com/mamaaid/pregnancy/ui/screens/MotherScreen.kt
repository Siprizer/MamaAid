/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.MotherContent
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.Tip
import com.mamaaid.pregnancy.content.TipKind
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.domain.Pregnancy
import com.mamaaid.pregnancy.domain.Stage
import com.mamaaid.pregnancy.domain.Trimester
import com.mamaaid.pregnancy.ui.beads.BeadTick
import com.mamaaid.pregnancy.ui.beads.Glass
import com.mamaaid.pregnancy.ui.components.CapFontScale
import com.mamaaid.pregnancy.ui.components.DangerBand
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.Heading
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.RailRow
import com.mamaaid.pregnancy.ui.components.RailWidth
import com.mamaaid.pregnancy.ui.components.RowBead
import com.mamaaid.pregnancy.ui.components.RowHeight
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.shortText
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with
import com.mamaaid.pregnancy.ui.theme.LocalFields

/** The three trimesters, then the time after the birth. */
private const val AFTER_BIRTH = 3

@Composable
fun MotherScreen(profile: ProfileStore, onOpenDangerSigns: () -> Unit) {
    val stage = Pregnancy.stage(profile.dueDate, profile.birthDate, LocalToday.current)
    val current = when (stage) {
        Stage.Unknown -> null
        is Stage.Pregnant -> stage.trimester.ordinal
        is Stage.PastDue -> Trimester.THIRD.ordinal
        is Stage.Born -> AFTER_BIRTH
    }

    // Adding a date opens the stage she is in, even if she had been on this page before.
    key(current) {
        var selected by rememberSaveable { mutableIntStateOf(current ?: 0) }
        FieldPage(
            field = LocalFields.current.mother,
            header = {
                Column {
                    TopRow(Strings.motherTitle.text)
                    StageTabs(selected) { selected = it }
                }
            },
        ) {
            Section(Modifier.clipToBounds()) {
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                        val side = if (targetState > initialState) 1 else -1
                        slideInHorizontally(spring(0.86f, 360f)) { it * side }
                            .togetherWith(slideOutHorizontally(spring(0.86f, 360f)) { -it * side })
                            .using(SizeTransform(clip = false) { _, _ -> spring(Spring.DampingRatioNoBouncy, 500f) })
                    },
                    label = "stage",
                ) { index -> StagePanel(index, isCurrent = index == current) }
            }
            // Visits before the birth are no use to a mother whose baby is here.
            if (stage !is Stage.Born) ClinicVisits(stage, profile)
            Spacer(Modifier.height(32.dp))
            DangerBand("mother", onOpenDangerSigns)
        }
    }
}

/** Folder tabs. The open one is joined to the page below, and slides across to the one you tap. */
@Composable
private fun StageTabs(selected: Int, onSelect: (Int) -> Unit) {
    val position by animateFloatAsState(selected.toFloat(), spring(0.82f, 420f), label = "folder")
    val paper = MaterialTheme.colorScheme.background
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(top = 6.dp)
            .clipToBounds()
            .drawBehind {
                val tab = size.width / 4
                val corner = 10.dp.toPx()
                drawRoundRect(
                    paper,
                    topLeft = Offset(position * tab, 0f),
                    size = Size(tab, size.height + corner),
                    cornerRadius = CornerRadius(corner),
                )
            }
            .selectableGroup(),
    ) {
        for (index in 0..AFTER_BIRTH) {
            val trimester = Trimester.entries.getOrNull(index)
            Column(
                Modifier
                    .weight(1f)
                    .selectable(
                        selected = index == selected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null, // the folder tab sliding over is the answer to the tap
                        role = Role.Tab,
                        onClick = { onSelect(index) },
                    )
                    .heightIn(min = 72.dp)
                    .padding(top = 13.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CapFontScale(1.15f) {
                    if (trimester != null) {
                        val last = minOf(trimester.weeks.last, Pregnancy.TERM_WEEKS)
                        Text("${maxOf(trimester.weeks.first, 1)}–$last", style = MaterialTheme.typography.titleMedium)
                    } else {
                        Icon(painterResource(R.drawable.ic_child), null, Modifier.size(25.dp))
                    }
                    Text(
                        (trimester?.let(Strings.trimesterShort::getValue) ?: Strings.afterBirthShort).text,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun StagePanel(index: Int, isCurrent: Boolean) {
    val trimester = Trimester.entries.getOrNull(index)
    val tips = trimester?.let(MotherContent.tips::getValue) ?: MotherContent.afterBirth
    Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
        Text(
            (trimester?.let(Strings.trimesters::getValue) ?: Strings.afterBirth).text,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = Edge).semantics { heading() },
        )
        if (isCurrent) {
            Text(
                Strings.youAreHere.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Edge),
            )
        }
        Spacer(Modifier.height(20.dp))
        // One picture for each subject, not one for each line
        tips.groupBy(Tip::kind).forEach { (kind, group) -> TipGroup(kind, group) }
        TipGroup(null, listOf(Tip(TipKind.FOOD, MotherContent.everyDay)))
    }
}

@Composable
private fun TipGroup(kind: TipKind?, tips: List<Tip>) {
    Row(Modifier.fillMaxWidth().padding(horizontal = Edge).padding(bottom = 14.dp)) {
        Box(Modifier.width(44.dp)) {
            if (kind != null) {
                Icon(painterResource(iconFor(kind)), null, Modifier.size(28.dp), tint = LocalContentColor.current)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                (kind?.let(Strings.tipKinds::getValue) ?: Strings.everyDay).text,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            tips.forEach {
                Text(
                    it.text.text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            }
        }
    }
}

private fun iconFor(kind: TipKind): Int = when (kind) {
    TipKind.FOOD -> R.drawable.ic_food
    TipKind.WATER -> R.drawable.ic_water
    TipKind.REST -> R.drawable.ic_rest
    TipKind.MEDICINE -> R.drawable.ic_medicine
    TipKind.BODY -> R.drawable.ic_body
    TipKind.PLAN -> R.drawable.ic_plan
    TipKind.CLINIC -> R.drawable.ic_clinic
    TipKind.BABY -> R.drawable.ic_child
}

@Composable
private fun ClinicVisits(stage: Stage, profile: ProfileStore) {
    val fields = LocalFields.current
    val haptics = LocalHapticFeedback.current
    val dueDate = profile.dueDate
    val next = (stage as? Stage.Pregnant)?.let { Pregnancy.nextClinicVisit(it.weeks, profile.doneVisits) }

    Section {
        Heading(Strings.clinicVisits.text)
        Text(
            "${MotherContent.clinicIntro.text} ${Strings.tapWhenDone.text}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = Edge).padding(bottom = 18.dp),
        )
        Pregnancy.CLINIC_VISIT_WEEKS.forEachIndexed { index, week ->
            val number = index + 1
            val done = "$number" in profile.doneVisits
            val isNext = number == next
            val glow by animateFloatAsState(if (isNext) 1f else 0f, tween(350), label = "next")
            RailRow(
                modifier = Modifier
                    .background(fields.home.copy(alpha = glow))
                    .toggleable(value = done, role = Role.Checkbox) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        profile.setVisitDone(number, it)
                    },
                rail = { BeadTick(done, Glass.forVisit(index), RowBead, RailWidth, RowHeight, isNext = isNext) },
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 9.dp)) {
                    val color = if (isNext) fields.onField else Color.Unspecified
                    Text(
                        Strings.visitNumber.with(number),
                        style = MaterialTheme.typography.titleLarge,
                        color = color,
                    )
                    Text(
                        text = if (dueDate == null) {
                            Strings.byWeek.with(week)
                        } else {
                            Strings.byWeekAndDate.with(week, Pregnancy.dateOfWeek(dueDate, week).shortText)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = color,
                    )
                }
            }
        }
    }
}
