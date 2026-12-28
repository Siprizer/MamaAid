/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.Pregnancy
import com.mamaaid.pregnancy.ui.beads.BeadTick
import com.mamaaid.pregnancy.ui.beads.Glass
import com.mamaaid.pregnancy.ui.components.BandedButton
import com.mamaaid.pregnancy.ui.components.CalendarPicker
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.RailRow
import com.mamaaid.pregnancy.ui.components.RailWidth
import com.mamaaid.pregnancy.ui.components.RowBead
import com.mamaaid.pregnancy.ui.components.RowHeight
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TextLink
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.Unfold
import com.mamaaid.pregnancy.ui.components.shortText
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with
import com.mamaaid.pregnancy.ui.theme.LocalFields
import java.time.LocalDate

/** The three dates a mother might know. */
enum class DateKind(val title: Tr, val hint: Tr) {
    DUE(Strings.knowDueDate, Strings.knowDueDateHint),
    LAST_PERIOD(Strings.knowLastPeriod, Strings.knowLastPeriodHint),
    BIRTH(Strings.knowBirth, Strings.knowBirthHint);

    /** Only dates that could be true can be picked. */
    fun range(today: LocalDate): ClosedRange<LocalDate> = when (this) {
        DUE -> today.minusDays(21)..today.plusDays(Pregnancy.TERM_DAYS)
        LAST_PERIOD -> today.minusDays(Pregnancy.TERM_DAYS + 21)..today
        BIRTH -> today.minusYears(5)..today
    }
}

@Composable
fun DatesScreen(profile: ProfileStore, initial: DateKind?, onDone: () -> Unit) {
    val today = LocalToday.current
    val fields = LocalFields.current
    var kind by rememberSaveable { mutableStateOf(initial) }
    var pickedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }

    FieldPage(
        field = fields.home,
        bottomSpace = 0.dp,
        header = {
            Column {
                TopRow(Strings.datesTitle.text, onBack = onDone)
                Column(Modifier.padding(horizontal = Edge).padding(bottom = 22.dp)) {
                    Text(
                        Strings.datesTitle.text,
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(Strings.datesBody.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
    ) {
        Section(Modifier.selectableGroup()) {
            DateKind.entries.forEach { option ->
                val saved = when (option) {
                    DateKind.DUE -> profile.dueDate
                    DateKind.LAST_PERIOD -> null
                    DateKind.BIRTH -> profile.birthDate
                }
                DateOption(
                    title = option.title.text,
                    hint = saved?.let { Strings.savedAs.with(it.text) } ?: option.hint.text,
                    selected = kind == option,
                    glass = Glass.forVisit(option.ordinal),
                    onClick = {
                        if (kind != option) {
                            kind = option
                            pickedDay = null
                        }
                    },
                )
                Unfold(kind == option) {
                    val range = option.range(today)
                    val date = pickedDay?.let(LocalDate::ofEpochDay) ?: saved?.takeIf { it in range }
                    Column(Modifier.padding(horizontal = 12.dp).padding(top = 8.dp, bottom = 24.dp)) {
                        CalendarPicker(date, range, onSelect = { pickedDay = it.toEpochDay() })
                        BandedButton(
                            label = if (date == null) Strings.save.text else "${Strings.save.text} ${date.shortText}",
                            onClick = {
                                date?.let { profile.save(option, it) }
                                onDone()
                            },
                            enabled = date != null,
                            container = MaterialTheme.colorScheme.onBackground,
                            content = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).padding(top = 14.dp),
                        )
                    }
                }
            }
        }
        if (profile.dueDate != null || profile.birthDate != null) {
            Section(Modifier.padding(horizontal = Edge).padding(top = 20.dp)) {
                TextLink(
                    Strings.removeDates.text,
                    onClick = { confirmRemove = true },
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }

    if (confirmRemove) {
        // Read here because a dialog is its own window.
        val question = Strings.removeDatesQuestion.text
        val body = Strings.removeDatesBody.text
        val remove = Strings.remove.text
        val cancel = Strings.cancel.text
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(question, style = MaterialTheme.typography.titleLarge) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextLink(
                    remove,
                    onClick = {
                        confirmRemove = false
                        profile.clearAll()
                        onDone()
                    },
                    color = MaterialTheme.colorScheme.error,
                )
            },
            dismissButton = {
                TextLink(cancel, onClick = { confirmRemove = false }, modifier = Modifier.padding(end = 24.dp))
            },
        )
    }
}

private fun ProfileStore.save(kind: DateKind, date: LocalDate) = when (kind) {
    DateKind.DUE -> savePregnancy(date)
    DateKind.LAST_PERIOD -> savePregnancy(Pregnancy.dueDateFromLastPeriod(date))
    DateKind.BIRTH -> saveBirth(date)
}

@Composable
private fun DateOption(title: String, hint: String, selected: Boolean, glass: Glass, onClick: () -> Unit) {
    RailRow(
        modifier = Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        rail = { BeadTick(selected, glass, RowBead, RailWidth, RowHeight) },
    ) {
        Column(Modifier.heightIn(min = RowHeight).padding(horizontal = 16.dp, vertical = 9.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
