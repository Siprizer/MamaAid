package com.mamaaid.pregnancy

import com.mamaaid.pregnancy.domain.VaccineKind
import com.mamaaid.pregnancy.domain.VaccineVisit
import com.mamaaid.pregnancy.domain.Vaccines
import com.mamaaid.pregnancy.domain.VisitStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VaccinesTest {
    private val birth = LocalDate.of(2026, 8, 31)
    private val schedule = Vaccines.schedule(malariaOffered = true)

    private fun status(visit: VaccineVisit, today: LocalDate, given: Set<String> = emptySet()) =
        Vaccines.status(visit, schedule.getValue(visit), birth, given, today)

    /** National Immunisation Strategy 2024-2028, figure 1. */
    @Test
    fun `schedule matches the Ministry of Health`() {
        val expected = mapOf(
            VaccineVisit.BIRTH to 3, VaccineVisit.WEEK_6 to 5, VaccineVisit.WEEK_10 to 4,
            VaccineVisit.WEEK_14 to 5, VaccineVisit.MONTH_6 to 1, VaccineVisit.MONTH_7 to 1,
            VaccineVisit.MONTH_8 to 1, VaccineVisit.MONTH_9 to 2, VaccineVisit.MONTH_18 to 2,
        )
        assertEquals(expected, schedule.mapValues { it.value.size })
        assertEquals(24, Vaccines.ALL.map { it.id }.toSet().size)
    }

    @Test
    fun `visits come in date order`() {
        val dates = VaccineVisit.entries.map { it.dateFor(birth) }
        assertEquals(dates.sorted(), dates)
    }

    @Test
    fun `month ends do not roll into the next month`() {
        assertEquals(LocalDate.of(2027, 2, 28), VaccineVisit.MONTH_6.dateFor(birth))
    }

    @Test
    fun `status follows the date`() {
        val due = LocalDate.of(2026, 10, 12)
        assertEquals(VisitStatus.UPCOMING, status(VaccineVisit.WEEK_6, due.minusDays(1)))
        assertEquals(VisitStatus.DUE, status(VaccineVisit.WEEK_6, due))
        assertEquals(VisitStatus.DUE, status(VaccineVisit.WEEK_6, due.plusDays(14)))
        assertEquals(VisitStatus.LATE, status(VaccineVisit.WEEK_6, due.plusDays(15)))
    }

    @Test
    fun `a visit is given only when every dose is ticked`() {
        val ids = schedule.getValue(VaccineVisit.BIRTH).map { it.id }.toSet()
        assertEquals(VisitStatus.LATE, status(VaccineVisit.BIRTH, birth.plusYears(1), ids - "bcg_birth"))
        assertEquals(VisitStatus.GIVEN, status(VaccineVisit.BIRTH, birth.plusYears(1), ids))
    }

    @Test
    fun `next visit is the earliest one with something missing`() {
        val birthDoses = schedule.getValue(VaccineVisit.BIRTH).map { it.id }.toSet()
        assertEquals(VaccineVisit.BIRTH, Vaccines.nextVisit(schedule, emptySet()))
        assertEquals(VaccineVisit.WEEK_6, Vaccines.nextVisit(schedule, birthDoses))
        assertNull(Vaccines.nextVisit(schedule, Vaccines.ALL.map { it.id }.toSet()))
    }

    @Test
    fun `districts without the malaria vaccine still get every other dose`() {
        val without = Vaccines.schedule(malariaOffered = false)
        assertEquals(Vaccines.ALL.count { it.kind != VaccineKind.MALARIA }, without.values.sumOf { it.size })
        assertEquals(null, without[VaccineVisit.MONTH_7])
        assertEquals(1, without.getValue(VaccineVisit.MONTH_18).size)
    }
}
