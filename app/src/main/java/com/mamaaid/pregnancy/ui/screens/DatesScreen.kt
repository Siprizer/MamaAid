/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.Pregnancy
import com.mamaaid.pregnancy.ui.components.CalendarPicker
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.Page
import com.mamaaid.pregnancy.ui.components.PageHeader
import com.mamaaid.pregnancy.ui.components.ScreenPadding
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with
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
    var kind by rememberSaveable { mutableStateOf(initial) }
    var pickedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmRemove by rememberSaveable { mutableStateOf(false) }

    Page {
        PageHeader(Strings.datesTitle.text, onBack = onDone)
        Text(
            Strings.datesBody.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 12.dp),
        )

        Column(Modifier.selectableGroup()) {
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
                    onClick = {
                        if (kind != option) {
                            kind = option
                            pickedDay = null
                        }
                    },
                )
                AnimatedVisibility(kind == option) {
                    val range = option.range(today)
                    val date = pickedDay?.let(LocalDate::ofEpochDay) ?: saved?.takeIf { it in range }
                    Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 16.dp)) {
                        CalendarPicker(date, range, onSelect = { pickedDay = it.toEpochDay() })
                        Button(
                            onClick = {
                                date?.let { profile.save(option, it) }
                                onDone()
                            },
                            enabled = date != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .padding(top = 12.dp)
                                .heightIn(min = 52.dp),
                        ) {
                            Text(if (date == null) Strings.save.text else "${Strings.save.text}: ${date.text}")
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        if (profile.dueDate != null || profile.birthDate != null) {
            Spacer(Modifier.height(16.dp))
            TextButton(
                onClick = { confirmRemove = true },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.padding(horizontal = 8.dp),
            ) { Text(Strings.removeDates.text) }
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
                TextButton(
                    onClick = {
                        confirmRemove = false
                        profile.clearAll()
                        onDone()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(remove) }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text(cancel) } },
        )
    }
}

private fun ProfileStore.save(kind: DateKind, date: LocalDate) = when (kind) {
    DateKind.DUE -> savePregnancy(date)
    DateKind.LAST_PERIOD -> savePregnancy(Pregnancy.dueDateFromLastPeriod(date))
    DateKind.BIRTH -> saveBirth(date)
}

@Composable
private fun DateOption(title: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(horizontal = ScreenPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
