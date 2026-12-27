package com.mamaaid.pregnancy

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.mamaaid.pregnancy.data.Language
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProfileStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val due = LocalDate.of(2027, 4, 14)

    @Test
    fun `everything is still there after the app restarts`() {
        ProfileStore(context).apply {
            savePregnancy(due)
            setVisitDone(1, true)
            setDoseGiven("bcg_birth", true)
            updateMalariaOffered(false)
        }
        ProfileStore(context).apply {
            assertEquals(due, dueDate)
            assertEquals(setOf("1"), doneVisits)
            assertEquals(setOf("bcg_birth"), givenDoses)
            assertEquals(false, malariaOffered)
        }
    }

    @Test
    fun `the expected baby's birth ends the pregnancy`() {
        val store = ProfileStore(context)
        store.savePregnancy(due)
        store.setVisitDone(8, true)
        store.saveBirth(due.minusDays(9))
        assertNull(store.dueDate)
        assertTrue(store.doneVisits.isEmpty())
        assertEquals(due.minusDays(9), store.birthDate)
    }

    @Test
    fun `a new pregnancy keeps the older child's vaccines`() {
        val store = ProfileStore(context)
        store.saveBirth(due.minusMonths(14))
        store.setDoseGiven("bcg_birth", true)
        store.savePregnancy(due)
        assertEquals(due.minusMonths(14), store.birthDate)
        assertEquals(setOf("bcg_birth"), store.givenDoses)
    }

    @Test
    fun `correcting a birth date keeps ticks but a new baby starts clean`() {
        val store = ProfileStore(context)
        store.saveBirth(due)
        store.setDoseGiven("bcg_birth", true)
        store.saveBirth(due.plusDays(3))
        assertEquals(setOf("bcg_birth"), store.givenDoses)
        store.saveBirth(due.plusYears(2))
        assertTrue(store.givenDoses.isEmpty())
    }

    @Test
    fun `the language chosen in version 1 is kept`() {
        context.getSharedPreferences("language_prefs", Context.MODE_PRIVATE)
            .edit().putString("current_language", "Luganda").commit()
        assertEquals(Language.LUGANDA, LanguageManager(context).current)
    }

    @Test
    fun `clear removes everything`() {
        val store = ProfileStore(context)
        store.savePregnancy(due)
        store.setVisitDone(1, true)
        store.clearAll()
        val reopened = ProfileStore(context)
        assertNull(reopened.dueDate)
        assertTrue(reopened.doneVisits.isEmpty())
    }
}
