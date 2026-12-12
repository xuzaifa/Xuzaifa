package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tasbihDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "heart_tasbih_prefs"
)

data class PersistedTasbihData(
    val selectedDhikrIndex: Int = 0,
    val target: Int = 33,
    val currentCount: Int = 0,
    val rounds: Int = 0,
    val totalToday: Int = 0,
    val lastActiveDate: String = "",
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val isDarkTheme: Boolean? = null,
    val customArabic: String = "ذِكْرُ اللَّهِ",
    val customTranslit: String = "Custom Dhikr",
    val customMeaning: String = "Tap mindfully with your personal remembrance",
)

interface TasbihStorage {
    val data: Flow<PersistedTasbihData>
    suspend fun saveState(update: (PersistedTasbihData) -> PersistedTasbihData)
}

class DataStoreTasbihStorage(
    private val context: Context,
) : TasbihStorage {

    override val data: Flow<PersistedTasbihData> = context.tasbihDataStore.data.map { prefs ->
        val today = currentDayKey()
        val storedDate = prefs[KEY_LAST_DATE] ?: today
        val totalToday = if (storedDate == today) prefs[KEY_TOTAL_TODAY] ?: 0 else 0
        val darkPref = when (prefs[KEY_THEME_MODE]) {
            "DARK" -> true
            "LIGHT" -> false
            else -> null
        }
        PersistedTasbihData(
            selectedDhikrIndex = prefs[KEY_SELECTED_DHIKR] ?: 0,
            target = prefs[KEY_TARGET] ?: 33,
            currentCount = prefs[KEY_CURRENT_COUNT] ?: 0,
            rounds = prefs[KEY_ROUNDS] ?: 0,
            totalToday = totalToday,
            lastActiveDate = today,
            soundEnabled = prefs[KEY_SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[KEY_VIBRATION_ENABLED] ?: true,
            isDarkTheme = darkPref,
            customArabic = prefs[KEY_CUSTOM_ARABIC] ?: "ذِكْرُ اللَّهِ",
            customTranslit = prefs[KEY_CUSTOM_TRANSLIT] ?: "Custom Dhikr",
            customMeaning = prefs[KEY_CUSTOM_MEANING]
                ?: "Tap mindfully with your personal remembrance",
        )
    }

    override suspend fun saveState(update: (PersistedTasbihData) -> PersistedTasbihData) {
        context.tasbihDataStore.edit { prefs ->
            val today = currentDayKey()
            val storedDate = prefs[KEY_LAST_DATE] ?: today
            val current = PersistedTasbihData(
                selectedDhikrIndex = prefs[KEY_SELECTED_DHIKR] ?: 0,
                target = prefs[KEY_TARGET] ?: 33,
                currentCount = prefs[KEY_CURRENT_COUNT] ?: 0,
                rounds = prefs[KEY_ROUNDS] ?: 0,
                totalToday = if (storedDate == today) prefs[KEY_TOTAL_TODAY] ?: 0 else 0,
                lastActiveDate = today,
                soundEnabled = prefs[KEY_SOUND_ENABLED] ?: true,
                vibrationEnabled = prefs[KEY_VIBRATION_ENABLED] ?: true,
                isDarkTheme = when (prefs[KEY_THEME_MODE]) {
                    "DARK" -> true
                    "LIGHT" -> false
                    else -> null
                },
                customArabic = prefs[KEY_CUSTOM_ARABIC] ?: "ذِكْرُ اللَّهِ",
                customTranslit = prefs[KEY_CUSTOM_TRANSLIT] ?: "Custom Dhikr",
                customMeaning = prefs[KEY_CUSTOM_MEANING]
                    ?: "Tap mindfully with your personal remembrance",
            )
            val next = update(current)
            prefs[KEY_SELECTED_DHIKR] = next.selectedDhikrIndex
            prefs[KEY_TARGET] = next.target
            prefs[KEY_CURRENT_COUNT] = next.currentCount
            prefs[KEY_ROUNDS] = next.rounds
            prefs[KEY_TOTAL_TODAY] = next.totalToday
            prefs[KEY_LAST_DATE] = today
            prefs[KEY_SOUND_ENABLED] = next.soundEnabled
            prefs[KEY_VIBRATION_ENABLED] = next.vibrationEnabled
            when (next.isDarkTheme) {
                true -> prefs[KEY_THEME_MODE] = "DARK"
                false -> prefs[KEY_THEME_MODE] = "LIGHT"
                null -> prefs.remove(KEY_THEME_MODE)
            }
            prefs[KEY_CUSTOM_ARABIC] = next.customArabic
            prefs[KEY_CUSTOM_TRANSLIT] = next.customTranslit
            prefs[KEY_CUSTOM_MEANING] = next.customMeaning
        }
    }

    private fun currentDayKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    private companion object {
        val KEY_SELECTED_DHIKR = intPreferencesKey("selected_dhikr_index")
        val KEY_TARGET = intPreferencesKey("target")
        val KEY_CURRENT_COUNT = intPreferencesKey("current_count")
        val KEY_ROUNDS = intPreferencesKey("rounds")
        val KEY_TOTAL_TODAY = intPreferencesKey("total_today")
        val KEY_LAST_DATE = stringPreferencesKey("last_active_date")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_CUSTOM_ARABIC = stringPreferencesKey("custom_arabic")
        val KEY_CUSTOM_TRANSLIT = stringPreferencesKey("custom_translit")
        val KEY_CUSTOM_MEANING = stringPreferencesKey("custom_meaning")
    }
}
