/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.MotherContent
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.Tip
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.domain.Pregnancy
import com.mamaaid.pregnancy.domain.Stage
import com.mamaaid.pregnancy.domain.Trimester
import com.mamaaid.pregnancy.ui.components.DangerSignsLink
import com.mamaaid.pregnancy.ui.components.Expandable
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.Page
import com.mamaaid.pregnancy.ui.components.PageHeader
import com.mamaaid.pregnancy.ui.components.ScreenPadding
import com.mamaaid.pregnancy.ui.components.SectionTitle
import com.mamaaid.pregnancy.ui.components.TipRow
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with

@Composable
fun MotherScreen(profile: ProfileStore, onOpenDangerSigns: () -> Unit) {
    val stage = Pregnancy.stage(profile.dueDate, profile.birthDate, LocalToday.current)
    val current: Trimester? = when (stage) {
        is Stage.Pregnant -> stage.trimester
        is Stage.PastDue -> Trimester.THIRD
        else -> null
    }

    Page {
        PageHeader(Strings.motherTitle.text)

        Text(
            Strings.everyDay.text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = ScreenPadding),
        )
        Text(
            MotherContent.everyDay.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = ScreenPadding).padding(top = 4.dp, bottom = 16.dp),
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Trimester.entries.forEach { trimester ->
            val isCurrent = trimester == current
            // Adding a date opens the stage she is in, even if she had been on this tab before.
            key(trimester, isCurrent) {
                StageSection(
                    title = Strings.trimesters.getValue(trimester).text,
                    subtitle = Strings.trimesterWeeks.getValue(trimester).text,
                    isCurrent = isCurrent,
                    tips = MotherContent.tips.getValue(trimester),
                )
            }
        }
        val isAfterBirth = stage is Stage.Born
        key("after birth", isAfterBirth) {
            StageSection(
                title = Strings.afterBirth.text,
                subtitle = Strings.afterBirthWeeks.text,
                isCurrent = isAfterBirth,
                tips = MotherContent.afterBirth,
            )
        }

        // Clinic visits before the birth are no use to a mother whose baby is here.
        if (stage !is Stage.Born) ClinicVisits(stage, profile)

        Spacer(Modifier.height(24.dp))
        DangerSignsLink(onOpenDangerSigns)
    }
}

@Composable
private fun StageSection(title: String, subtitle: String, isCurrent: Boolean, tips: List<Tip>) {
    var expanded by rememberSaveable { mutableStateOf(isCurrent) }
    Expandable(
        expanded = expanded,
        onToggle = { expanded = !expanded },
        title = {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (isCurrent) "$subtitle. ${Strings.youAreHere.text}" else subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    ) {
        Column(Modifier.padding(bottom = 12.dp)) {
            tips.forEach { TipRow(it.kind, it.text) }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun ClinicVisits(stage: Stage, profile: ProfileStore) {
    SectionTitle(Strings.clinicVisits.text)
    Text(
        MotherContent.clinicIntro.text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 12.dp),
    )
    val dueDate = profile.dueDate
    val next = (stage as? Stage.Pregnant)?.let { Pregnancy.nextClinicVisit(it.weeks, profile.doneVisits) }

    Pregnancy.CLINIC_VISIT_WEEKS.forEachIndexed { index, week ->
        val number = index + 1
        val done = "$number" in profile.doneVisits
        val isNext = number == next
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isNext) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent)
                .toggleable(value = done, role = Role.Checkbox) { profile.setVisitDone(number, it) }
                .heightIn(min = 60.dp)
                .padding(horizontal = ScreenPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = done, onCheckedChange = null)
            Spacer(Modifier.width(16.dp))
            Column {
                val color = if (isNext) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface
                Text(
                    Strings.visitNumber.with(number),
                    style = MaterialTheme.typography.titleSmall,
                    color = color,
                )
                Text(
                    text = if (dueDate == null) {
                        Strings.byWeek.with(week)
                    } else {
                        Strings.byWeekAndDate.with(week, Pregnancy.dateOfWeek(dueDate, week).text)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = color,
                )
            }
        }
    }
}
