package com.funjim.fishstory.model

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(name = "app_display_settings")

object PreferencesKeys {
    val CAUTION_BLINK_INTERVAL = longPreferencesKey("caution_blink_interval")
    val COLOR_THEME = stringPreferencesKey("color_theme")
    val EXPAND_HIGHLIGHT_CARDS = booleanPreferencesKey("expand_highlight_cards")
    val SCROLLBAR_ON_LEFT = booleanPreferencesKey("scrollbar_on_left")
    val SHOW_ALL_CATEGORIES = booleanPreferencesKey("show_all_categories")
    val SHOW_HELP = booleanPreferencesKey("show_help")
    val SHOW_LOCATION_MAP = booleanPreferencesKey("show_location_map")
    val USE_IMPERIAL_UNITS = booleanPreferencesKey("use_imperial_units")
    val VERBOSE_CARDS = booleanPreferencesKey("verbose_cards")

    val MAX_LENGTH_BAIT_NAME = intPreferencesKey("max_length_bait_name")
    val MAX_LENGTH_BODY_OF_WATER_NAME = intPreferencesKey("max_length_body_of_water_name")
    val MAX_LENGTH_COLOR_NAME = intPreferencesKey("max_length_color_name")
    val MAX_LENGTH_EVENT_NAME = intPreferencesKey("max_length_event_name")
    val MAX_LENGTH_FISHERMAN_NAME = intPreferencesKey("max_length_fisherman_name")
    val MAX_LENGTH_FISHING_METHOD_NAME = intPreferencesKey("max_length_fishing_method_name")
    val MAX_LENGTH_LIMIT_NAME = intPreferencesKey("max_length_limit_name")
    val MAX_LENGTH_LURE_NAME = intPreferencesKey("max_length_lure_name")
    val MAX_LENGTH_SKY_CONDITION_NAME = intPreferencesKey("max_length_sky_name")
    val MAX_LENGTH_SPECIES_NAME = intPreferencesKey("max_length_species_name")
    val MAX_LENGTH_TACKLE_BOX_NAME = intPreferencesKey("max_length_tackle_box_name")
    val MAX_LENGTH_TRIP_NAME = intPreferencesKey("max_length_trip_name")
    val MAX_LENGTH_WATER_CLARITY_NAME = intPreferencesKey("max_length_water_clarity_name")

    val PRESERVE_FISH_ARTIFACTS = booleanPreferencesKey("preserve_fish_artifacts")
    val SHOW_FISH_BAIT = booleanPreferencesKey("show_fish_bait")
    val SHOW_FISH_HOLE_NUMBER = booleanPreferencesKey("show_fish_hole_number")
    val SHOW_FISH_KEPT = booleanPreferencesKey("show_fish_kept")
    val SHOW_FISH_LENGTH = booleanPreferencesKey("show_fish_length")
    val SHOW_FISH_WEIGHT = booleanPreferencesKey("show_fish_weight")
}

data class AppSettings(
    val display: DisplaySettings = DisplaySettings(),
    val fish: FishSettings = FishSettings(),
    val length: LengthSettings = LengthSettings()
)

data class DisplaySettings(
    val cautionBlinkInterval: Long = 1000L,
    val colorTheme: String = "App Default",
    val expandHighlightCards: Boolean = true,
    val scrollbarOnLeft: Boolean = false,
    val showAllCategories: Boolean = false,
    val showHelp: Boolean = false,
    val useImperialUnits: Boolean = true,
    val verboseCards: Boolean = true,
)

data class FishSettings(
    val preserveFishArtifacts: Boolean = true,
    val showBait: Boolean = true,
    val showHoleNumber: Boolean = true,
    val showKept: Boolean = true,
    val showLength: Boolean = true,
    val showWeight: Boolean = false
)

data class LengthSettings(
    val maxBaitNameLength: Int = 40,
    val maxBodyOfWaterNameLength: Int = 60,
    val maxColorNameLength: Int = 30,
    val maxEventNameLength: Int = 60,
    val maxFishermanNameLength: Int = 30,
    val maxFishingMethodNameLength: Int = 40,
    val maxLimitNameLength: Int = 60,
    val maxLureNameLength: Int = 60,
    val maxSkyConditionNameLength: Int = 40,
    val maxSpeciesNameLength: Int = 30,
    val maxTackleBoxNameLength: Int = 40,
    val maxTripNameLength: Int = 60,
    val maxWaterClarityNameLength: Int = 40
)