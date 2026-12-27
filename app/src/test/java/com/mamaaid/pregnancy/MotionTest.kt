package com.mamaaid.pregnancy

import android.content.Context
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.domain.VaccineVisit
import com.mamaaid.pregnancy.domain.Vaccines
import com.mamaaid.pregnancy.ui.theme.MamaAidTheme
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAME = 16L

/** Films the animations frame by frame to app/build/film, so motion can be reviewed like a screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h760dp-xhdpi")
class MotionTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 27)
    private val context: Context = ApplicationProvider.getApplicationContext()
    private var frame = 0

    private fun film(millis: Long, name: String) {
        repeat((millis / FRAME).toInt()) {
            compose.mainClock.advanceTimeBy(FRAME)
            compose.onRoot().captureRoboImage(
                "build/film/$name-%04d.png".format(frame++),
                roborazziOptions = RoborazziOptions(
                    recordOptions = RoborazziOptions.RecordOptions(resizeScale = 0.75),
                ),
            )
        }
    }

    private fun tab(name: String) = compose.onNode(isSelectable() and hasText(name)).performClick()

    private fun open(profile: ProfileStore) {
        compose.mainClock.autoAdvance = false
        compose.setContent { MamaAidTheme { MamaAidApp(LanguageManager(context), profile, today) } }
    }

    @Test
    fun pregnancy() {
        open(ProfileStore(context).apply { savePregnancy(today.plusDays(112)) })
        film(1900, "a") // the cloth is woven
        compose.onNode(isToggleable() and hasText("Clinic visit 3")).performClick()
        film(2200, "a") // the visit is ticked, and the next one arrives
        compose.onNodeWithText("Danger signs").performClick()
        film(1100, "a") // the red band opens into the page
        compose.onNodeWithText("Back").performClick()
        film(700, "a")
        tab("Mother")
        film(900, "a")
        compose.onNode(isSelectable() and hasText("Third")).performClick()
        film(900, "a")
        tab("Help")
        film(900, "a")
        compose.onNodeWithText("Are vaccines safe for my baby?").performClick()
        film(900, "a")
    }

    /** Eleven weeks old, on the day of the 10-week vaccines. */
    @Test
    fun vaccines() {
        open(
            ProfileStore(context).apply {
                saveBirth(today.minusWeeks(11))
                setDosesGiven(Vaccines.ALL.filter { it.visit < VaccineVisit.WEEK_10 }.map { it.id })
            },
        )
        film(1300, "b")
        tab("Child")
        film(900, "b")
        compose.onNodeWithContentDescription("Polio drops, OPV 2").performClick()
        film(900, "b")
        compose.onNodeWithContentDescription("10 weeks").performClick()
        film(1100, "b")
        compose.onNodeWithText("10 weeks").performClick()
        film(700, "b")
        tab("Home")
        film(1500, "b") // the new diamonds are woven here too
    }

    /** The first minute with the app, from no date to a woven cloth. */
    @Test
    fun firstDate() {
        open(ProfileStore(context))
        film(700, "c")
        compose.onNodeWithText("Add a date").performClick()
        film(700, "c") // the page slides up
        compose.onNodeWithText("My due date").performClick()
        film(900, "c") // the calendar unrolls and the page follows it
        repeat(3) {
            compose.onNodeWithContentDescription("Next: Month").performClick()
            film(560, "c")
        }
        compose.onNodeWithContentDescription("21 March 2027").performClick()
        film(700, "c")
        compose.onNodeWithText("Save 21 March").performClick()
        film(2200, "c") // the page slides away and the cloth is woven
    }
}
