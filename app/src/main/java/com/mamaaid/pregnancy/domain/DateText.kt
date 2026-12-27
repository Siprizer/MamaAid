/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.domain

import com.mamaaid.pregnancy.data.Language
import java.time.LocalDate

/** Dates in the app's language, which may not be one the phone itself knows. */
object DateText {
    private val MONTHS = mapOf(
        Language.ENGLISH to listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        ),
        Language.LUGANDA to listOf(
            "Janwali", "Febwali", "Marisi", "Apuli", "Maayi", "Juuni",
            "Julaayi", "Agusito", "Sebuttemba", "Okitobba", "Novemba", "Desemba",
        ),
    )
    private val WEEKDAYS = mapOf(
        Language.ENGLISH to listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
        Language.LUGANDA to listOf("Bal", "Lw2", "Lw3", "Lw4", "Lw5", "Lw6", "Sab"),
    )

    fun month(month: Int, language: Language): String = MONTHS.getValue(language)[month - 1]

    fun weekdays(language: Language): List<String> = WEEKDAYS.getValue(language)

    fun short(date: LocalDate, language: Language): String =
        "${date.dayOfMonth} ${month(date.monthValue, language)}"

    fun full(date: LocalDate, language: Language): String =
        "${short(date, language)} ${date.year}"
}
