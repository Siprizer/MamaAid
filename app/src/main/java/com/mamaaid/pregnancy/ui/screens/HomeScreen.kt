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
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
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
import com.mamaaid.pregnancy.ui.cloth.ClothBand
import com.mamaaid.pregnancy.ui.cloth.Diamond
import com.mamaaid.pregnancy.ui.components.BigNumber
import com.mamaaid.pregnancy.ui.components.CapFontScale
import com.mamaaid.pregnancy.ui.components.DangerBand
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.Heading
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.PointedButton
import com.mamaaid.pregnancy.ui.components.RailRow
import com.mamaaid.pregnancy.ui.components.RailWidth
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TextLink
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.shortText
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with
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
    val scroll = rememberScrollState()

    FieldPage(
        field = if (stage is Stage.Born) fields.child else fields.home,
        scroll = scroll,
        header = { Hero(stage, scroll, onEditDates, onBabyBorn) },
    ) {
        HomeCloth(stage, profile)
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

/** Width of the picture of mother and baby, for a height of 1. */
private const val MOTHER_SHAPE = 604f / 981f

/** The mother and baby stand behind the cloth, and sink a little behind it as the page scrolls. */
@Composable
private fun BoxScope.Hero(
    stage: Stage,
    scroll: ScrollState,
    onEditDates: () -> Unit,
    onBabyBorn: () -> Unit,
) {
    val screen = LocalConfiguration.current.screenWidthDp
    val largeText = LocalDensity.current.fontScale > 1.3f
    val narrow = screen < 350
    Box(Modifier.matchParentSize().clipToBounds()) {
        Image(
            painter = painterResource(R.drawable.mother),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(if (largeText) 236.dp else if (narrow) 286.dp else 308.dp)
                // Without this, sharper screens would draw her smaller and leave a gap under her.
                .aspectRatio(MOTHER_SHAPE, matchHeightConstraintsFirst = true)
                // Her shoulder goes past the edge on a phone. On a tablet there is room for all of her.
                .offset(x = if (screen < 600) 24.dp else (-8).dp, y = if (narrow) 28.dp else 16.dp)
                .graphicsLayer { translationY = scroll.value * 0.28f },
        )
    }
    Column(Modifier.fillMaxWidth().heightIn(min = 340.dp)) {
        TopRow(Strings.appName.text)
        Column(
            Modifier
                // With large text she stands below the words, so nothing is covered.
                .padding(start = Edge, end = Edge, bottom = if (largeText) 72.dp else 20.dp)
                .widthIn(max = if (largeText) 420.dp else if (narrow) 178.dp else 192.dp),
        ) {
            when (stage) {
                Stage.Unknown -> AskForDate(onEditDates)
                is Stage.Pregnant -> PregnantSummary(stage, onEditDates, onBabyBorn)
                is Stage.PastDue -> PastDueSummary(stage, onEditDates, onBabyBorn)
                is Stage.Born -> BornSummary(stage, onEditDates)
            }
        }
    }
}

/** Body text in the hero stays clear of her elbow, which reaches further left than her head. */
@Composable
private fun HeroText(text: String) {
    val largeText = LocalDensity.current.fontScale > 1.3f
    val narrow = LocalConfiguration.current.screenWidthDp < 350
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.widthIn(max = if (largeText) 236.dp else if (narrow) 146.dp else 168.dp),
    )
}

/** Wraps before it can reach her arm. */
@Composable
private fun HeroButton(label: String, onClick: () -> Unit) {
    val fields = LocalFields.current
    val roomy = LocalDensity.current.fontScale > 1.3f
    val narrow = LocalConfiguration.current.screenWidthDp < 350
    PointedButton(
        label,
        onClick,
        container = fields.onField,
        content = fields.home,
        modifier = Modifier.widthIn(max = if (roomy) 236.dp else if (narrow) 142.dp else 166.dp),
    )
}

@Composable
private fun AskForDate(onEditDates: () -> Unit) {
    Spacer(Modifier.height(10.dp))
    Text(Strings.whenDue.text, style = MaterialTheme.typography.headlineLarge)
    Spacer(Modifier.height(12.dp))
    HeroText(Strings.whenDueBody.text)
    Spacer(Modifier.height(18.dp))
    HeroButton(Strings.addDate.text, onEditDates)
}

/** A big number with what it counts, read out as one phrase. */
@Composable
private fun BigCount(count: Int, label: String) {
    Column(Modifier.semantics(mergeDescendants = true) { }) {
        Spacer(Modifier.height(18.dp))
        CapFontScale(1.15f) { BigNumber("$count", MaterialTheme.typography.displayLarge) }
        Spacer(Modifier.height(14.dp))
        Text(label, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun PregnantSummary(stage: Stage.Pregnant, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    BigCount(stage.weeks, (if (stage.weeks == 1) Strings.weekPregnant else Strings.weeksPregnant).text)
    Spacer(Modifier.height(10.dp))
    HeroText(
        when {
            stage.weeks >= 39 -> Strings.anyDay.text
            stage.weeksToGo == 1 -> Strings.oneWeekToGo.text
            else -> Strings.weeksToGo.with(stage.weeksToGo)
        },
    )
    // The date is what she would want to change, so the date is what she taps.
    TextLink(Strings.dueOn.with(stage.dueDate.shortText), onEditDates)
    if (stage.weeks >= 36) {
        HeroButton(Strings.babyIsBorn.text, onBabyBorn)
    }
}

@Composable
private fun PastDueSummary(stage: Stage.PastDue, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    Text(Strings.dueDatePassed.text, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(10.dp))
    HeroText((if (stage.urgent) Strings.pastDueUrgent else Strings.pastDueSoon).text)
    Spacer(Modifier.height(14.dp))
    HeroButton(Strings.babyIsBorn.text, onBabyBorn)
    TextLink(Strings.changeDate.text, onEditDates)
}

@Composable
private fun BornSummary(stage: Stage.Born, onEditDates: () -> Unit) {
    BigCount(stage.age.count, Strings.age(stage.age).text)
    Spacer(Modifier.height(4.dp))
    TextLink(Strings.bornOn.with(stage.birthDate.shortText), onEditDates)
}

/** One diamond for each week. Every strip is four weeks. */
@Composable
private fun HomeCloth(stage: Stage, profile: ProfileStore) {
    if (stage is Stage.Born) {
        val doses = Vaccines.schedule(profile.malariaOffered).values.flatten()
        val given = doses.indices.filter { doses[it].id in profile.givenDoses }.toSet()
        val rows = if (doses.size % 3 == 0) 3 else 2
        ClothBand(
            woven = given,
            strips = doses.size / rows,
            rows = rows,
            next = doses.indices.firstOrNull { it !in given },
            description = Strings.dosesGiven.with(given.size, doses.size),
        )
        return
    }
    val weeks = when (stage) {
        is Stage.Pregnant -> stage.weeks
        is Stage.PastDue -> Pregnancy.TERM_WEEKS
        else -> 0
    }
    ClothBand(
        woven = (0 until weeks).toSet(),
        strips = 10,
        rows = 4,
        next = weeks,
        description = Strings.weeksProgress.with(weeks, Pregnancy.TERM_WEEKS),
    )
}

/** Tick the visit here. Its diamond is woven, and then the next visit takes its place. */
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
            strip = visit - 1,
            modifier = Modifier.toggleable(value = done, role = Role.Checkbox) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                profile.setVisitDone(visit, it)
            },
            rail = { Diamond(done, strip = visit - 1, size = RailWidth, isNext = true) },
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 9.dp)) {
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
