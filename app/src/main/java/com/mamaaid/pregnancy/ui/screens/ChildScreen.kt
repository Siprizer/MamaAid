/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.R
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.VaccineContent
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.domain.Dose
import com.mamaaid.pregnancy.domain.VaccineKind
import com.mamaaid.pregnancy.domain.VaccineVisit
import com.mamaaid.pregnancy.domain.Vaccines
import com.mamaaid.pregnancy.domain.VisitStatus
import com.mamaaid.pregnancy.ui.components.ClothProgress
import com.mamaaid.pregnancy.ui.components.Expandable
import com.mamaaid.pregnancy.ui.components.LinkCard
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.Page
import com.mamaaid.pregnancy.ui.components.PageHeader
import com.mamaaid.pregnancy.ui.components.ScreenPadding
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with

@Composable
fun ChildScreen(profile: ProfileStore, onAddBirthDate: () -> Unit) {
    val schedule = Vaccines.schedule(profile.malariaOffered)
    val birth = profile.birthDate
    val nextVisit = if (birth == null) null else Vaccines.nextVisit(schedule, profile.givenDoses)

    Page {
        PageHeader(Strings.childTitle.text)
        Text(
            Strings.childBody.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 16.dp),
        )

        if (birth == null) {
            LinkCard(
                icon = R.drawable.ic_calendar,
                title = Strings.addBirthDate.text,
                body = Strings.addBirthDateBody.text,
                onClick = onAddBirthDate,
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(16.dp))
        } else {
            VaccineCloth(profile)
            Text(
                vaccineProgress(profile),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = ScreenPadding).padding(top = 14.dp),
            )
            Text(
                Strings.tickFromCard.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScreenPadding).padding(top = 2.dp, bottom = 14.dp),
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        schedule.forEach { (visit, doses) ->
            // The birth date is part of the key so that adding it opens the visit that is due.
            key(visit, birth) { VisitSection(visit, doses, profile, startsOpen = visit == nextVisit) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        if (!profile.malariaOffered) {
            TextButton(
                onClick = { profile.updateMalariaOffered(true) },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) { Text(Strings.malariaShow.text) }
        }
        Text(
            VaccineContent.girlsAtTen.text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = ScreenPadding).padding(top = 20.dp),
        )
    }
}

@Composable
private fun vaccineProgress(profile: ProfileStore): String {
    val doses = Vaccines.schedule(profile.malariaOffered).values.flatten()
    return Strings.dosesGiven.with(doses.count { it.id in profile.givenDoses }, doses.size)
}

/** One diamond for each vaccine on the schedule. */
@Composable
fun VaccineCloth(profile: ProfileStore) {
    val doses = Vaccines.schedule(profile.malariaOffered).values.flatten()
    ClothProgress(
        done = doses.count { it.id in profile.givenDoses },
        total = doses.size,
        columns = if (doses.size % 8 == 0) 8 else 10,
        description = vaccineProgress(profile),
    )
}

@Composable
private fun VisitSection(
    visit: VaccineVisit,
    doses: List<Dose>,
    profile: ProfileStore,
    startsOpen: Boolean,
) {
    val birth = profile.birthDate
    val status = birth?.let { Vaccines.status(visit, doses, it, profile.givenDoses, LocalToday.current) }
    // Until something is ticked, an empty list means a new user, not a child who missed everything.
    val urgent = status == VisitStatus.LATE && profile.givenDoses.isNotEmpty()
    var expanded by rememberSaveable { mutableStateOf(startsOpen) }

    Expandable(
        expanded = expanded,
        onToggle = { expanded = !expanded },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (status != null) {
                    VisitMarker(status, urgent)
                    Spacer(Modifier.width(14.dp))
                }
                Column {
                    Text(VaccineContent.visits.getValue(visit).text, style = MaterialTheme.typography.titleMedium)
                    if (birth != null && status != null) {
                        val date = visit.dateFor(birth).text
                        val showsStatus = status != VisitStatus.UPCOMING
                        Text(
                            text = if (showsStatus) "${Strings.statuses.getValue(status).text}. $date" else date,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (urgent) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        },
    ) {
        Column(Modifier.padding(bottom = 12.dp)) {
            if (status == VisitStatus.LATE) {
                Text(
                    Strings.lateHelp.text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 8.dp),
                )
            }
            doses.forEach { dose ->
                key(dose.id) { DoseRow(dose, profile, canTick = birth != null) }
            }

            val missing = doses.filter { it.id !in profile.givenDoses }
            if (birth != null && missing.size > 1) {
                OutlinedButton(
                    onClick = { profile.setDosesGiven(missing.map { it.id }) },
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                ) { Text(Strings.markAllGiven.text) }
            }
            if (doses.all { it.kind == VaccineKind.MALARIA } && missing.isNotEmpty()) {
                TextButton(
                    onClick = { profile.updateMalariaOffered(false) },
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) { Text(Strings.malariaNotOffered.text) }
            }
        }
    }
}

/** The same diamond as the cloth: woven when done, only outlined when not. */
@Composable
private fun VisitMarker(status: VisitStatus, urgent: Boolean) {
    val color = when {
        urgent -> MaterialTheme.colorScheme.error
        status == VisitStatus.GIVEN -> MaterialTheme.colorScheme.primary
        status == VisitStatus.UPCOMING -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.tertiary
    }
    Canvas(Modifier.size(20.dp)) {
        val path = Path().apply {
            moveTo(size.width / 2, 0f)
            lineTo(size.width, size.height / 2)
            lineTo(size.width / 2, size.height)
            lineTo(0f, size.height / 2)
            close()
        }
        if (status == VisitStatus.GIVEN) {
            drawPath(path, color)
        } else {
            drawPath(path, color, style = Stroke(2.dp.toPx()))
        }
    }
}

@Composable
private fun DoseRow(dose: Dose, profile: ProfileStore, canTick: Boolean) {
    val info = VaccineContent.info(dose)
    val name = info.name.text
    val label = VaccineContent.cardLabel(dose)
    var open by rememberSaveable { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 180f else 0f, label = "arrow")

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (canTick) {
            Checkbox(
                checked = dose.id in profile.givenDoses,
                onCheckedChange = { profile.setDoseGiven(dose.id, it) },
                modifier = Modifier
                    .padding(start = 8.dp)
                    .semantics { contentDescription = "$name, $label" },
            )
        }
        Row(
            Modifier
                .weight(1f)
                .clickable(
                    onClickLabel = if (open) Strings.showLess.text else Strings.showMore.text,
                    onClick = { open = !open },
                )
                .heightIn(min = 56.dp)
                .padding(start = if (canTick) 4.dp else ScreenPadding, end = ScreenPadding)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall)
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(turn),
            )
        }
    }
    AnimatedVisibility(open) {
        Column(Modifier.padding(start = if (canTick) 60.dp else ScreenPadding, end = ScreenPadding, bottom = 12.dp)) {
            Detail(Strings.protectsAgainst.text, info.protects.text)
            Detail(Strings.whatHappens.text, info.expect.text)
            VaccineContent.note(dose)?.let { Detail(Strings.alsoKnow.text, it.text) }
        }
    }
}

@Composable
private fun Detail(title: String, body: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp),
    )
    Text(body, style = MaterialTheme.typography.bodyMedium)
}
