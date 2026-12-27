/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.domain

import java.time.LocalDate

/** The visits on Uganda's childhood immunisation schedule. */
enum class VaccineVisit(private val weeks: Long = 0, private val months: Long = 0) {
    BIRTH,
    WEEK_6(weeks = 6),
    WEEK_10(weeks = 10),
    WEEK_14(weeks = 14),
    MONTH_6(months = 6),
    MONTH_7(months = 7),
    MONTH_8(months = 8),
    MONTH_9(months = 9),
    MONTH_18(months = 18);

    fun dateFor(birth: LocalDate): LocalDate = birth.plusWeeks(weeks).plusMonths(months)

    /** How long after the date the visit still counts as on time. */
    val graceDays: Long get() = if (this == BIRTH) 7 else 14
}

enum class VaccineKind { BCG, POLIO_DROPS, HEP_B, POLIO_INJECTION, FIVE_IN_ONE, PNEUMONIA, ROTAVIRUS, MALARIA, MEASLES_RUBELLA, YELLOW_FEVER }

/** [number] is the dose number, or null for a vaccine given once. */
data class Dose(val id: String, val kind: VaccineKind, val number: Int?, val visit: VaccineVisit)

enum class VisitStatus { GIVEN, UPCOMING, DUE, LATE }

object Vaccines {
    /**
     * Source: Uganda Ministry of Health, National Immunisation Strategy 2024-2028, figure 1.
     * The ids that were in version 1 are unchanged.
     */
    val ALL: List<Dose> = listOf(
        Dose("bcg_birth", VaccineKind.BCG, null, VaccineVisit.BIRTH),
        Dose("opv0_birth", VaccineKind.POLIO_DROPS, 0, VaccineVisit.BIRTH),
        Dose("hepb0_birth", VaccineKind.HEP_B, null, VaccineVisit.BIRTH),

        Dose("opv1_6wks", VaccineKind.POLIO_DROPS, 1, VaccineVisit.WEEK_6),
        Dose("ipv1_6wks", VaccineKind.POLIO_INJECTION, 1, VaccineVisit.WEEK_6),
        Dose("penta1_6wks", VaccineKind.FIVE_IN_ONE, 1, VaccineVisit.WEEK_6),
        Dose("pcv1_6wks", VaccineKind.PNEUMONIA, 1, VaccineVisit.WEEK_6),
        Dose("rota1_6wks", VaccineKind.ROTAVIRUS, 1, VaccineVisit.WEEK_6),

        Dose("opv2_10wks", VaccineKind.POLIO_DROPS, 2, VaccineVisit.WEEK_10),
        Dose("penta2_10wks", VaccineKind.FIVE_IN_ONE, 2, VaccineVisit.WEEK_10),
        Dose("pcv2_10wks", VaccineKind.PNEUMONIA, 2, VaccineVisit.WEEK_10),
        Dose("rota2_10wks", VaccineKind.ROTAVIRUS, 2, VaccineVisit.WEEK_10),

        Dose("opv3_14wks", VaccineKind.POLIO_DROPS, 3, VaccineVisit.WEEK_14),
        Dose("ipv_14wks", VaccineKind.POLIO_INJECTION, 2, VaccineVisit.WEEK_14),
        Dose("penta3_14wks", VaccineKind.FIVE_IN_ONE, 3, VaccineVisit.WEEK_14),
        Dose("pcv3_14wks", VaccineKind.PNEUMONIA, 3, VaccineVisit.WEEK_14),
        Dose("rota3_14wks", VaccineKind.ROTAVIRUS, 3, VaccineVisit.WEEK_14),

        Dose("malaria1_6mo", VaccineKind.MALARIA, 1, VaccineVisit.MONTH_6),
        Dose("malaria2_7mo", VaccineKind.MALARIA, 2, VaccineVisit.MONTH_7),
        Dose("malaria3_8mo", VaccineKind.MALARIA, 3, VaccineVisit.MONTH_8),

        Dose("mr1_9mo", VaccineKind.MEASLES_RUBELLA, 1, VaccineVisit.MONTH_9),
        Dose("yf_9mo", VaccineKind.YELLOW_FEVER, null, VaccineVisit.MONTH_9),

        Dose("malaria4_18mo", VaccineKind.MALARIA, 4, VaccineVisit.MONTH_18),
        Dose("mr2_18mo", VaccineKind.MEASLES_RUBELLA, 2, VaccineVisit.MONTH_18),
    )

    fun schedule(malariaOffered: Boolean): Map<VaccineVisit, List<Dose>> =
        ALL.filter { malariaOffered || it.kind != VaccineKind.MALARIA }.groupBy { it.visit }

    fun status(
        visit: VaccineVisit,
        doses: List<Dose>,
        birth: LocalDate,
        given: Set<String>,
        today: LocalDate,
    ): VisitStatus {
        val date = visit.dateFor(birth)
        return when {
            doses.all { it.id in given } -> VisitStatus.GIVEN
            today.isBefore(date) -> VisitStatus.UPCOMING
            today.isAfter(date.plusDays(visit.graceDays)) -> VisitStatus.LATE
            else -> VisitStatus.DUE
        }
    }

    /** The earliest visit that still has something to give. */
    fun nextVisit(schedule: Map<VaccineVisit, List<Dose>>, given: Set<String>): VaccineVisit? =
        schedule.entries.firstOrNull { (_, doses) -> doses.any { it.id !in given } }?.key
}
