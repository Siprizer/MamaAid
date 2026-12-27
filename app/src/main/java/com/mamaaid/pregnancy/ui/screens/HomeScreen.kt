/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import com.mamaaid.pregnancy.ui.components.ClothProgress
import com.mamaaid.pregnancy.ui.components.DangerSignsLink
import com.mamaaid.pregnancy.ui.components.LinkCard
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.Page
import com.mamaaid.pregnancy.ui.components.PageHeader
import com.mamaaid.pregnancy.ui.components.ScreenPadding
import com.mamaaid.pregnancy.ui.components.SectionTitle
import com.mamaaid.pregnancy.ui.components.TipRow
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with

@Composable
fun HomeScreen(
    profile: ProfileStore,
    onEditDates: () -> Unit,
    onBabyBorn: () -> Unit,
    onOpenMother: () -> Unit,
    onOpenChild: () -> Unit,
    onOpenDangerSigns: () -> Unit,
) {
    val today = LocalToday.current
    val stage = Pregnancy.stage(profile.dueDate, profile.birthDate, today)

    Page {
        PageHeader(Strings.appName.text)
        Hero(stage, onEditDates, onBabyBorn)
        HomeCloth(stage, profile)
        Spacer(Modifier.height(20.dp))

        DangerSignsLink(onOpenDangerSigns)

        if (stage is Stage.Pregnant) NextClinicVisit(stage, profile, onOpenMother)
        NextVaccines(profile, onOpenChild)

        SectionTitle(Strings.goodToKnow.text)
        tipsFor(stage).forEach { TipRow(it.kind, it.text) }
    }
}

/** Keeps the baby in view when the photo is cropped narrow. */
private val PHOTO_FOCUS = BiasAlignment(horizontalBias = 0.35f, verticalBias = 0f)

@Composable
private fun Hero(stage: Stage, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    // Large text and small phones need the room more than the photo does.
    val tight = LocalDensity.current.fontScale > 1.3f || LocalConfiguration.current.screenWidthDp < 340
    // The photo is as tall as the text beside it, so it always meets the cloth below.
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 236.dp)
            .height(IntrinsicSize.Min),
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(start = ScreenPadding, end = 12.dp, top = 4.dp, bottom = 12.dp),
        ) {
            when (stage) {
                Stage.Unknown -> AskForDate(onEditDates)
                is Stage.Pregnant -> PregnantSummary(stage, onEditDates, onBabyBorn)
                is Stage.PastDue -> PastDueSummary(stage, onEditDates, onBabyBorn)
                is Stage.Born -> BornSummary(stage, onEditDates)
            }
        }
        Box(
            Modifier
                .width(if (tight) 112.dp else 156.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 28.dp)),
        ) {
            Image(
                painter = painterResource(R.drawable.background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = PHOTO_FOCUS,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun AskForDate(onEditDates: () -> Unit) {
    Text(Strings.whenDue.text, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(8.dp))
    Text(Strings.whenDueBody.text, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(16.dp))
    Button(onClick = onEditDates) { Text(Strings.addDate.text) }
}

/** A big number with what it counts, read out as one phrase. */
@Composable
private fun BigCount(count: Int, label: String) {
    Column(Modifier.semantics(mergeDescendants = true) { }) {
        Text("$count", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun PregnantSummary(stage: Stage.Pregnant, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    val label = if (stage.weeks == 1) Strings.weekPregnant else Strings.weeksPregnant
    BigCount(stage.weeks, label.text)
    Spacer(Modifier.height(6.dp))
    Text(
        text = when {
            stage.weeks >= 39 -> Strings.anyDay.text
            stage.weeksToGo == 1 -> Strings.oneWeekToGo.text
            else -> Strings.weeksToGo.with(stage.weeksToGo)
        },
        style = MaterialTheme.typography.bodyLarge,
    )
    Text(
        Strings.dueOn.with(stage.dueDate.text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (stage.weeks >= 36) {
        TextAction(Strings.babyIsBorn.text, onBabyBorn)
    } else {
        TextAction(Strings.changeDate.text, onEditDates)
    }
}

@Composable
private fun PastDueSummary(stage: Stage.PastDue, onEditDates: () -> Unit, onBabyBorn: () -> Unit) {
    Text(Strings.dueDatePassed.text, style = MaterialTheme.typography.headlineSmall)
    Spacer(Modifier.height(8.dp))
    Text(
        text = (if (stage.urgent) Strings.pastDueUrgent else Strings.pastDueSoon).text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (stage.urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.height(12.dp))
    Button(onClick = onBabyBorn) { Text(Strings.babyIsBorn.text) }
    TextAction(Strings.changeDate.text, onEditDates)
}

@Composable
private fun BornSummary(stage: Stage.Born, onEditDates: () -> Unit) {
    BigCount(stage.age.count, Strings.age(stage.age).text)
    Spacer(Modifier.height(6.dp))
    Text(
        Strings.bornOn.with(stage.birthDate.text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    TextAction(Strings.changeDate.text, onEditDates)
}

/** A text button whose words line up with the text above it. */
@Composable
private fun TextAction(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(end = 12.dp)) { Text(label) }
}

@Composable
private fun HomeCloth(stage: Stage, profile: ProfileStore) {
    if (stage is Stage.Born) {
        VaccineCloth(profile)
        return
    }
    val weeks = when (stage) {
        is Stage.Pregnant -> stage.weeks
        is Stage.PastDue -> Pregnancy.TERM_WEEKS
        else -> 0
    }
    ClothProgress(
        done = weeks,
        total = Pregnancy.TERM_WEEKS,
        columns = 10,
        description = Strings.weeksProgress.with(weeks, Pregnancy.TERM_WEEKS),
    )
}

@Composable
private fun NextClinicVisit(stage: Stage.Pregnant, profile: ProfileStore, onOpenMother: () -> Unit) {
    val visit = Pregnancy.nextClinicVisit(stage.weeks, profile.doneVisits) ?: return
    val week = Pregnancy.CLINIC_VISIT_WEEKS[visit - 1]
    Spacer(Modifier.height(12.dp))
    LinkCard(
        icon = R.drawable.ic_clinic,
        title = Strings.nextClinicVisit.text,
        body = Strings.visitNumberBefore.with(visit, Pregnancy.dateOfWeek(stage.dueDate, week).text),
        onClick = onOpenMother,
    )
}

@Composable
private fun NextVaccines(profile: ProfileStore, onOpenChild: () -> Unit) {
    val birth = profile.birthDate ?: return
    val schedule = Vaccines.schedule(profile.malariaOffered)
    val visit = Vaccines.nextVisit(schedule, profile.givenDoses) ?: return
    val status = Vaccines.status(visit, schedule.getValue(visit), birth, profile.givenDoses, LocalToday.current)
    val name = VaccineContent.visits.getValue(visit).text
    val due = status == VisitStatus.DUE || status == VisitStatus.LATE
    Spacer(Modifier.height(12.dp))
    LinkCard(
        icon = R.drawable.ic_vaccines,
        title = Strings.nextVaccines.text,
        body = if (due) "$name. ${Strings.statuses.getValue(status).text}" else "$name, ${visit.dateFor(birth).text}",
        onClick = onOpenChild,
        container = if (due) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        content = if (due) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface,
        iconTint = if (due) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary,
    )
}

/** Three tips for where she is now. They change from week to week. */
private fun tipsFor(stage: Stage): List<Tip> {
    val (tips, turn) = when (stage) {
        Stage.Unknown -> MotherContent.tips.getValue(Trimester.FIRST) to 0
        is Stage.Pregnant -> MotherContent.tips.getValue(stage.trimester) to stage.weeks
        is Stage.PastDue -> MotherContent.tips.getValue(Trimester.THIRD) to 0
        is Stage.Born -> MotherContent.afterBirth to 0
    }
    return List(3) { tips[(turn + it) % tips.size] }
}
