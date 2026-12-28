/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.MotherContent
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.Tip
import com.mamaaid.pregnancy.content.VaccineContent
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.domain.Pregnancy
import com.mamaaid.pregnancy.domain.Stage
import com.mamaaid.pregnancy.domain.Trimester
import com.mamaaid.pregnancy.domain.Vaccines
import com.mamaaid.pregnancy.domain.VisitStatus
import com.mamaaid.pregnancy.ui.beads.BeadTick
import com.mamaaid.pregnancy.ui.beads.Glass
import com.mamaaid.pregnancy.ui.beads.Necklace
import com.mamaaid.pregnancy.ui.components.BandedButton
import com.mamaaid.pregnancy.ui.components.BigNumber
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
import com.mamaaid.pregnancy.ui.components.TextLink
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.shortText
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with
import com.mamaaid.pregnancy.ui.theme.LightFields
import com.mamaaid.pregnancy.ui.theme.LocalFields
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    profile: ProfileStore,
    onEditDates: () -> Unit,
    onBabyBorn: () -> Unit,
    onOpenMother: () -> Unit,
    onOpenChild: () -> Unit,
    onOpenDangerSigns: () -> Unit,
) {
    val fields = LocalFields.current
    val stage = Pregnancy.stage(profile.dueDate, profile.birthDate, LocalToday.current)

    FieldPage(
        field = if (stage is Stage.Born) fields.child else fields.home,
        header = { Hero(stage, profile, onEditDates, onBabyBorn) },
    ) {
        DangerBand("home", onOpenDangerSigns)
        if (stage is Stage.Pregnant) Section(Modifier.clipToBounds()) { NextClinicVisit(stage, profile) }
        NextVaccines(profile, onOpenChild)
        Section {
            Heading(Strings.goodToKnow.text)
            Text(
                tipFor(stage).text.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = Edge),
            )
            TextLink(Strings.moreForStage.text, onOpenMother, Modifier.padding(horizontal = Edge))
        }
    }
}

/** A photo with a string of beads around it, and in words what the beads count. */
@Composable
private fun Hero(stage: Stage, profile: ProfileStore, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    val screen = LocalConfiguration.current
    val largeText = LocalDensity.current.fontScale > 1.3f
    // As large as it can be with the danger signs still on the first screen
    val words = when {
        stage is Stage.PastDue -> 530
        stage == Stage.Unknown -> 470
        stage is Stage.Pregnant && stage.weeks >= 36 -> 446
        else -> 384
    }
    val size = (screen.screenHeightDp - words)
        .coerceIn(168, if (largeText) 210 else 312)
        .coerceAtMost(screen.screenWidthDp - 40)

    Column(Modifier.fillMaxWidth()) {
        TopRow(Strings.appName.text)
        if (screen.screenWidthDp >= 560) {
            Row(
                Modifier.padding(horizontal = Edge).padding(top = 4.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                StageNecklace(stage, profile, size.coerceAtMost(280).dp)
                Column(Modifier.weight(1f)) { StageWords(stage, onEditDates, onBabyBorn, stacked = true) }
            }
        } else {
            StageNecklace(stage, profile, size.dp, Modifier.align(Alignment.CenterHorizontally))
            Column(Modifier.padding(horizontal = Edge).padding(top = 14.dp, bottom = 12.dp)) {
                StageWords(stage, onEditDates, onBabyBorn)
            }
        }
    }
}

/** One bead for each week of the pregnancy, and later one for each vaccine. */
@Composable
private fun StageNecklace(stage: Stage, profile: ProfileStore, size: Dp, modifier: Modifier = Modifier) {
    val fields = LocalFields.current
    val dark = fields != LightFields
    if (stage is Stage.Born) {
        val schedule = Vaccines.schedule(profile.malariaOffered)
        val doses = schedule.values.flatten()
        val visits = schedule.values.flatMapIndexed { visit, given -> given.map { visit } }
        val given = doses.indices.filter { doses[it].id in profile.givenDoses }.toSet()
        Necklace(
            strung = given,
            total = doses.size,
            next = doses.indices.firstOrNull { it !in given },
            glass = { Glass.forVisit(visits[it]) },
            photo = painterResource(R.drawable.baby),
            description = Strings.dosesGiven.with(given.size, doses.size),
            size = size,
            background = fields.child,
            modifier = modifier,
            dim = dark,
        )
        return
    }
    val weeks = when (stage) {
        is Stage.Pregnant -> stage.weeks.coerceAtMost(Pregnancy.TERM_WEEKS)
        is Stage.PastDue -> Pregnancy.TERM_WEEKS
        else -> 0
    }
    Necklace(
        strung = (0 until weeks).toSet(),
        total = Pregnancy.TERM_WEEKS,
        next = weeks,
        glass = { Glass.forWeek(it + 1) },
        photo = painterResource(R.drawable.mother_and_baby),
        description = Strings.weeksProgress.with(weeks, Pregnancy.TERM_WEEKS),
        size = size,
        background = fields.home,
        modifier = modifier,
        dim = dark,
    )
}

@Composable
private fun StageWords(
    stage: Stage,
    onEditDates: () -> Unit,
    onBabyBorn: () -> Unit,
    stacked: Boolean = false,
) {
    when (stage) {
        Stage.Unknown -> AskForDate(onEditDates)
        is Stage.Pregnant -> PregnantSummary(stage, stacked, onEditDates, onBabyBorn)
        is Stage.PastDue -> PastDueSummary(stage, onEditDates, onBabyBorn)
        is Stage.Born -> BornSummary(stage, stacked, onEditDates)
    }
}

@Composable
private fun HeroButton(label: String, onClick: () -> Unit) {
    val fields = LocalFields.current
    BandedButton(label, onClick, container = fields.onField, content = fields.home)
}

@Composable
private fun AskForDate(onEditDates: () -> Unit) {
    Text(Strings.whenDue.text, style = MaterialTheme.typography.headlineLarge)
    Spacer(Modifier.height(6.dp))
    Text(Strings.whenDueBody.text, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(14.dp))
    HeroButton(Strings.addDate.text, onEditDates)
    Spacer(Modifier.height(8.dp))
}

/** A big number beside what it counts, or above it where space is narrow. Read out as one phrase. */
@Composable
private fun BigCount(count: Int, label: String, stacked: Boolean) {
    if (stacked) {
        Column(Modifier.semantics(mergeDescendants = true) { }) {
            CapFontScale(1.15f) { BigNumber("$count", MaterialTheme.typography.displayLarge) }
            Spacer(Modifier.height(12.dp))
            Text(label, style = MaterialTheme.typography.headlineMedium)
        }
        return
    }
    Row(
        Modifier.semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CapFontScale(1.15f) { BigNumber("$count", MaterialTheme.typography.displayMedium) }
        Text(label, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f, fill = false))
    }
}

/** A line of news, and the date beside it. The date is what she would want to change, so she taps that. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewsAndDate(news: String?, date: String, onEditDates: () -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (news != null) {
            Text(
                news,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.alignByBaseline().padding(vertical = 11.dp).padding(end = 16.dp),
            )
        }
        TextLink(date, onEditDates, Modifier.alignByBaseline())
    }
}

@Composable
private fun PregnantSummary(
    stage: Stage.Pregnant,
    stacked: Boolean,
    onEditDates: () -> Unit,
    onBabyBorn: () -> Unit,
) {
    BigCount(stage.weeks, (if (stage.weeks == 1) Strings.weekPregnant else Strings.weeksPregnant).text, stacked)
    NewsAndDate(
        news = when {
            stage.weeks >= 39 -> Strings.anyDay.text
            stage.weeksToGo == 1 -> Strings.oneWeekToGo.text
            else -> Strings.weeksToGo.with(stage.weeksToGo)
        },
        date = Strings.dueOn.with(stage.dueDate.shortText),
        onEditDates = onEditDates,
    )
    if (stage.weeks >= 36) {
        HeroButton(Strings.babyIsBorn.text, onBabyBorn)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PastDueSummary(stage: Stage.PastDue, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    Text(Strings.dueDatePassed.text, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(6.dp))
    Text(
        (if (stage.urgent) Strings.pastDueUrgent else Strings.pastDueSoon).text,
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(Modifier.height(14.dp))
    HeroButton(Strings.babyIsBorn.text, onBabyBorn)
    TextLink(Strings.changeDate.text, onEditDates)
}

@Composable
private fun BornSummary(stage: Stage.Born, stacked: Boolean, onEditDates: () -> Unit) {
    BigCount(stage.age.count, Strings.age(stage.age).text, stacked)
    NewsAndDate(news = null, date = Strings.bornOn.with(stage.birthDate.shortText), onEditDates = onEditDates)
}

/** Tick the visit here. Its bead rolls in, and then the next visit takes its place. */
@Composable
private fun NextClinicVisit(stage: Stage.Pregnant, profile: ProfileStore) {
    val next = Pregnancy.nextClinicVisit(stage.weeks, profile.doneVisits)
    var shown by remember { mutableStateOf(next) }
    LaunchedEffect(next) {
        if (next != shown) {
            delay(1100)
            shown = next
        }
    }
    val haptics = LocalHapticFeedback.current

    AnimatedContent(
        targetState = shown,
        transitionSpec = {
            slideInHorizontally(spring(0.86f, 260f)) { it }
                .togetherWith(slideOutHorizontally(spring(0.86f, 260f)) { -it })
        },
        label = "next visit",
    ) { visit ->
        if (visit == null) return@AnimatedContent
        val done = "$visit" in profile.doneVisits
        RailRow(
            modifier = Modifier.toggleable(value = done, role = Role.Checkbox) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                profile.setVisitDone(visit, it)
            },
            rail = { BeadTick(done, Glass.forVisit(visit - 1), RowBead, RailWidth, RowHeight, isNext = true) },
        ) {
            Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 9.dp, bottom = 9.dp)) {
                Text(Strings.clinicVisitNumber.with(visit), style = MaterialTheme.typography.titleLarge)
                val date = Pregnancy.dateOfWeek(stage.dueDate, Pregnancy.CLINIC_VISIT_WEEKS[visit - 1])
                Text(Strings.before.with(date.shortText), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun NextVaccines(profile: ProfileStore, onOpenChild: () -> Unit) {
    val birth = profile.birthDate ?: return
    val schedule = Vaccines.schedule(profile.malariaOffered)
    val visit = Vaccines.nextVisit(schedule, profile.givenDoses) ?: return
    val status = Vaccines.status(visit, schedule.getValue(visit), birth, profile.givenDoses, LocalToday.current)
    val name = VaccineContent.visits.getValue(visit).text
    val date = visit.dateFor(birth).shortText
    Section(Modifier.clickable(role = Role.Button, onClick = onOpenChild)) {
        Heading(Strings.nextVaccines.text)
        Text(
            text = if (status == VisitStatus.UPCOMING) {
                "$name, $date"
            } else {
                "$name, $date. ${Strings.statuses.getValue(status).text}."
            },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = Edge),
        )
        TextLink(Strings.openList.text, onOpenChild, Modifier.padding(horizontal = Edge))
    }
}

/** One thing that matters now. It changes every week. */
private fun tipFor(stage: Stage): Tip {
    val (tips, turn) = when (stage) {
        Stage.Unknown -> MotherContent.tips.getValue(Trimester.FIRST) to 4
        is Stage.Pregnant -> MotherContent.tips.getValue(stage.trimester) to stage.weeks
        is Stage.PastDue -> MotherContent.tips.getValue(Trimester.THIRD) to 0
        is Stage.Born -> MotherContent.afterBirth to stage.age.count
    }
    return tips[turn % tips.size]
}
