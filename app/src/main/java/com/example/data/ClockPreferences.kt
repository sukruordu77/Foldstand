package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.MintGlow
import com.example.ui.theme.NightVisionRed
import com.example.ui.theme.OneUiIceBlue
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.foldStandDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "foldstand_preferences"
)

enum class ClockStyle {
    ONE_UI_LANDSCAPE,
    STANDBY_ULTRA,
    ANALOG_MINIMAL,
    FLEX_SPLIT
}

enum class ClockAccent(val primaryColor: Color) {
    ICE_WHITE(TextPrimary),
    ONE_UI_BLUE(OneUiIceBlue),
    NIGHT_RED(NightVisionRed),
    WARM_AMBER(AmberGlow),
    MINT_GLOW(MintGlow)
}

data class FoldStandSettings(
    val clockStyle: ClockStyle = ClockStyle.ONE_UI_LANDSCAPE,
    val clockAccent: ClockAccent = ClockAccent.ICE_WHITE,
    val use24HourFormat: Boolean = true,
    val showSeconds: Boolean = false,
    val showDate: Boolean = true,
    val showNotificationIcons: Boolean = true,
    val showStatusStrip: Boolean = true,
    val burnInProtection: Boolean = true,
    val autoDimWithLightSensor: Boolean = true,
    val darkRoomRedMode: Boolean = false,
    val manualBrightness: Float = 0.28f,
    val autoLaunchOnFoldPosture: Boolean = true,
    val forceLandscapeInTentMode: Boolean = true,
    val flexSplitEnabled: Boolean = true,
    val minHingeTriggerAngle: Int = 35,
    val maxHingeTriggerAngle: Int = 145,
    val unpluggedBatteryGuard: Boolean = true,
    val batteryGuardThreshold: Int = 15
)

class ClockPreferencesRepository(private val context: Context) {

    private object Keys {
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_ACCENT = stringPreferencesKey("clock_accent")
        val USE_24H = booleanPreferencesKey("use_24h")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_NOTIFICATION_ICONS = booleanPreferencesKey("show_notification_icons")
        val SHOW_STATUS_STRIP = booleanPreferencesKey("show_status_strip")
        val BURN_IN_PROTECTION = booleanPreferencesKey("burn_in_protection")
        val AUTO_DIM = booleanPreferencesKey("auto_dim")
        val DARK_ROOM_RED = booleanPreferencesKey("dark_room_red")
        val MANUAL_BRIGHTNESS = floatPreferencesKey("manual_brightness")
        val AUTO_LAUNCH_FOLD = booleanPreferencesKey("auto_launch_fold")
        val FORCE_LANDSCAPE_TENT = booleanPreferencesKey("force_landscape_tent")
        val FLEX_SPLIT = booleanPreferencesKey("flex_split")
        val MIN_HINGE_ANGLE = intPreferencesKey("min_hinge_angle")
        val MAX_HINGE_ANGLE = intPreferencesKey("max_hinge_angle")
        val UNPLUGGED_GUARD = booleanPreferencesKey("unplugged_guard")
        val BATTERY_THRESHOLD = intPreferencesKey("battery_threshold")
    }

    val settingsFlow: Flow<FoldStandSettings> = context.foldStandDataStore.data.map { prefs ->
        val styleName = prefs[Keys.CLOCK_STYLE]
        val accentName = prefs[Keys.CLOCK_ACCENT]
        FoldStandSettings(
            clockStyle = ClockStyle.entries.find { it.name == styleName }
                ?: ClockStyle.ONE_UI_LANDSCAPE,
            clockAccent = ClockAccent.entries.find { it.name == accentName }
                ?: ClockAccent.ICE_WHITE,
            use24HourFormat = prefs[Keys.USE_24H] ?: true,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
            showDate = prefs[Keys.SHOW_DATE] ?: true,
            showNotificationIcons = prefs[Keys.SHOW_NOTIFICATION_ICONS] ?: true,
            showStatusStrip = prefs[Keys.SHOW_STATUS_STRIP] ?: true,
            burnInProtection = prefs[Keys.BURN_IN_PROTECTION] ?: true,
            autoDimWithLightSensor = prefs[Keys.AUTO_DIM] ?: true,
            darkRoomRedMode = prefs[Keys.DARK_ROOM_RED] ?: false,
            manualBrightness = (prefs[Keys.MANUAL_BRIGHTNESS] ?: 0.28f).coerceIn(0.05f, 1.0f),
            autoLaunchOnFoldPosture = prefs[Keys.AUTO_LAUNCH_FOLD] ?: true,
            forceLandscapeInTentMode = prefs[Keys.FORCE_LANDSCAPE_TENT] ?: true,
            flexSplitEnabled = prefs[Keys.FLEX_SPLIT] ?: true,
            minHingeTriggerAngle = (prefs[Keys.MIN_HINGE_ANGLE] ?: 35).coerceIn(15, 90),
            maxHingeTriggerAngle = (prefs[Keys.MAX_HINGE_ANGLE] ?: 145).coerceIn(100, 175),
            unpluggedBatteryGuard = prefs[Keys.UNPLUGGED_GUARD] ?: true,
            batteryGuardThreshold = (prefs[Keys.BATTERY_THRESHOLD] ?: 15).coerceIn(5, 40)
        )
    }

    suspend fun setClockStyle(style: ClockStyle) {
        context.foldStandDataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun cycleClockStyle() {
        context.foldStandDataStore.edit { prefs ->
            val current = ClockStyle.entries.find { it.name == prefs[Keys.CLOCK_STYLE] }
                ?: ClockStyle.ONE_UI_LANDSCAPE
            val nextIndex = (current.ordinal + 1) % ClockStyle.entries.size
            prefs[Keys.CLOCK_STYLE] = ClockStyle.entries[nextIndex].name
        }
    }

    suspend fun setClockAccent(accent: ClockAccent) {
        context.foldStandDataStore.edit { prefs ->
            prefs[Keys.CLOCK_ACCENT] = accent.name
            if (accent != ClockAccent.NIGHT_RED) {
                prefs[Keys.DARK_ROOM_RED] = false
            }
        }
    }

    suspend fun setUse24HourFormat(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.USE_24H] = enabled }
    }

    suspend fun setShowSeconds(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.SHOW_SECONDS] = enabled }
    }

    suspend fun setShowDate(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.SHOW_DATE] = enabled }
    }

    suspend fun setShowNotificationIcons(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.SHOW_NOTIFICATION_ICONS] = enabled }
    }

    suspend fun setShowStatusStrip(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.SHOW_STATUS_STRIP] = enabled }
    }

    suspend fun setBurnInProtection(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.BURN_IN_PROTECTION] = enabled }
    }

    suspend fun setAutoDimWithLightSensor(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.AUTO_DIM] = enabled }
    }

    suspend fun setDarkRoomRedMode(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.DARK_ROOM_RED] = enabled }
    }

    suspend fun setManualBrightness(value: Float) {
        context.foldStandDataStore.edit {
            it[Keys.MANUAL_BRIGHTNESS] = value.coerceIn(0.05f, 1.0f)
        }
    }

    suspend fun setAutoLaunchOnFoldPosture(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.AUTO_LAUNCH_FOLD] = enabled }
    }

    suspend fun setForceLandscapeInTentMode(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.FORCE_LANDSCAPE_TENT] = enabled }
    }

    suspend fun setFlexSplitEnabled(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.FLEX_SPLIT] = enabled }
    }

    suspend fun setHingeTriggerRange(minAngle: Int, maxAngle: Int) {
        context.foldStandDataStore.edit {
            it[Keys.MIN_HINGE_ANGLE] = minAngle.coerceIn(15, 90)
            it[Keys.MAX_HINGE_ANGLE] = maxAngle.coerceIn(100, 175)
        }
    }

    suspend fun setUnpluggedBatteryGuard(enabled: Boolean) {
        context.foldStandDataStore.edit { it[Keys.UNPLUGGED_GUARD] = enabled }
    }

    suspend fun setBatteryGuardThreshold(percent: Int) {
        context.foldStandDataStore.edit {
            it[Keys.BATTERY_THRESHOLD] = percent.coerceIn(5, 40)
        }
    }
}
