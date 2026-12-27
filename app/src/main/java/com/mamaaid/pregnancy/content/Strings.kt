/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.content

import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.BabyAge
import com.mamaaid.pregnancy.domain.Trimester
import com.mamaaid.pregnancy.domain.VisitStatus

/** Buttons, headings and labels. Health information is in the other files in this folder. */
object Strings {
    val appName = Tr("MamaAid", "MamaAid")

    // Tabs
    val home = Tr("Home", "Awaka")
    val mother = Tr("Mother", "Maama")
    val child = Tr("Child", "Omwana")
    val help = Tr("Help", "Obuyambi")

    // Shared
    val back = Tr("Back", "Emabega")
    val cancel = Tr("Cancel", "Sazaamu")
    val save = Tr("Save", "Tereka")
    val showMore = Tr("Show more", "Laga ebisingawo")
    val showLess = Tr("Show less", "Kweka")
    val previous = Tr("Previous", "Ekiyise")
    val next = Tr("Next", "Ekiddako")

    // Home
    val whenDue = Tr("When is your baby due?", "Omwana wo asuubirwa ddi?")
    val whenDueBody = Tr(
        "Add a date to see your week, your clinic visits and your vaccine days.",
        "Teekamu olunaku olabe wiiki gy'olimu, n'ennaku z'okugenda mu ddwaliro n'okugemesa.",
    )
    val addDate = Tr("Add a date", "Teekamu olunaku")
    val changeDate = Tr("Change date", "Kyusa olunaku")
    val weeksPregnant = Tr("weeks pregnant", "wiiki z'olubuto")
    val weekPregnant = Tr("week pregnant", "wiiki y'olubuto")
    val weeksToGo = Tr("About %s weeks to go", "Osigazzaayo wiiki nga %s")
    val oneWeekToGo = Tr("About 1 week to go", "Osigazzaayo wiiki nga emu")
    val anyDay = Tr("Your baby could come any day", "Omwana ayinza okujja essaawa yonna")
    val dueOn = Tr("Due %s", "Osuubirwa okuzaala nga %s")
    val dueDatePassed = Tr("Your due date has passed", "Olunaku lwe wasuubirwa okuzaala luyise")
    val pastDueSoon = Tr(
        "If your baby has not come yet, see your health worker this week.",
        "Omwana bw'aba tannajja, laba omusawo wo mu wiiki eno.",
    )
    val pastDueUrgent = Tr(
        "If your baby has not come yet, go to your health centre today.",
        "Omwana bw'aba tannajja, genda mu ddwaliro leero.",
    )
    val babyIsBorn = Tr("My baby is born", "Omwana azaaliddwa")
    val bornOn = Tr("Born %s", "Yazaalibwa nga %s")
    val nextClinicVisit = Tr("Next clinic visit", "Okugenda mu ddwaliro okuddako")
    val nextVaccines = Tr("Next vaccines", "Okugema okuddako")
    val visitNumberBefore = Tr("Visit %s, before %s", "Omulundi %s, nga %s tannayita")
    val goodToKnow = Tr("Good to know now", "By'osaanye okumanya kati")
    val weeksProgress = Tr("%s of %s weeks", "Wiiki %s ku %s")

    // Dates
    val datesTitle = Tr("Your dates", "Ennaku zo")
    val datesBody = Tr(
        "Choose the one you know. It stays on this phone.",
        "Londako lw'omanyi. Lusigala ku ssimu eno.",
    )
    val knowDueDate = Tr("My due date", "Olunaku lwe nsuubirwa okuzaala")
    val knowDueDateHint = Tr("It is on your clinic card", "Luli ku kaadi yo ey'eddwaliro")
    val knowLastPeriod = Tr("First day of my last period", "Olunaku lwe nasembayo okugenda mu nsonga")
    val knowLastPeriodHint = Tr("The app works out the due date", "App ebala olunaku lw'okuzaala")
    val knowBirth = Tr("My baby's birth date", "Olunaku omwana wange lwe yazaalibwa")
    val knowBirthHint = Tr("For the vaccine dates", "Lwa nnaku za kugema")
    val savedAs = Tr("Saved: %s", "Ebiterekeddwa: %s")
    val removeDates = Tr("Remove my dates and ticks", "Ggyawo ennaku zange n'obubonero")
    val removeDatesQuestion = Tr("Remove everything you saved?", "Oggyewo byonna by'otereese?")
    val removeDatesBody = Tr(
        "This clears your dates, clinic visits and vaccine ticks from this phone. It cannot be undone.",
        "Kino kiggyawo ennaku, okugenda mu ddwaliro n'okugema by'otereese ku ssimu eno. Tekizzibwayo.",
    )
    val remove = Tr("Remove", "Ggyawo")
    val year = Tr("Year", "Omwaka")
    val month = Tr("Month", "Omwezi")

    // Mother
    val motherTitle = Tr("Mother's health", "Obulamu bwa maama")
    val everyDay = Tr("Every day", "Buli lunaku")
    val clinicVisits = Tr("Clinic visits", "Okugenda mu ddwaliro")
    val visitNumber = Tr("Visit %s", "Omulundi %s")
    val byWeek = Tr("By %s weeks", "Nga wiiki %s tezinnayita")
    val byWeekAndDate = Tr("By %s weeks, %s", "Nga wiiki %s tezinnayita, %s")
    val youAreHere = Tr("You are here", "Wano w'oli")

    val trimesters = mapOf(
        Trimester.FIRST to Tr("First trimester", "Emyezi 3 egisooka"),
        Trimester.SECOND to Tr("Second trimester", "Emyezi 3 egiddako"),
        Trimester.THIRD to Tr("Third trimester", "Emyezi 3 egisembayo"),
    )
    val trimesterWeeks = mapOf(
        Trimester.FIRST to Tr("Up to 12 weeks", "Okutuuka ku wiiki 12"),
        Trimester.SECOND to Tr("Weeks 13 to 27", "Wiiki 13 okutuuka ku 27"),
        Trimester.THIRD to Tr("Week 28 to birth", "Wiiki 28 okutuuka ku kuzaala"),
    )
    val afterBirth = Tr("After birth", "Ng'omaze okuzaala")
    val afterBirthWeeks = Tr("Breastfeeding and recovery", "Okuyonsa n'okudda mu maanyi")

    // Child
    val childTitle = Tr("Child's vaccines", "Okugema omwana")
    val childBody = Tr(
        "Vaccines are free at government health centres. Take your child's card every time.",
        "Okugema kwa bwereere mu malwaliro ga gavumenti. Genda ne kaadi y'omwana buli mulundi.",
    )
    val addBirthDate = Tr("Add birth date", "Teekamu olunaku lw'okuzaalibwa")
    val addBirthDateBody = Tr(
        "Add your baby's birth date to see the day for each visit.",
        "Teekamu olunaku omwana lwe yazaalibwa olabe olunaku lwa buli kugema.",
    )
    val dosesGiven = Tr("%s of %s vaccines given", "Okugema %s ku %s kuwedde")
    val tickFromCard = Tr(
        "Tick each vaccine that is already on your child's card.",
        "Teeka akabonero ku buli kugema okuli ku kaadi y'omwana.",
    )
    val markAllGiven = Tr("Mark all as given", "Byonna bimuweereddwa")
    val lateHelp = Tr(
        "If your child has had these, tick them. If not, go to the health centre as soon as you can. They will say which ones can still be given.",
        "Omwana bw'aba yabigemebwa, biteekeko akabonero. Bw'aba tannabigemebwa, mutwale mu ddwaliro amangu ddala nga bw'osobola. Omusawo ajja kukugamba ebikyasoboka.",
    )
    val protectsAgainst = Tr("Protects against", "Eddagala lino litangira")
    val whatHappens = Tr("What happens", "Ekikolebwa")
    val alsoKnow = Tr("Good to know", "Ekirala ky'osaanye okumanya")
    val malariaNotOffered = Tr("Not offered where I live", "Tebaliwa gye mbeera")
    val malariaShow = Tr("Show the malaria vaccine", "Laga eddagala ly'omusujja gw'ensiri")
    val statuses = mapOf(
        VisitStatus.GIVEN to Tr("All given", "Biwedde"),
        VisitStatus.UPCOMING to Tr("Coming up", "Bijja"),
        VisitStatus.DUE to Tr("Due now", "Kati kye kiseera"),
        VisitStatus.LATE to Tr("Not ticked yet", "Tebinnalambibwa"),
    )

    fun age(age: BabyAge): Tr = when (age.unit) {
        BabyAge.Unit.DAYS ->
            if (age.count == 1) Tr("day old", "olunaku") else Tr("days old", "ennaku")
        BabyAge.Unit.WEEKS ->
            if (age.count == 1) Tr("week old", "wiiki") else Tr("weeks old", "wiiki")
        BabyAge.Unit.MONTHS ->
            if (age.count == 1) Tr("month old", "omwezi") else Tr("months old", "emyezi")
        BabyAge.Unit.YEARS ->
            if (age.count == 1) Tr("year old", "omwaka") else Tr("years old", "emyaka")
    }

    // Help
    val helpTitle = Tr("Help", "Obuyambi")
    val questions = Tr("Questions mothers ask", "Bamaama bye babuuza")
    val phoneNumbers = Tr("Free phone numbers", "Essimu za bwereere")
    val aboutTitle = Tr("About this app", "Ebikwata ku app eno")
    val privacyPolicy = Tr("Privacy policy", "Enkola y'ebyama")
    val writeToUs = Tr("Write to us", "Tuwandiikire")

    // Danger signs
    val dangerSigns = Tr("Danger signs", "Obubonero bw'akabi")
    val dangerTeaser = Tr("Know when to go to the health centre now", "Manya ddi lw'olina okugenda mu ddwaliro amangu")
    val dangerAction = Tr(
        "If you see even one of these, go to the nearest health centre now.",
        "Bw'olaba n'akamu ku bubonero buno, genda mu ddwaliro erikuli okumpi kati.",
    )
    val dangerCallNote = Tr(
        "If nobody answers, do not wait. Start the journey.",
        "Bwe batakwata ssimu, tolinda. Tandika olugendo.",
    )
    val callAmbulance = Tr("Call an ambulance: 912", "Kubira ambulensi: 912")
}
