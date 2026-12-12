package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PersistedTasbihData
import com.example.data.TasbihStorage
import com.example.model.DhikrCatalog
import com.example.model.DhikrPreset
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TasbihUiState(
    val selectedDhikrIndex: Int = 0,
    val target: Int = 33,
    val currentCount: Int = 0,
    val rounds: Int = 0,
    val totalToday: Int = 0,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val isDarkTheme: Boolean? = null,
    val customArabic: String = "ذِكْرُ اللَّهِ",
    val customTranslit: String = "Custom Dhikr",
    val customMeaning: String = "Tap mindfully with your personal remembrance",
    val tapBurstId: Long = 0L,
    val isLoaded: Boolean = false,
) {
    val activeDhikr: DhikrPreset
        get() {
            val base = DhikrCatalog.presets.getOrElse(selectedDhikrIndex) { DhikrCatalog.presets.first() }
            return if (base.isCustom) {
                base.copy(
                    arabic = customArabic,
                    transliteration = customTranslit,
                    meaning = customMeaning,
                )
            } else {
                base
            }
        }

    val isRoundComplete: Boolean
        get() = target > 0 && currentCount >= target

    val waterProgress: Float
        get() = when {
            target > 0 -> (currentCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
            currentCount == 0 -> 0f
            else -> {
                val mod = currentCount % 33
                if (mod == 0) 1f else mod / 33f
            }
        }
}

sealed interface TasbihFeedbackEvent {
    data class Tap(val sound: Boolean, val vibrate: Boolean) : TasbihFeedbackEvent
    data class RoundCompleted(val sound: Boolean, val vibrate: Boolean) : TasbihFeedbackEvent
}

class TasbihViewModel(
    private val storage: TasbihStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasbihUiState())
    val uiState: StateFlow<TasbihUiState> = _uiState.asStateFlow()

    private val _feedbackEvents = MutableSharedFlow<TasbihFeedbackEvent>(extraBufferCapacity = 16)
    val feedbackEvents: SharedFlow<TasbihFeedbackEvent> = _feedbackEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            storage.data.collect { persisted ->
                _uiState.update { current ->
                    current.copy(
                        selectedDhikrIndex = persisted.selectedDhikrIndex
                            .coerceIn(0, DhikrCatalog.presets.lastIndex),
                        target = persisted.target,
                        currentCount = persisted.currentCount,
                        rounds = persisted.rounds,
                        totalToday = persisted.totalToday,
                        soundEnabled = persisted.soundEnabled,
                        vibrationEnabled = persisted.vibrationEnabled,
                        isDarkTheme = persisted.isDarkTheme,
                        customArabic = persisted.customArabic,
                        customTranslit = persisted.customTranslit,
                        customMeaning = persisted.customMeaning,
                        isLoaded = true,
                    )
                }
            }
        }
    }

    fun onTapHeart() {
        val current = _uiState.value
        val nextCount: Int
        val nextRounds: Int
        val completedNow: Boolean

        if (current.target > 0) {
            if (current.currentCount >= current.target) {
                nextCount = 1
                nextRounds = current.rounds
                completedNow = nextCount == current.target
            } else {
                nextCount = current.currentCount + 1
                completedNow = nextCount == current.target
                nextRounds = if (completedNow) current.rounds + 1 else current.rounds
            }
        } else {
            nextCount = current.currentCount + 1
            completedNow = false
            nextRounds = current.rounds
        }

        val nextTotal = current.totalToday + 1

        _uiState.update {
            it.copy(
                currentCount = nextCount,
                rounds = nextRounds,
                totalToday = nextTotal,
                tapBurstId = it.tapBurstId + 1L,
            )
        }

        if (completedNow) {
            _feedbackEvents.tryEmit(
                TasbihFeedbackEvent.RoundCompleted(
                    sound = current.soundEnabled,
                    vibrate = current.vibrationEnabled,
                )
            )
        } else {
            _feedbackEvents.tryEmit(
                TasbihFeedbackEvent.Tap(
                    sound = current.soundEnabled,
                    vibrate = current.vibrationEnabled,
                )
            )
        }

        persist { data ->
            data.copy(
                currentCount = nextCount,
                rounds = nextRounds,
                totalToday = nextTotal,
            )
        }
    }

    fun onUndo() {
        val current = _uiState.value
        if (current.currentCount <= 0) return

        val wasAtTarget = current.target > 0 && current.currentCount == current.target
        val nextCount = current.currentCount - 1
        val nextRounds = if (wasAtTarget && current.rounds > 0) current.rounds - 1 else current.rounds
        val nextTotal = (current.totalToday - 1).coerceAtLeast(0)

        _uiState.update {
            it.copy(
                currentCount = nextCount,
                rounds = nextRounds,
                totalToday = nextTotal,
            )
        }

        persist { data ->
            data.copy(
                currentCount = nextCount,
                rounds = nextRounds,
                totalToday = nextTotal,
            )
        }
    }

    fun onResetCurrentCount() {
        _uiState.update { it.copy(currentCount = 0) }
        persist { it.copy(currentCount = 0) }
    }

    fun onResetToday() {
        _uiState.update {
            it.copy(
                currentCount = 0,
                rounds = 0,
                totalToday = 0,
            )
        }
        persist {
            it.copy(
                currentCount = 0,
                rounds = 0,
                totalToday = 0,
            )
        }
    }

    fun onSelectDhikr(index: Int) {
        val clamped = index.coerceIn(0, DhikrCatalog.presets.lastIndex)
        _uiState.update {
            it.copy(
                selectedDhikrIndex = clamped,
                currentCount = 0,
            )
        }
        persist {
            it.copy(
                selectedDhikrIndex = clamped,
                currentCount = 0,
            )
        }
    }

    fun onSelectTarget(target: Int) {
        val current = _uiState.value
        val adjustedCount = if (target > 0 && current.currentCount > target) 0 else current.currentCount
        _uiState.update {
            it.copy(
                target = target,
                currentCount = adjustedCount,
            )
        }
        persist {
            it.copy(
                target = target,
                currentCount = adjustedCount,
            )
        }
    }

    fun onToggleSound() {
        val next = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = next) }
        persist { it.copy(soundEnabled = next) }
    }

    fun onToggleVibration() {
        val next = !_uiState.value.vibrationEnabled
        _uiState.update { it.copy(vibrationEnabled = next) }
        persist { it.copy(vibrationEnabled = next) }
    }

    fun onToggleTheme(currentlyDark: Boolean) {
        val nextDark = !currentlyDark
        _uiState.update { it.copy(isDarkTheme = nextDark) }
        persist { it.copy(isDarkTheme = nextDark) }
    }

    fun onUpdateCustomDhikr(arabic: String, translit: String, meaning: String) {
        val cleanArabic = arabic.trim().ifEmpty { "ذِكْرُ اللَّهِ" }
        val cleanTranslit = translit.trim().ifEmpty { "Custom Dhikr" }
        val cleanMeaning = meaning.trim().ifEmpty { "Tap mindfully with your personal remembrance" }
        _uiState.update {
            it.copy(
                selectedDhikrIndex = DhikrCatalog.presets.lastIndex,
                customArabic = cleanArabic,
                customTranslit = cleanTranslit,
                customMeaning = cleanMeaning,
            )
        }
        persist {
            it.copy(
                selectedDhikrIndex = DhikrCatalog.presets.lastIndex,
                customArabic = cleanArabic,
                customTranslit = cleanTranslit,
                customMeaning = cleanMeaning,
            )
        }
    }

    private fun persist(transform: (PersistedTasbihData) -> PersistedTasbihData) {
        viewModelScope.launch {
            storage.saveState(transform)
        }
    }

    class Factory(private val storage: TasbihStorage) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TasbihViewModel(storage) as T
        }
    }
}
