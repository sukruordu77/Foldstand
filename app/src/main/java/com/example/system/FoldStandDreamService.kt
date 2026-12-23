package com.example.system

import android.service.dreams.DreamService
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.ClockPreferencesRepository
import com.example.data.FoldStandSettings
import com.example.sensors.FoldSensorMonitor
import com.example.sensors.FoldSensorState
import com.example.sensors.SystemStatusMonitor
import com.example.sensors.SystemStatusState
import com.example.ui.clock.AodClockCanvas
import com.example.ui.theme.FoldStandTheme
import com.example.ui.theme.PureOledBlack

/**
 * Native Android Screen Saver (DreamService) integration.
 * Registers inside Android Settings > Display > Screen saver so Galaxy Z Fold
 * automatically transitions into FoldStand Nightstand mode while charging or docked.
 */
class FoldStandDreamService : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        isScreenBright = false

        val decorView = window?.decorView
        if (decorView != null) {
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        val repository = ClockPreferencesRepository(applicationContext)
        val sensorMonitor = FoldSensorMonitor(applicationContext)
        val statusMonitor = SystemStatusMonitor(applicationContext)

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                FoldStandTheme {
                    val settings by repository.settingsFlow.collectAsStateWithLifecycle(
                        initialValue = FoldStandSettings()
                    )
                    val sensorState by remember(
                        settings.minHingeTriggerAngle,
                        settings.maxHingeTriggerAngle
                    ) {
                        sensorMonitor.observeSensors(
                            minHingeTriggerAngle = settings.minHingeTriggerAngle,
                            maxHingeTriggerAngle = settings.maxHingeTriggerAngle
                        )
                    }.collectAsStateWithLifecycle(initialValue = FoldSensorState())

                    val systemStatus by remember(settings.use24HourFormat) {
                        statusMonitor.observeStatus(use24HourFormat = settings.use24HourFormat)
                    }.collectAsStateWithLifecycle(initialValue = SystemStatusState())

                    val notificationFeed by NotificationIconStore.feedState.collectAsStateWithLifecycle()

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PureOledBlack)
                            .pointerInput(Unit) {
                                detectTapGestures(onDoubleTap = { finish() })
                            }
                    ) {
                        AodClockCanvas(
                            settings = settings,
                            sensorState = sensorState,
                            systemStatus = systemStatus,
                            notificationFeed = notificationFeed,
                            isPreview = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onDreamingStopped() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDetachedFromWindow()
    }
}
