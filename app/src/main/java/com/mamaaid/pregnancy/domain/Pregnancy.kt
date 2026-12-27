/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Where the mother is right now, worked out from the dates she gave. */
sealed interface Stage {
    /** No date yet. */
    data object Unknown : Stage

    /** [weeks] is completed weeks, the way health workers count. */
    data class Pregnant(val weeks: Int, val dueDate: LocalDate, val daysToGo: Int) : Stage {
        val weeksToGo: Int get() = (daysToGo + 3) / 7
        val trimester: Trimester get() = Trimester.ofWeek(weeks)
    }

    /** The due date has gone by and no birth has been entered. */
    data class PastDue(val dueDate: LocalDate, val daysPast: Int) : Stage {
        /** From 41 weeks a mother should be seen without waiting. */
        val urgent: Boolean get() = daysPast >= 7
    }

    data class Born(val birthDate: LocalDate, val age: BabyAge) : Stage
}

enum class Trimester(val weeks: IntRange) {
    FIRST(0..12), SECOND(13..27), THIRD(28..42);

    companion object {
        fun ofWeek(week: Int): Trimester = entries.firstOrNull { week in it.weeks } ?: THIRD
    }
}

/** A baby's age in the unit people would say it in. */
data class BabyAge(val count: Int, val unit: Unit) {
    enum class Unit { DAYS, WEEKS, MONTHS, YEARS }
}

object Pregnancy {
    /** Forty weeks, counted from the first day of the last period. */
    const val TERM_DAYS = 280L
    const val TERM_WEEKS = 40

    fun dueDateFromLastPeriod(firstDay: LocalDate): LocalDate = firstDay.plusDays(TERM_DAYS)

    fun dateOfWeek(dueDate: LocalDate, week: Int): LocalDate =
        dueDate.minusDays(TERM_DAYS).plusWeeks(week.toLong())

    /** A pregnancy comes first, even if an older child's birth date is saved too. */
    fun stage(dueDate: LocalDate?, birthDate: LocalDate?, today: LocalDate): Stage {
        if (dueDate == null) {
            return if (birthDate == null) Stage.Unknown
            else Stage.Born(birthDate, babyAge(birthDate, today))
        }
        val daysToGo = ChronoUnit.DAYS.between(today, dueDate).toInt()
        if (daysToGo < 0) return Stage.PastDue(dueDate, -daysToGo)
        val weeks = ((TERM_DAYS - daysToGo) / 7).toInt().coerceIn(0, TERM_WEEKS)
        return Stage.Pregnant(weeks, dueDate, daysToGo)
    }

    fun babyAge(birthDate: LocalDate, today: LocalDate): BabyAge {
        val days = ChronoUnit.DAYS.between(birthDate, today).coerceAtLeast(0).toInt()
        val months = ChronoUnit.MONTHS.between(birthDate, today).toInt()
        return when {
            days < 14 -> BabyAge(days, BabyAge.Unit.DAYS)
            // Vaccines are given at 6, 10 and 14 weeks, so stay in weeks until past the last one.
            months < 4 -> BabyAge(days / 7, BabyAge.Unit.WEEKS)
            months < 24 -> BabyAge(months, BabyAge.Unit.MONTHS)
            else -> BabyAge(months / 12, BabyAge.Unit.YEARS)
        }
    }

    /** The next clinic visit not yet ticked, ignoring ones from before the app was set up. */
    fun nextClinicVisit(weeks: Int, done: Set<String>): Int? =
        CLINIC_VISIT_WEEKS.withIndex()
            .firstOrNull { (index, week) -> week >= weeks && "${index + 1}" !in done }
            ?.let { it.index + 1 }

    /** WHO's eight contacts: the first by 12 weeks, then these. */
    val CLINIC_VISIT_WEEKS = listOf(12, 20, 26, 30, 34, 36, 38, 40)
}
