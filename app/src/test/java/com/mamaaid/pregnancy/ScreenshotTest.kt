package com.mamaaid.pregnancy

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.mamaaid.pregnancy.data.Language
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

private const val PHONE = "w360dp-h760dp-xhdpi"
private const val LONG = "w360dp-h1900dp-xhdpi"
private const val SMALL = "w320dp-h568dp-xhdpi"
private const val SHARP = "w411dp-h731dp-420dpi"

/** Draws each screen to app/build/screens so changes can be looked at without a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = PHONE)
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 27)
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun shoot(
        name: String,
        route: String = "home",
        language: Language = Language.ENGLISH,
        dark: Boolean = false,
        fontScale: Float = 1f,
        taps: List<String> = emptyList(),
        setUp: ProfileStore.() -> Unit = {},
    ) {
        val languageManager = LanguageManager(context).apply { set(language) }
        val profile = ProfileStore(context).apply(setUp)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                MamaAidTheme(darkTheme = dark) {
                    MamaAidApp(languageManager, profile, today, startRoute = route)
                }
            }
        }
        taps.forEach { compose.onNodeWithText(it).performClick() }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/screens/$name.png")
    }

    private val week24: ProfileStore.() -> Unit = {
        savePregnancy(today.plusDays(112))
        setVisitDone(1, true)
        setVisitDone(2, true)
    }

    /** Eleven weeks old, with the birth and 6-week vaccines ticked. */
    private val baby: ProfileStore.() -> Unit = {
        saveBirth(today.minusWeeks(11))
        setDosesGiven(
            Vaccines.ALL.filter { it.visit in setOf(VaccineVisit.BIRTH, VaccineVisit.WEEK_6) }.map { it.id }
        )
    }

    @Test fun home_new() = shoot("01-home-new")
    @Test fun home_pregnant() = shoot("02-home-pregnant", setUp = week24)
    @Test fun home_pregnant_dark() = shoot("03-home-pregnant-dark", dark = true, setUp = week24)
    @Test fun home_pregnant_luganda() = shoot("04-home-pregnant-luganda", language = Language.LUGANDA, setUp = week24)
    @Test fun home_baby() = shoot("05-home-baby", setUp = baby)
    @Test fun home_past_due() = shoot("06-home-past-due", setUp = { savePregnancy(today.minusDays(8)) })
    @Test fun home_large_text() = shoot("07-home-large-text", fontScale = 1.6f, setUp = week24)

    @Test @Config(qualifiers = SMALL)
    fun home_small_phone() = shoot("08-home-small-phone", language = Language.LUGANDA)

    @Test @Config(qualifiers = SMALL)
    fun home_small_english() = shoot("23-home-small-pregnant", setUp = week24)

    // Pictures are easy to get wrong on screens with more pixels than the picture has
    @Test @Config(qualifiers = SHARP)
    fun home_sharp_phone() = shoot("26-home-sharp-phone", setUp = week24)

    @Test @Config(qualifiers = SHARP)
    fun home_baby_sharp_phone() = shoot("27-home-baby-sharp-phone", setUp = baby)

    @Test fun home_new_large_text() = shoot("24-home-new-large-text", fontScale = 1.6f)
    @Test fun help_dark() = shoot("25-help-dark", route = "help", dark = true)

    @Test @Config(qualifiers = LONG)
    fun home_both() = shoot("09-home-pregnant-with-toddler", setUp = {
        saveBirth(today.minusMonths(16))
        savePregnancy(today.plusDays(150))
    })

    @Test @Config(qualifiers = LONG)
    fun mother() = shoot("10-mother", route = "mother", setUp = week24)

    @Test @Config(qualifiers = LONG)
    fun mother_luganda_dark() =
        shoot("11-mother-luganda-dark", route = "mother", language = Language.LUGANDA, dark = true, setUp = week24)

    @Test @Config(qualifiers = LONG)
    fun child_new() = shoot("12-child-new", route = "child")

    @Test @Config(qualifiers = LONG)
    fun child() = shoot("13-child", route = "child", taps = listOf("Five-in-one vaccine"), setUp = baby)

    @Test @Config(qualifiers = LONG)
    fun child_luganda_dark() =
        shoot("14-child-luganda-dark", route = "child", language = Language.LUGANDA, dark = true, setUp = baby)

    /** A family that starts using the app late. */
    @Test @Config(qualifiers = LONG)
    fun child_late() = shoot("22-child-not-ticked", route = "child", setUp = { saveBirth(today.minusMonths(7)) })

    @Test @Config(qualifiers = LONG)
    fun help() = shoot("15-help", route = "help", taps = listOf("Are vaccines safe for my baby?"))

    @Test @Config(qualifiers = LONG)
    fun danger() = shoot("16-danger", route = "danger/home")

    @Test
    fun danger_luganda() = shoot("17-danger-luganda", route = "danger/home", language = Language.LUGANDA)

    @Test @Config(qualifiers = LONG)
    fun dates() = shoot("18-dates", route = "dates/none", taps = listOf("My due date"), setUp = week24)

    @Test @Config(qualifiers = SMALL)
    fun dates_small_luganda() =
        shoot("19-dates-small-luganda", route = "dates/BIRTH", language = Language.LUGANDA)

    @Test @Config(qualifiers = LONG)
    fun privacy() = shoot("20-privacy", route = "privacy")

    @Test @Config(qualifiers = LONG)
    fun credits() = shoot("28-credits", route = "credits")

    // The pictures in the README
    @Test fun readme_home() = shoot("readme-home", setUp = week24)
    @Test fun readme_child() = shoot("readme-child", route = "child", setUp = baby)
    @Test fun readme_danger() = shoot("readme-danger", route = "danger/home")
    @Test fun readme_mother() = shoot(
        "readme-mother-luganda-dark", route = "mother", language = Language.LUGANDA, dark = true, setUp = week24,
    )

    @Test @Config(qualifiers = "w800dp-h1100dp-hdpi")
    fun tablet() = shoot("21-home-tablet", setUp = week24)
}
