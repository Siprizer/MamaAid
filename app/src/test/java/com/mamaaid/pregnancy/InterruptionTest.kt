/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mamaaid.pregnancy.data.LanguageManager
import com.mamaaid.pregnancy.data.ProfileStore
import com.mamaaid.pregnancy.ui.components.PageOver
import com.mamaaid.pregnancy.ui.components.Tab
import com.mamaaid.pregnancy.ui.components.TabStrip
import com.mamaaid.pregnancy.ui.components.silentIf
import com.mamaaid.pregnancy.ui.theme.MamaAidTheme
import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Taps at awkward moments, while something is still moving. Whatever happened on the way, the right
 * page has to end up in the right place.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h760dp-xhdpi")
class InterruptionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val random = Random(2026)
    private val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

    private fun open() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MamaAidTheme {
                MamaAidApp(LanguageManager(compose.activity), ProfileStore(compose.activity), LocalDate.of(2026, 12, 27))
            }
        }
    }

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)
    private fun waitABit() = pass(random.nextLong(16, 420))
    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.mainClock.advanceTimeByFrame()
    }

    /** Page headings start 20 dp, or 40 pixels, from the edge. */
    private fun assertAtRest(title: String) {
        val left = compose.onNode(heading and hasText(title)).assertIsDisplayed().fetchSemanticsNode().boundsInRoot.left
        assertEquals("where '$title' stopped", 40f, left, 1f)
    }

    @Test
    fun `tabs`() {
        val titles = mapOf(
            Tab.HOME to "MamaAid",
            Tab.MOTHER to "Mother's health",
            Tab.CHILD to "Child's vaccines",
            Tab.HELP to "Help",
        )
        open()
        repeat(60) {
            lateinit var last: Tab
            repeat(random.nextInt(2, 8)) {
                last = Tab.entries.random(random)
                compose.onNode(isSelectable() and hasText(last.title.en)).performClick()
                waitABit()
            }
            pass(1500)
            assertAtRest(titles.getValue(last))
        }
    }

    @Test
    fun `pages over the tabs`() {
        open()
        repeat(60) {
            compose.onNodeWithText(listOf("Danger signs", "Add a date").random(random)).performClick()
            pass(random.nextLong(48, 420))
            // The page that is closing may still be under the finger, so this tap can miss.
            repeat(random.nextInt(1, 4)) {
                if (compose.onAllNodesWithText("Back").fetchSemanticsNodes().isNotEmpty()) back()
                waitABit()
                if (random.nextBoolean() && compose.onAllNodesWithText("Back").fetchSemanticsNodes().isEmpty()) {
                    compose.onNodeWithText("Danger signs").performClick()
                    pass(random.nextLong(48, 420))
                }
            }
            pass(1500)
            if (compose.onAllNodesWithText("Back").fetchSemanticsNodes().isNotEmpty()) {
                compose.onNodeWithText("Back").assertIsDisplayed()
                back()
                pass(1500)
            }
            assertAtRest("MamaAid")
        }
    }

    /** If a page were rebuilt while it moves, its cloth would go blank and its list would jump to the top. */
    @Test
    fun `pages are built once and then left alone`() {
        val built = mutableListOf<String>()
        var tab by mutableStateOf(Tab.HOME)
        var over by mutableStateOf<String?>(null)
        compose.setContent {
            val open = remember { Animatable(0f) }
            Box(Modifier.silentIf(over != null)) {
                TabStrip(tab, isCovered = { over != null }) { Built(it.name, built) }
            }
            PageOver(over, open, opening = { null }) { Built(it, built) }
        }
        compose.waitForIdle()
        for (change in listOf({ tab = Tab.MOTHER }, { over = "danger" }, { over = null }, { tab = Tab.HOME })) {
            change()
            compose.waitForIdle()
        }
        val expected = listOf("+HOME", "+MOTHER", "-HOME", "+danger", "-danger", "+HOME", "-MOTHER")
        assertEquals(expected, built)
    }

    @Composable
    private fun Built(name: String, log: MutableList<String>) = DisposableEffect(Unit) {
        log += "+$name"
        onDispose { log += "-$name" }
    }

    @Test
    fun `back returns to home from any tab`() {
        open()
        for (tab in listOf("Mother", "Child", "Help")) {
            compose.onNode(isSelectable() and hasText(tab)).performClick()
            waitABit()
            back()
            pass(1500)
            assertAtRest("MamaAid")
        }
    }

    @Test
    fun `stages of pregnancy`() {
        open()
        compose.onNode(isSelectable() and hasText("Mother")).performClick()
        pass(1500)
        val titles = mapOf("First" to "First trimester", "Second" to "Second trimester", "Third" to "Third trimester")
        repeat(40) {
            lateinit var last: String
            repeat(random.nextInt(2, 6)) {
                last = titles.keys.random(random)
                compose.onNode(isSelectable() and hasText(last)).performClick()
                waitABit()
            }
            pass(1500)
            assertAtRest(titles.getValue(last))
        }
    }
}
