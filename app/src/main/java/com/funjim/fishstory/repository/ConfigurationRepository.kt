package com.funjim.fishstory.repository

import com.funjim.fishstory.model.DisplaySettings
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.funjim.fishstory.model.AppSettings
import com.funjim.fishstory.model.FishSettings
import com.funjim.fishstory.model.LengthSettings
import com.funjim.fishstory.model.PreferencesKeys
import com.funjim.fishstory.model.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

interface ConfigurationRepository {
    val appSettings: Flow<AppSettings>

    suspend fun updateCautionBlinkInterval(intervalMs: Long)
    suspend fun updateColorTheme(colorTheme: String)
    suspend fun updateExpandHighlightCards(expand: Boolean)
    suspend fun updateScrollBarOnLeft(onLeft: Boolean)
    suspend fun updateShowHelp(show: Boolean)
    suspend fun updateShowAllCategories(showAll: Boolean)
    suspend fun updateUseImperialUnits(useImperial: Boolean)
    suspend fun updateVerboseCards(verbose: Boolean)

    suspend fun preserveFishArtifacts(preserve: Boolean)
    suspend fun updateShowHole(show: Boolean)
}


class ConfigurationRepositoryImpl(
    private val context: Context
) : ConfigurationRepository {

    override val appSettings: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            AppSettings(
                display = DisplaySettings(
                    cautionBlinkInterval = preferences[PreferencesKeys.CAUTION_BLINK_INTERVAL] ?: 1000L,
                    colorTheme = preferences[PreferencesKeys.COLOR_THEME] ?: "App Default",
                    expandHighlightCards = preferences[PreferencesKeys.EXPAND_HIGHLIGHT_CARDS] ?: true,
                    scrollbarOnLeft = preferences[PreferencesKeys.SCROLLBAR_ON_LEFT] ?: false,
                    showHelp = preferences[PreferencesKeys.SHOW_HELP] ?: false,
                    showAllCategories = preferences[PreferencesKeys.SHOW_ALL_CATEGORIES] ?: false,
                    useImperialUnits = preferences[PreferencesKeys.USE_IMPERIAL_UNITS] ?: true,
                    verboseCards = preferences[PreferencesKeys.VERBOSE_CARDS] ?: true,
                ),
                fish = FishSettings(
                    preserveFishArtifacts = preferences[PreferencesKeys.PRESERVE_FISH_ARTIFACTS] ?: true,
                    showBait = preferences[PreferencesKeys.SHOW_FISH_BAIT] ?: true,
                    showHoleNumber = preferences[PreferencesKeys.SHOW_FISH_HOLE_NUMBER] ?: true,
                    showKept = preferences[PreferencesKeys.SHOW_FISH_KEPT] ?: true,
                    showLength = preferences[PreferencesKeys.SHOW_FISH_LENGTH] ?: true,
                    showWeight = preferences[PreferencesKeys.SHOW_FISH_WEIGHT] ?: true
                ),
                length = LengthSettings(
                    maxBaitNameLength = preferences[PreferencesKeys.MAX_LENGTH_BAIT_NAME] ?: 40,
                    maxBodyOfWaterNameLength = preferences[PreferencesKeys.MAX_LENGTH_BODY_OF_WATER_NAME] ?: 60,
                    maxColorNameLength = preferences[PreferencesKeys.MAX_LENGTH_COLOR_NAME] ?: 30,
                    maxEventNameLength = preferences[PreferencesKeys.MAX_LENGTH_EVENT_NAME] ?: 60,
                    maxFishermanNameLength = preferences[PreferencesKeys.MAX_LENGTH_FISHERMAN_NAME] ?: 30,
                    maxFishingMethodNameLength = preferences[PreferencesKeys.MAX_LENGTH_FISHING_METHOD_NAME] ?: 40,
                    maxLimitNameLength = preferences[PreferencesKeys.MAX_LENGTH_LIMIT_NAME] ?: 60,
                    maxLureNameLength = preferences[PreferencesKeys.MAX_LENGTH_LURE_NAME] ?: 60,
                    maxSkyConditionNameLength = preferences[PreferencesKeys.MAX_LENGTH_SKY_CONDITION_NAME] ?: 40,
                    maxSpeciesNameLength = preferences[PreferencesKeys.MAX_LENGTH_SPECIES_NAME] ?: 30,
                    maxTackleBoxNameLength = preferences[PreferencesKeys.MAX_LENGTH_TACKLE_BOX_NAME] ?: 40,
                    maxTripNameLength = preferences[PreferencesKeys.MAX_LENGTH_TRIP_NAME] ?: 60,
                    maxWaterClarityNameLength = preferences[PreferencesKeys.MAX_LENGTH_WATER_CLARITY_NAME] ?: 40
                )
            )
        }

    override suspend fun updateCautionBlinkInterval(intervalMs: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CAUTION_BLINK_INTERVAL] = intervalMs
        }
    }

    override suspend fun updateColorTheme(colorTheme: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COLOR_THEME] = colorTheme
        }
    }
    override suspend fun updateExpandHighlightCards(expand: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.EXPAND_HIGHLIGHT_CARDS] = expand
        }
    }
    override suspend fun updateScrollBarOnLeft(onLeft: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SCROLLBAR_ON_LEFT] = onLeft
        }
    }
    override suspend fun updateShowHelp(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_HELP] = show
        }
    }

    override suspend fun updateShowAllCategories(showAll: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_ALL_CATEGORIES] = showAll
        }
    }

    override suspend fun updateUseImperialUnits(useImperial: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USE_IMPERIAL_UNITS] = useImperial
        }
    }

    override suspend fun updateVerboseCards(verbose: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VERBOSE_CARDS] = verbose
        }
    }

    override suspend fun preserveFishArtifacts(preserve: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PRESERVE_FISH_ARTIFACTS] = preserve
        }
    }
    override suspend fun updateShowHole(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_FISH_HOLE_NUMBER] = show
        }
    }
}