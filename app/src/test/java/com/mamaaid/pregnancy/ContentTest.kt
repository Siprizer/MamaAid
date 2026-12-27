package com.mamaaid.pregnancy

import com.mamaaid.pregnancy.content.HelpContent
import com.mamaaid.pregnancy.content.MotherContent
import com.mamaaid.pregnancy.content.Strings
import com.mamaaid.pregnancy.content.VaccineContent
import com.mamaaid.pregnancy.data.Tr
import com.mamaaid.pregnancy.domain.Trimester
import com.mamaaid.pregnancy.domain.VaccineKind
import com.mamaaid.pregnancy.domain.VaccineVisit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {
    private val everything: List<Tr> = buildList {
        addAll(allTr(Strings))
        add(MotherContent.everyDay)
        add(MotherContent.clinicIntro)
        MotherContent.tips.values.flatten().forEach { add(it.text) }
        MotherContent.afterBirth.forEach { add(it.text) }
        addAll(VaccineContent.visits.values)
        VaccineContent.kinds.values.forEach { add(it.name); add(it.protects); add(it.expect) }
        add(VaccineContent.girlsAtTen)
        HelpContent.dangerGroups.forEach { add(it.title); addAll(it.signs) }
        HelpContent.questions.forEach { add(it.question); add(it.answer) }
        HelpContent.phoneLines.forEach { add(it.name) }
        add(HelpContent.about)
    }

    private fun allTr(owner: Any): List<Tr> = owner.javaClass.declaredFields
        .onEach { it.isAccessible = true }
        .mapNotNull { it.get(owner) }
        .flatMap { if (it is Map<*, *>) it.values else listOf(it) }
        .filterIsInstance<Tr>()

    @Test
    fun `every line is translated`() {
        assertTrue("found only ${everything.size}", everything.size > 150)
        val untranslated = everything.filter { it.lg.isBlank() || it.lg == it.en }.map { it.en }.toSet()
        assertEquals(setOf("MamaAid"), untranslated)
    }

    @Test
    fun `both languages fill in the same number of values`() {
        everything.forEach { assertEquals(it.en, it.en.split("%s").size, it.lg.split("%s").size) }
    }

    @Test
    fun `every stage and vaccine has content`() {
        Trimester.entries.forEach { assertTrue(MotherContent.tips.getValue(it).size >= 3) }
        VaccineVisit.entries.forEach { VaccineContent.visits.getValue(it) }
        VaccineKind.entries.forEach { VaccineContent.kinds.getValue(it) }
    }
}
