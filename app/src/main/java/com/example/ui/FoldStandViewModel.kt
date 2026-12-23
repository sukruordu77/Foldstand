package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockAccent
import com.example.data.ClockPreferencesRepository
import com.example.data.ClockStyle
import com.example.data.FoldStandSettings
import com.example.sensors.FoldSensorMonitor
import com.example.sensors.FoldSensorState
import com.example.sensors.SystemStatusMonitor
import com.example.sensors.SystemStatusState
import com.example.system.NotificationFeedState
import com.example.system.NotificationIconStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FoldStandViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ClockPreferencesRepository(application)
    private val sensorMonitor = FoldSensorMonitor(application)
    private val statusMonitor = SystemStatusMonitor(application)

    val settings: StateFlow<FoldStandSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FoldStandSettings()
    )

    val sensorState: StateFlow<FoldSensorState> = settings
        .map { it.minHingeTriggerAngle to it.maxHingeTriggerAngle }
        .distinctUntilChanged()
        .flatMapLatest { (minAngle, maxAngle) ->
            sensorMonitor.observeSensors(minAngle, maxAngle)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = FoldSensorState()
        )

    val systemStatus: StateFlow<SystemStatusState> = settings
        .map { it.use24HourFormat }
        .distinctUntilChanged()
        .flatMapLatest { use24h ->
            statusMonitor.observeStatus(use24HourFormat = use24h)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SystemStatusState()
        )

    val notificationFeed: StateFlow<NotificationFeedState> = NotificationIconStore.feedState

    fun selectClockStyle(style: ClockStyle) {
        viewModelScope.launch { repository.setClockStyle(style) }
    }

    fun selectClockAccent(accent: ClockAccent) {
        viewModelScope.launch { repository.setClockAccent(accent) }
    }

    fun setUse24HourFormat(enabled: Boolean) {
        viewModelScope.launch { repository.setUse24HourFormat(enabled) }
    }

    fun setShowSeconds(enabled: Boolean) {
        viewModelScope.launch { repository.setShowSeconds(enabled) }
    }

    fun setShowDate(enabled: Boolean) {
        viewModelScope.launch { repository.setShowDate(enabled) }
    }

    fun setShowNotificationIcons(enabled: Boolean) {
        viewModelScope.launch { repository.setShowNotificationIcons(enabled) }
    }

    fun setShowStatusStrip(enabled: Boolean) {
        viewModelScope.launch { repository.setShowStatusStrip(enabled) }
    }

    fun setBurnInProtection(enabled: Boolean) {
        viewModelScope.launch { repository.setBurnInProtection(enabled) }
    }

    fun setAutoDimWithLightSensor(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoDimWithLightSensor(enabled) }
    }

    fun setDarkRoomRedMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkRoomRedMode(enabled) }
    }

    fun setManualBrightness(value: Float) {
        viewModelScope.launch { repository.setManualBrightness(value) }
    }

    fun setAutoLaunchOnFoldPosture(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoLaunchOnFoldPosture(enabled) }
    }

    fun setForceLandscapeInTentMode(enabled: Boolean) {
        viewModelScope.launch { repository.setForceLandscapeInTentMode(enabled) }
    }

    fun setFlexSplitEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setFlexSplitEnabled(enabled) }
    }

    fun setHingeTriggerRange(minAngle: Int, maxAngle: Int) {
        viewModelScope.launch { repository.setHingeTriggerRange(minAngle, maxAngle) }
    }

    fun setUnpluggedBatteryGuard(enabled: Boolean) {
        viewModelScope.launch { repository.setUnpluggedBatteryGuard(enabled) }
    }

    fun setBatteryGuardThreshold(percent: Int) {
        viewModelScope.launch { repository.setBatteryGuardThreshold(percent) }
    }
}
