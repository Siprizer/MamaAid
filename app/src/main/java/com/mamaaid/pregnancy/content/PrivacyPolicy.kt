/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.content

data class PolicySection(val title: String, val body: String)

/** English only, like version 1, because this is the text that applies legally. */
object PrivacyPolicy {
    const val EMAIL = "cdevs25@outlook.com"
    const val UPDATED = "Effective date: 27 December 2026"

    val sections = listOf(
        PolicySection(
            "1. What the app saves",
            "You can add your due date, the first day of your last period, or your baby's birth date, and tick clinic visits and vaccines. The app also remembers your language. If you give the date of your last period, only the due date worked out from it is saved.",
        ),
        PolicySection(
            "2. Where it is saved",
            "Only on your phone. MamaAid has no internet permission, so it cannot send this information to us or to anyone else. It is left out of cloud backups. If you move to a new phone using your phone's own transfer tool, it may be copied to that phone.",
        ),
        PolicySection(
            "3. What we collect",
            "Nothing. The app has no accounts, no advertising and no analytics.",
        ),
        PolicySection(
            "4. Removing your information",
            "Open Your dates and choose Remove my dates and ticks, or uninstall the app.",
        ),
        PolicySection(
            "5. Children's privacy",
            "MamaAid is a companion app for mothers and caregivers. It does not knowingly collect personal information from children under 13.",
        ),
        PolicySection(
            "6. Medical disclaimer",
            "MamaAid is for information only. It does not replace professional medical advice, diagnosis or treatment. Always ask a qualified health worker about medical concerns.",
        ),
        PolicySection(
            "7. Contact us",
            "If you have questions about this policy, write to $EMAIL.",
        ),
    )
}
