package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.ComplexityLevel
import com.example.model.GrooveStyle
import com.example.model.SubdivisionPreference
import com.example.rhythm.RhythmGenerator
import com.example.ui.PulseGridScreen
import com.example.ui.PulseGridUiState
import com.example.ui.theme.PulseGridTheme
import java.util.Locale
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read ukrainian and english strings from localized contexts`() {
    val base = ApplicationProvider.getApplicationContext<Context>()

    val ukConfig = Configuration(base.resources.configuration).apply {
      setLocales(LocaleList(Locale.forLanguageTag("uk")))
    }
    val ukContext = base.createConfigurationContext(ukConfig)
    assertEquals("PulseGrid", ukContext.getString(R.string.app_name))
    assertEquals("Грати", ukContext.getString(R.string.action_play))
    assertEquals("Новий ритм", ukContext.getString(R.string.action_new_pattern))
    assertEquals("Кік", ukContext.getString(R.string.voice_kick))
    assertEquals("Снейр", ukContext.getString(R.string.voice_snare))
    assertEquals("Хет", ukContext.getString(R.string.voice_hat))

    val enConfig = Configuration(base.resources.configuration).apply {
      setLocales(LocaleList(Locale.forLanguageTag("en")))
    }
    val enContext = base.createConfigurationContext(enConfig)
    assertEquals("PulseGrid", enContext.getString(R.string.app_name))
    assertEquals("Play", enContext.getString(R.string.action_play))
    assertEquals("New Pattern", enContext.getString(R.string.action_new_pattern))
    assertEquals("Kick", enContext.getString(R.string.voice_kick))
    assertEquals("Snare", enContext.getString(R.string.voice_snare))
    assertEquals("Hi-Hat", enContext.getString(R.string.voice_hat))
  }

  @Test
  fun `spoilers start collapsed, language toggles, and all four bars render`() {
    val gen = RhythmGenerator(Random(11))
    val current = gen.generateFourBarSequence(GrooveStyle.HIP_HOP, ComplexityLevel.RANDOM, 1L)
    val next = gen.generateFourBarSequence(GrooveStyle.HIP_HOP, ComplexityLevel.RANDOM, 2L)
    val state = PulseGridUiState(currentSequence = current, nextSequence = next)

    var selectedStyle = state.style
    var selectedComplexity = state.complexity
    var selectedSubdivision = state.subdivisionPreference
    var selectedLanguage = state.language

    composeTestRule.setContent {
      PulseGridTheme {
        PulseGridScreen(
          uiState = state,
          onTogglePlayPause = {},
          onRegenerateNow = {},
          onRerollUpcoming = {},
          onAdjustBpm = {},
          onSetBpm = {},
          onTapTempo = {},
          onSelectStyle = { selectedStyle = it },
          onSelectComplexity = { selectedComplexity = it },
          onSelectSubdivisionPreference = { selectedSubdivision = it },
          onSelectLanguage = { selectedLanguage = it },
          onToggleContinuous = {},
          onToggleMixedMeters = {},
          onSetBarTimeSignature = { _, _ -> },
          onSetBarSubdivision = { _, _ -> },
          onToggleBarLoop = {},
          onClearBarLoop = {},
          onRemoveBar = {},
          onAddBar = {},
          onToggleMuteVoice = {},
          onToggleClick = {},
          onToggleSwing = {},
          onToggleStep = { _, _, _ -> },
        )
      }
    }

    composeTestRule.onNodeWithTag("language_toggle_button").assertIsDisplayed().performClick()
    assertEquals(AppLanguage.ENGLISH, selectedLanguage)

    composeTestRule.onNodeWithTag("style_spoiler_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("complexity_spoiler_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("subdivision_spoiler_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("style_chip_polyrhythm").assertDoesNotExist()
    composeTestRule.onNodeWithTag("complexity_chip_complex").assertDoesNotExist()
    composeTestRule.onNodeWithTag("subdivision_chip_sextuplet").assertDoesNotExist()

    composeTestRule.onNodeWithTag("bar_card_1").assertExists()
    composeTestRule.onNodeWithTag("bar_card_2").assertExists()
    composeTestRule.onNodeWithTag("bar_card_3").assertExists()
    composeTestRule.onNodeWithTag("bar_card_4").assertExists()

    composeTestRule.onNodeWithTag("style_spoiler_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("style_chip_polyrhythm").performScrollTo().performClick()
    assertEquals(GrooveStyle.POLYRHYTHM, selectedStyle)

    composeTestRule.onNodeWithTag("complexity_spoiler_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("complexity_chip_complex").performScrollTo().performClick()
    assertEquals(ComplexityLevel.COMPLEX, selectedComplexity)

    composeTestRule.onNodeWithTag("subdivision_spoiler_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("subdivision_chip_sextuplet").performScrollTo().performClick()
    assertEquals(SubdivisionPreference.SEXTUPLET, selectedSubdivision)
    assertTrue(GrooveStyle.POLYRHYTHM.displayName == "Поліритмія")
  }
}
