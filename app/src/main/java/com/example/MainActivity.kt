package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.TasbihAudioPlayer
import com.example.data.DataStoreTasbihStorage
import com.example.ui.TasbihFeedbackEvent
import com.example.ui.TasbihScreen
import com.example.ui.TasbihViewModel
import com.example.ui.theme.HeartTasbihTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val storage = DataStoreTasbihStorage(applicationContext)

        setContent {
            val viewModel: TasbihViewModel = viewModel(
                factory = TasbihViewModel.Factory(storage),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val effectiveDarkTheme = uiState.isDarkTheme ?: systemDark

            val audioPlayer = remember { TasbihAudioPlayer() }
            val haptics = LocalHapticFeedback.current

            DisposableEffect(Unit) {
                onDispose {
                    audioPlayer.release()
                }
            }

            LaunchedEffect(effectiveDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (effectiveDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (effectiveDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }

            LaunchedEffect(viewModel) {
                viewModel.feedbackEvents.collect { event ->
                    when (event) {
                        is TasbihFeedbackEvent.Tap -> {
                            if (event.sound) {
                                audioPlayer.playTap()
                            }
                            if (event.vibrate) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                        is TasbihFeedbackEvent.RoundCompleted -> {
                            if (event.sound) {
                                audioPlayer.playRoundComplete()
                            }
                            if (event.vibrate) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                delay(95L)
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    }
                }
            }

            HeartTasbihTheme(darkTheme = effectiveDarkTheme) {
                TasbihScreen(
                    uiState = uiState,
                    isDarkTheme = effectiveDarkTheme,
                    onTapHeart = viewModel::onTapHeart,
                    onUndo = viewModel::onUndo,
                    onResetCurrentCount = viewModel::onResetCurrentCount,
                    onResetToday = viewModel::onResetToday,
                    onSelectDhikr = viewModel::onSelectDhikr,
                    onSelectTarget = viewModel::onSelectTarget,
                    onToggleSound = viewModel::onToggleSound,
                    onToggleVibration = viewModel::onToggleVibration,
                    onToggleTheme = { viewModel.onToggleTheme(effectiveDarkTheme) },
                    onUpdateCustomDhikr = viewModel::onUpdateCustomDhikr,
                )
            }
        }
    }
}
