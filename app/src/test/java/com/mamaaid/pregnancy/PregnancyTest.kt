package com.mamaaid.pregnancy

import com.mamaaid.pregnancy.domain.BabyAge
import com.mamaaid.pregnancy.domain.Pregnancy
import com.mamaaid.pregnancy.domain.Stage
import com.mamaaid.pregnancy.domain.Trimester
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PregnancyTest {
    private val today = LocalDate.of(2026, 12, 27)

    private fun pregnant(daysToGo: Long) =
        Pregnancy.stage(today.plusDays(daysToGo), null, today) as Stage.Pregnant

    @Test
    fun `due date is 40 weeks after the last period`() {
        assertEquals(LocalDate.of(2027, 3, 8), Pregnancy.dueDateFromLastPeriod(LocalDate.of(2026, 6, 1)))
    }

    @Test
    fun `weeks are completed weeks`() {
        assertEquals(0, pregnant(280).weeks)
        assertEquals(0, pregnant(274).weeks)
        assertEquals(1, pregnant(273).weeks)
        assertEquals(24, pregnant(112).weeks)
        assertEquals(39, pregnant(1).weeks)
        assertEquals(40, pregnant(0).weeks)
    }

    @Test
    fun `trimesters change after 12 and 27 weeks`() {
        assertEquals(Trimester.FIRST, Trimester.ofWeek(12))
        assertEquals(Trimester.SECOND, Trimester.ofWeek(13))
        assertEquals(Trimester.SECOND, Trimester.ofWeek(27))
        assertEquals(Trimester.THIRD, Trimester.ofWeek(28))
    }

    @Test
    fun `from 41 weeks the advice is to go today`() {
        assertFalse((Pregnancy.stage(today.minusDays(6), null, today) as Stage.PastDue).urgent)
        assertTrue((Pregnancy.stage(today.minusDays(7), null, today) as Stage.PastDue).urgent)
    }

    @Test
    fun `a new pregnancy shows even when an older child is saved`() {
        assertTrue(Pregnancy.stage(today.plusDays(90), today.minusMonths(14), today) is Stage.Pregnant)
    }

    @Test
    fun `baby age uses the unit the vaccine schedule uses`() {
        assertEquals(BabyAge(6, BabyAge.Unit.WEEKS), Pregnancy.babyAge(today.minusWeeks(6), today))
        assertEquals(BabyAge(14, BabyAge.Unit.WEEKS), Pregnancy.babyAge(today.minusWeeks(14), today))
        assertEquals(BabyAge(9, BabyAge.Unit.MONTHS), Pregnancy.babyAge(today.minusMonths(9), today))
        assertEquals(BabyAge(18, BabyAge.Unit.MONTHS), Pregnancy.babyAge(today.minusMonths(18), today))
    }

    @Test
    fun `next clinic visit skips past weeks and ticked visits`() {
        assertEquals(1, Pregnancy.nextClinicVisit(8, emptySet()))
        assertEquals(3, Pregnancy.nextClinicVisit(24, emptySet()))
        assertEquals(4, Pregnancy.nextClinicVisit(24, setOf("3")))
        assertNull(Pregnancy.nextClinicVisit(40, setOf("8")))
    }

    @Test
    fun `week 40 is the due date`() {
        assertEquals(today, Pregnancy.dateOfWeek(today, 40))
    }
}
