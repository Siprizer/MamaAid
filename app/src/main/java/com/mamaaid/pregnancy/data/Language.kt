/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.data

/** The names are what version 1 saved on people's phones, so do not rename them. */
enum class Language(val savedName: String, val label: String) {
    ENGLISH("English", "English"),
    LUGANDA("Luganda", "Luganda");

    val other: Language get() = if (this == ENGLISH) LUGANDA else ENGLISH

    companion object {
        fun fromSavedName(name: String?): Language =
            entries.firstOrNull { it.savedName == name } ?: ENGLISH
    }
}

/**
 * One piece of text in every language the app speaks.
 *
 * All text goes through this class, so the compiler refuses a line that is missing a translation.
 */
data class Tr(val en: String, val lg: String) {
    operator fun get(language: Language): String = when (language) {
        Language.ENGLISH -> en
        Language.LUGANDA -> lg
    }

    fun format(language: Language, vararg args: Any): String {
        // Plain replacement keeps Western digits on every phone, whatever its own language is.
        var text = get(language)
        args.forEach { text = text.replaceFirst("%s", it.toString()) }
        return text
    }
}
