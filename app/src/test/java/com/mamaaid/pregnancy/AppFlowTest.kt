package com.mamaaid.pregnancy

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.mamaaid.pregnancy.data.Language
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.ui.theme.MamaAidTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Walks through the app the way a mother would. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h760dp-xhdpi")
class AppFlowTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 27)
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val languages by lazy { LanguageManager(context) }
    private val profile by lazy { ProfileStore(context) }

    private fun open() = compose.setContent {
        MamaAidTheme { MamaAidApp(languages, profile, today) }
    }

    private fun tap(text: String) = compose.onNodeWithText(text).performClick()
    private fun scrollAndTap(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()

    @Test
    fun `add a due date from a new install`() {
        open()
        tap("Add a date")
        tap("My due date")
        compose.onNodeWithText("Save").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Next: Month").performScrollTo().performClick()
        compose.onNodeWithContentDescription("18 January 2027").performScrollTo().performClick()
        scrollAndTap("Save 18 January")
        assertEquals(LocalDate.of(2027, 1, 18), profile.dueDate)
        compose.onNodeWithText("weeks pregnant").assertIsDisplayed()
        compose.onNodeWithText("My baby is born").assertIsDisplayed()
    }

    @Test
    fun `last period becomes a due date`() {
        open()
        tap("Add a date")
        tap("First day of my last period")
        compose.onNodeWithContentDescription("1 December 2026").performScrollTo().performClick()
        scrollAndTap("Save 1 December")
        assertEquals(LocalDate.of(2027, 9, 7), profile.dueDate)
    }

    @Test
    fun `future birth dates cannot be picked`() {
        open()
        tap("Child")
        tap("Add birth date")
        compose.onNodeWithContentDescription("28 December 2026").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Next: Month").assertIsNotEnabled()
    }

    @Test
    fun `tick one vaccine then the whole visit`() {
        profile.saveBirth(today)
        open()
        tap("Child")
        compose.onNodeWithContentDescription("0 of 24 vaccines given").assertIsDisplayed()
        compose.onNodeWithContentDescription("Tuberculosis vaccine, BCG").performScrollTo()
            .assertIsOff().performClick().assertIsOn()
        compose.onNodeWithContentDescription("1 of 24 vaccines given").assertExists()
        // The large bead stands for everything given on that day.
        compose.onNodeWithContentDescription("At birth").performScrollTo().assertIsOff().performClick().assertIsOn()
        compose.onNodeWithContentDescription("3 of 24 vaccines given").assertExists()
        compose.onNodeWithText("All given. 27 December 2026").assertExists()
    }

    /** Found on an emulated phone: the tab remembered being closed from before the date was added. */
    @Test
    fun `adding a date opens what matters now on a tab seen before`() {
        open()
        tap("Mother")
        tap("Child")
        tap("Add birth date")
        compose.onNodeWithContentDescription("1 December 2026").performScrollTo().performClick()
        scrollAndTap("Save 1 December")
        compose.onNodeWithText("Tuberculosis vaccine").assertExists()
        tap("Mother")
        compose.onNodeWithText("Give your baby only breast milk for the first 6 months.").assertExists()
    }

    @Test
    fun `malaria vaccine can be hidden and brought back`() {
        profile.saveBirth(today)
        open()
        tap("Child")
        scrollAndTap("6 months")
        scrollAndTap("Not offered where I live")
        compose.onNodeWithText("6 months").assertDoesNotExist()
        compose.onNodeWithContentDescription("0 of 20 vaccines given").assertExists()
        scrollAndTap("Show the malaria vaccine")
        compose.onNodeWithContentDescription("0 of 24 vaccines given").assertExists()
    }

    @Test
    fun `clinic visits can be ticked`() {
        profile.savePregnancy(today.plusDays(112))
        open()
        tap("Mother")
        compose.onNode(isToggleable() and hasText("Visit 3")).performScrollTo().assertIsOff().performClick().assertIsOn()
        assertEquals(setOf("3"), profile.doneVisits)
    }

    @Test
    fun `ticking a visit on the home page brings up the next one`() {
        profile.savePregnancy(today.plusDays(112))
        open()
        compose.onNodeWithText("Clinic visit 3").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(2000)
        assertEquals(setOf("3"), profile.doneVisits)
        compose.onNodeWithText("Clinic visit 3").assertDoesNotExist()
        compose.onNodeWithText("Clinic visit 4").assertExists()
    }

    @Test
    fun `stage tabs show the advice for that stage`() {
        open()
        tap("Mother")
        compose.onNodeWithText("First trimester").assertIsDisplayed()
        tap("Third")
        compose.onNodeWithText("Third trimester").assertIsDisplayed()
        compose.onNodeWithText("First trimester").assertDoesNotExist()
    }

    @Test
    fun `switching language changes the whole app and is remembered`() {
        open()
        tap("Luganda")
        compose.onNodeWithText("Omwana wo asuubirwa ddi?").assertIsDisplayed()
        compose.onNodeWithText("Obubonero bw'akabi").assertExists()
        assertEquals(Language.LUGANDA, LanguageManager(context).current)
    }

    @Test
    fun `danger signs opens the dialler without calling`() {
        open()
        compose.onNodeWithText("Danger signs").performScrollTo().performClick()
        compose.onNodeWithText("Bleeding from the vagina").assertIsDisplayed()
        tap("Call 912")
        val intent = shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>()).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, intent.action)
        assertEquals("tel:912", intent.data.toString())
    }

    @Test
    fun `an answer that opens at the bottom of the screen moves into view`() {
        open()
        tap("Help")
        tap("Are vaccines safe for my baby?")
        val answer = compose.onNodeWithText("Yes. Some babies", substring = true).fetchSemanticsNode()
        // Not cut off by the tab bar
        assertEquals(answer.size.height.toFloat(), answer.boundsInRoot.height, 1f)
    }

    @Test
    fun `danger signs can be closed while they are still opening`() {
        open()
        compose.mainClock.autoAdvance = false
        repeat(3) {
            compose.onNodeWithText("Danger signs").performClick()
            compose.mainClock.advanceTimeBy(100)
            compose.onNodeWithText("Back").performClick()
            compose.mainClock.advanceTimeBy(1000)
        }
        compose.onNodeWithText("When is your baby due?").assertIsDisplayed()
        compose.onNodeWithText("Bleeding from the vagina").assertDoesNotExist()
    }

    @Test
    fun `the photo is credited`() {
        open()
        tap("Help")
        scrollAndTap("Photo credits")
        compose.onNodeWithText("Tine Frank, USAID", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("public domain", substring = true).assertIsDisplayed()
        compose.onNodeWithText("See it on Wikimedia Commons").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `removing dates asks first`() {
        profile.savePregnancy(today.plusDays(112))
        open()
        tap("Due 18 April")
        scrollAndTap("Remove my dates and ticks")
        tap("Cancel")
        assertEquals(today.plusDays(112), profile.dueDate)
        scrollAndTap("Remove my dates and ticks")
        tap("Remove")
        assertNull(profile.dueDate)
        compose.onNodeWithText("When is your baby due?").assertIsDisplayed()
    }

    @Test
    fun `the easter egg still works`() {
        open()
        // The message hides itself after 3 seconds, so the clock is stepped by hand.
        compose.mainClock.autoAdvance = false
        repeat(6) {
            // The page title says Help too, so ask for the tab.
            compose.onNode(isSelectable() and hasText("Help")).performClick()
            compose.mainClock.advanceTimeByFrame()
        }
        compose.mainClock.advanceTimeBy(300)
        assertTrue(compose.onAllNodesWithText("Wayback Machine", substring = true).fetchSemanticsNodes().isNotEmpty())
    }
}
