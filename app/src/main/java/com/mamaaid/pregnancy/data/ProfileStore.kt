/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import kotlin.math.abs

/**
 * What the mother has told the app: her dates and her ticks.
 *
 * It lives only on this phone. The app has no internet permission, and the backup rules in
 * res/xml keep this file out of cloud backups.
 */
class ProfileStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var dueDate: LocalDate? by mutableStateOf(readDate(KEY_DUE))
        private set
    var birthDate: LocalDate? by mutableStateOf(readDate(KEY_BIRTH))
        private set

    /** Ids of the vaccine doses that have been ticked as given. */
    var givenDoses: Set<String> by mutableStateOf(readSet(KEY_DOSES))
        private set

    /** Numbers (1 to 8) of the clinic visits that have been ticked as done. */
    var doneVisits: Set<String> by mutableStateOf(readSet(KEY_VISITS))
        private set

    /** The malaria vaccine is not offered in every district, so it can be switched off. */
    var malariaOffered: Boolean by mutableStateOf(prefs.getBoolean(KEY_MALARIA, true))
        private set

    /** A mother can be pregnant again while her last child is still being vaccinated. */
    fun savePregnancy(due: LocalDate) {
        val previous = dueDate
        // Correcting the date by a few weeks keeps the ticks. A different pregnancy starts clean.
        if (previous != null && daysBetween(previous, due) > ANOTHER_BABY_DAYS) {
            updateVisits(emptySet())
        }
        dueDate = due
        writeDate(KEY_DUE, due)
    }

    fun saveBirth(birth: LocalDate) {
        val previous = birthDate
        if (previous != null && daysBetween(previous, birth) > ANOTHER_BABY_DAYS) {
            updateDoses(emptySet())
        }
        birthDate = birth
        writeDate(KEY_BIRTH, birth)

        // If this is the baby she was expecting, the pregnancy is over.
        val due = dueDate
        if (due != null && daysBetween(due, birth) <= ANOTHER_BABY_DAYS) {
            dueDate = null
            writeDate(KEY_DUE, null)
            updateVisits(emptySet())
        }
    }

    fun clearAll() {
        dueDate = null
        birthDate = null
        writeDate(KEY_DUE, null)
        writeDate(KEY_BIRTH, null)
        updateDoses(emptySet())
        updateVisits(emptySet())
    }

    fun setDoseGiven(id: String, given: Boolean) =
        updateDoses(if (given) givenDoses + id else givenDoses - id)

    fun setDosesGiven(ids: Collection<String>, given: Boolean = true) =
        updateDoses(if (given) givenDoses + ids else givenDoses - ids.toSet())

    fun setVisitDone(number: Int, done: Boolean) =
        updateVisits(if (done) doneVisits + "$number" else doneVisits - "$number")

    fun updateMalariaOffered(offered: Boolean) {
        malariaOffered = offered
        prefs.edit().putBoolean(KEY_MALARIA, offered).apply()
    }

    private fun updateDoses(value: Set<String>) {
        givenDoses = value
        prefs.edit().putStringSet(KEY_DOSES, value).apply()
    }

    private fun updateVisits(value: Set<String>) {
        doneVisits = value
        prefs.edit().putStringSet(KEY_VISITS, value).apply()
    }

    private fun daysBetween(a: LocalDate, b: LocalDate): Long =
        abs(a.toEpochDay() - b.toEpochDay())

    private fun readDate(key: String): LocalDate? =
        if (prefs.contains(key)) LocalDate.ofEpochDay(prefs.getLong(key, 0L)) else null

    private fun writeDate(key: String, date: LocalDate?) {
        prefs.edit().apply {
            if (date == null) remove(key) else putLong(key, date.toEpochDay())
        }.apply()
    }

    // SharedPreferences hands out its own set, which must not be kept or changed.
    private fun readSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet()).orEmpty().toSet()

    companion object {
        const val FILE = "mamaaid_profile"

        /** Dates further apart than this belong to two different babies. */
        private const val ANOTHER_BABY_DAYS = 120L

        private const val KEY_DUE = "due_date"
        private const val KEY_BIRTH = "birth_date"
        private const val KEY_DOSES = "given_doses"
        private const val KEY_VISITS = "done_visits"
        private const val KEY_MALARIA = "malaria_offered"
    }
}
