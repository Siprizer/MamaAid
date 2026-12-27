/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.VaccineContent
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.domain.Dose
import com.mamaaid.pregnancy.domain.VaccineKind
import com.mamaaid.pregnancy.domain.VaccineVisit
import com.mamaaid.pregnancy.domain.Vaccines
import com.mamaaid.pregnancy.domain.VisitStatus
import com.mamaaid.pregnancy.ui.cloth.Diamond
import com.mamaaid.pregnancy.ui.components.CapFontScale
import com.mamaaid.pregnancy.ui.components.Edge
import com.mamaaid.pregnancy.ui.components.FieldPage
import com.mamaaid.pregnancy.ui.components.LocalToday
import com.mamaaid.pregnancy.ui.components.PlusMinus
import com.mamaaid.pregnancy.ui.components.PointedButton
import com.mamaaid.pregnancy.ui.components.RailRow
import com.mamaaid.pregnancy.ui.components.RailWidth
import com.mamaaid.pregnancy.ui.components.RollingNumber
import com.mamaaid.pregnancy.ui.components.Section
import com.mamaaid.pregnancy.ui.components.TextLink
import com.mamaaid.pregnancy.ui.components.TopRow
import com.mamaaid.pregnancy.ui.components.Unfold
import com.mamaaid.pregnancy.ui.components.text
import com.mamaaid.pregnancy.ui.components.with
import com.mamaaid.pregnancy.ui.theme.LocalFields

@Composable
fun ChildScreen(profile: ProfileStore, onAddBirthDate: () -> Unit) {
    val fields = LocalFields.current
    val schedule = Vaccines.schedule(profile.malariaOffered)
    val doses = schedule.values.flatten()
    val birth = profile.birthDate
    val nextVisit = if (birth == null) null else Vaccines.nextVisit(schedule, profile.givenDoses)
    val nextDose = if (birth == null) null else doses.firstOrNull { it.id !in profile.givenDoses }

    FieldPage(
        field = fields.child,
        header = {
            Column {
                TopRow(Strings.childTitle.text)
                Column(Modifier.padding(horizontal = Edge).padding(top = 10.dp, bottom = 24.dp)) {
                    if (birth == null) {
                        Text(Strings.addBirthDateBody.text, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        PointedButton(
                            Strings.addBirthDate.text,
                            onAddBirthDate,
                            container = fields.onField,
                            content = fields.child,
                        )
                    } else {
                        GivenCount(doses.count { it.id in profile.givenDoses }, doses.size)
                    }
                }
            }
        },
    ) {
        Section {
            schedule.entries.forEachIndexed { index, (visit, visitDoses) ->
                // The birth date is part of the key so that adding it opens the visit that is due.
                key(visit, birth) {
                    VisitSection(visit, visitDoses, index, profile, nextDose, startsOpen = visit == nextVisit)
                }
            }
            Column(Modifier.padding(horizontal = Edge).padding(top = 28.dp)) {
                if (birth != null) {
                    Text(Strings.tickFromCard.text, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                }
                Text(Strings.childBody.text, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Text(VaccineContent.girlsAtTen.text, style = MaterialTheme.typography.bodyMedium)
                if (!profile.malariaOffered) {
                    TextLink(Strings.malariaShow.text, onClick = { profile.updateMalariaOffered(true) })
                }
            }
        }
    }
}

/** The number rolls over each time a vaccine is ticked. */
@Composable
private fun GivenCount(given: Int, total: Int) {
    val spoken = Strings.dosesGiven.with(given, total)
    Row(
        Modifier.semantics(mergeDescendants = true) { contentDescription = spoken },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CapFontScale(1.15f) { RollingNumber(given, MaterialTheme.typography.displayMedium) }
        Text(
            Strings.ofGiven.with(total),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun VisitSection(
    visit: VaccineVisit,
    doses: List<Dose>,
    index: Int,
    profile: ProfileStore,
    nextDose: Dose?,
    startsOpen: Boolean,
) {
    val birth = profile.birthDate
    val haptics = LocalHapticFeedback.current
    val status = birth?.let { Vaccines.status(visit, doses, it, profile.givenDoses, LocalToday.current) }
    // Until something is ticked, an empty list means a new user, not a child who missed everything.
    val urgent = status == VisitStatus.LATE && profile.givenDoses.isNotEmpty()
    val allGiven = doses.all { it.id in profile.givenDoses }
    val name = VaccineContent.visits.getValue(visit).text
    var open by rememberSaveable { mutableStateOf(startsOpen) }

    // The large diamond stands for the whole visit. Tapping it ticks everything given that day.
    RailRow(
        strip = index,
        rail = {
            Box(
                if (birth == null) {
                    Modifier
                } else {
                    Modifier
                        .toggleable(value = allGiven, role = Role.Checkbox) { given ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            profile.setDosesGiven(doses.map { it.id }, given)
                        }
                        .semantics { contentDescription = name }
                },
            ) {
                Diamond(allGiven, strip = index, size = RailWidth, isNext = nextDose?.visit == visit, row = index)
            }
        },
    ) {
        Row(
            Modifier
                .weight(1f)
                .clickable(onClickLabel = (if (open) Strings.showLess else Strings.showMore).text) { open = !open }
                .heightIn(min = RailWidth)
                .padding(start = 16.dp, end = Edge, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleLarge)
                if (birth != null && status != null) {
                    val date = visit.dateFor(birth).text
                    Text(
                        text = if (status == VisitStatus.UPCOMING) {
                            date
                        } else {
                            "${Strings.statuses.getValue(status).text}. $date"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            PlusMinus(open)
        }
    }
    Unfold(open) {
        Column {
            if (status == VisitStatus.LATE) {
                RailRow(index) {
                    Text(
                        Strings.lateHelp.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 16.dp, end = Edge, bottom = 10.dp),
                    )
                }
            }
            doses.forEachIndexed { row, dose ->
                key(dose.id) {
                    DoseRow(dose, index, row, profile, isNext = dose == nextDose, canTick = birth != null)
                }
            }
            if (birth != null && !allGiven && doses.all { it.kind == VaccineKind.MALARIA }) {
                RailRow(index) {
                    TextLink(
                        Strings.malariaNotOffered.text,
                        onClick = { profile.updateMalariaOffered(false) },
                        modifier = Modifier.padding(start = 16.dp, end = Edge),
                    )
                }
            }
        }
    }
}

private val DoseDiamond = 54.dp

@Composable
private fun DoseRow(
    dose: Dose,
    strip: Int,
    row: Int,
    profile: ProfileStore,
    isNext: Boolean,
    canTick: Boolean,
) {
    val info = VaccineContent.info(dose)
    val name = info.name.text
    val label = VaccineContent.cardLabel(dose)
    val given = dose.id in profile.givenDoses
    val haptics = LocalHapticFeedback.current
    var open by rememberSaveable { mutableStateOf(false) }

    RailRow(
        strip = strip,
        rail = {
            Box(
                Modifier
                    .size(RailWidth, DoseDiamond + 8.dp)
                    .then(
                        if (canTick) {
                            Modifier
                                .toggleable(value = given, role = Role.Checkbox) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    profile.setDoseGiven(dose.id, it)
                                }
                                .semantics { contentDescription = "$name, $label" }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.TopCenter,
            ) { Diamond(given, strip = strip, size = DoseDiamond, isNext = isNext, row = row) }
        },
    ) {
        Column(
            Modifier
                .weight(1f)
                .clickable(onClickLabel = (if (open) Strings.showLess else Strings.showMore).text) { open = !open }
                .heightIn(min = DoseDiamond + 8.dp)
                .padding(start = 16.dp, end = Edge, top = 4.dp, bottom = 10.dp),
        ) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Unfold(open) {
                Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Detail(Strings.protectsAgainst.text, info.protects.text)
                    Detail(Strings.whatHappens.text, info.expect.text)
                    VaccineContent.note(dose)?.let { Detail(Strings.alsoKnow.text, it.text) }
                }
            }
        }
    }
}

@Composable
private fun Detail(title: String, body: String) {
    Text(title, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
    Text(body, style = MaterialTheme.typography.bodyMedium)
}
