package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.ui.PulseGridScreen
import com.example.ui.RhythmViewModel
import com.example.ui.theme.PulseGridTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
    )
    setContent {
      PulseGridTheme {
        val baseContext = LocalContext.current
        val prefs = remember(baseContext) {
          baseContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
        val viewModel: RhythmViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(prefs) {
          val saved = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.UKRAINIAN.code))
          viewModel.selectLanguage(saved)
        }

        val localizedContext = remember(baseContext, uiState.language) {
          val config = Configuration(baseContext.resources.configuration)
          config.setLocales(LocaleList(Locale.forLanguageTag(uiState.language.localeTag)))
          baseContext.createConfigurationContext(config)
        }
        val localizedConfig = remember(localizedContext) {
          localizedContext.resources.configuration
        }

        CompositionLocalProvider(
          LocalContext provides localizedContext,
          LocalConfiguration provides localizedConfig,
        ) {
          Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
          ) { innerPadding ->
            PulseGridScreen(
              uiState = uiState,
              onTogglePlayPause = viewModel::togglePlayPause,
              onRegenerateNow = viewModel::regenerateNow,
              onRerollUpcoming = viewModel::rerollUpcoming,
              onAdjustBpm = viewModel::adjustBpm,
              onSetBpm = viewModel::setBpm,
              onTapTempo = viewModel::tapTempo,
              onSelectStyle = viewModel::selectStyle,
              onSelectComplexity = viewModel::selectComplexity,
              onSelectSubdivisionPreference = viewModel::selectSubdivisionPreference,
              onSelectLanguage = { lang ->
                viewModel.selectLanguage(lang)
                prefs.edit().putString(KEY_LANGUAGE, lang.code).apply()
              },
              onToggleContinuous = viewModel::toggleContinuousMode,
              onToggleMixedMeters = viewModel::toggleMixedMeters,
              onSetBarTimeSignature = viewModel::setBarTimeSignature,
              onSetBarSubdivision = viewModel::setBarSubdivision,
              onToggleBarLoop = viewModel::toggleBarLoop,
              onClearBarLoop = viewModel::clearBarLoop,
              onRemoveBar = viewModel::removeBar,
              onAddBar = viewModel::addBar,
              onToggleMuteVoice = viewModel::toggleMuteVoice,
              onToggleClick = viewModel::toggleClick,
              onToggleSwing = viewModel::toggleSwing,
              onToggleStep = viewModel::toggleStep,
              modifier = Modifier.padding(innerPadding),
            )
          }
        }
      }
    }
  }

  private companion object {
    const val PREFS_NAME = "pulsegrid_prefs"
    const val KEY_LANGUAGE = "language"
  }
}
