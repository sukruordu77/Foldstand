package com.example.bedside

import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.example.R
import com.example.data.ClockAccent
import com.example.data.ClockPreferencesRepository
import com.example.data.FoldStandSettings
import com.example.sensors.DevicePosture
import com.example.sensors.FoldSensorMonitor
import com.example.sensors.FoldSensorState
import com.example.sensors.SystemStatusMonitor
import com.example.sensors.SystemStatusState
import com.example.system.NotificationFeedState
import com.example.system.NotificationIconStore
import com.example.ui.clock.AodClockCanvas
import com.example.ui.theme.FoldStandTheme
import com.example.ui.theme.NightVisionRed
import com.example.ui.theme.ObsidianSurfaceContainer
import com.example.ui.theme.PureOledBlack
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class BedsideClockActivity : ComponentActivity() {

    private lateinit var repository: ClockPreferencesRepository
    private lateinit var sensorMonitor: FoldSensorMonitor
    private lateinit var statusMonitor: SystemStatusMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repository = ClockPreferencesRepository(applicationContext)
        sensorMonitor = FoldSensorMonitor(applicationContext)
        statusMonitor = SystemStatusMonitor(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        val foldFeatureFlow = WindowInfoTracker.getOrCreate(this)
            .windowLayoutInfo(this)
            .map { info ->
                info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
            }

        setContent {
            FoldStandTheme {
                val settings by repository.settingsFlow.collectAsStateWithLifecycle(
                    initialValue = FoldStandSettings()
                )
                val sensorState by remember(settings.minHingeTriggerAngle, settings.maxHingeTriggerAngle) {
                    sensorMonitor.observeSensors(
                        minHingeTriggerAngle = settings.minHingeTriggerAngle,
                        maxHingeTriggerAngle = settings.maxHingeTriggerAngle
                    )
                }.collectAsStateWithLifecycle(initialValue = FoldSensorState())

                val systemStatus by remember(settings.use24HourFormat) {
                    statusMonitor.observeStatus(use24HourFormat = settings.use24HourFormat)
                }.collectAsStateWithLifecycle(initialValue = SystemStatusState())

                val notificationFeed by NotificationIconStore.feedState.collectAsStateWithLifecycle()

                val foldingFeature by foldFeatureFlow.collectAsStateWithLifecycle(initialValue = null)

                val isTabletopFold = foldingFeature != null &&
                    foldingFeature?.state == FoldingFeature.State.HALF_OPENED &&
                    foldingFeature?.orientation == FoldingFeature.Orientation.HORIZONTAL

                val hingeFraction = remember(foldingFeature) {
                    val f = foldingFeature ?: return@remember null
                    val decorHeight = window.decorView.height.takeIf { it > 0 } ?: return@remember 0.5f
                    (f.bounds.centerY().toFloat() / decorHeight.toFloat()).coerceIn(0.38f, 0.62f)
                }

                // Dynamic orientation handling for Tent / Landscape mode
                LaunchedEffect(settings.forceLandscapeInTentMode, sensorState.posture) {
                    requestedOrientation = if (
                        settings.forceLandscapeInTentMode &&
                        (sensorState.posture == DevicePosture.TENT || sensorState.posture == DevicePosture.LANDSCAPE)
                    ) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                    }
                }

                // Apply OLED night brightness smoothly
                LaunchedEffect(
                    settings.autoDimWithLightSensor,
                    settings.manualBrightness,
                    sensorState.ambientLux
                ) {
                    val targetBrightness = if (settings.autoDimWithLightSensor && sensorState.ambientLux != null) {
                        when {
                            sensorState.ambientLux!! < 5f -> 0.04f
                            sensorState.ambientLux!! < 20f -> 0.12f
                            sensorState.ambientLux!! < 80f -> 0.28f
                            else -> settings.manualBrightness.coerceAtLeast(0.35f)
                        }
                    } else {
                        settings.manualBrightness
                    }
                    val attrs = window.attributes
                    attrs.screenBrightness = targetBrightness.coerceIn(0.02f, 1.0f)
                    window.attributes = attrs
                }

                // Unplugged low-battery guard
                var batteryGuardTriggered by remember { mutableStateOf(false) }
                LaunchedEffect(
                    systemStatus.isCharging,
                    systemStatus.batteryPercent,
                    settings.unpluggedBatteryGuard,
                    settings.batteryGuardThreshold
                ) {
                    if (
                        !systemStatus.isCharging &&
                        settings.unpluggedBatteryGuard &&
                        systemStatus.batteryPercent <= settings.batteryGuardThreshold
                    ) {
                        batteryGuardTriggered = true
                        delay(2500L)
                        finish()
                    }
                }

                BedsideClockScreen(
                    settings = settings,
                    sensorState = sensorState,
                    systemStatus = systemStatus,
                    notificationFeed = notificationFeed,
                    isTabletopFold = isTabletopFold,
                    hingeFraction = hingeFraction,
                    batteryGuardTriggered = batteryGuardTriggered,
                    onCycleStyle = {
                        // Persisted in DataStore
                    },
                    repository = repository,
                    onExit = { finish() }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
private fun BedsideClockScreen(
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    notificationFeed: NotificationFeedState,
    isTabletopFold: Boolean,
    hingeFraction: Float?,
    batteryGuardTriggered: Boolean,
    onCycleStyle: () -> Unit,
    repository: ClockPreferencesRepository,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var showControls by remember { mutableStateOf(false) }
    var manualNightRed by remember { mutableStateOf<Boolean?>(null) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(showControls) {
        if (showControls) {
            delay(5000L)
            showControls = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureOledBlack)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { showControls = !showControls },
                    onDoubleTap = { onExit() }
                )
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulator += dragAmount
                        if (dragAccumulator < -120f) {
                            onExit()
                        }
                    }
                )
            }
            .testTag("bedside_clock_root")
    ) {
        AodClockCanvas(
            settings = settings,
            sensorState = sensorState,
            systemStatus = systemStatus,
            notificationFeed = notificationFeed,
            isPreview = false,
            forceNightRedOverride = manualNightRed,
            isTabletopFoldFeature = isTabletopFold,
            hingeTopFraction = hingeFraction,
            modifier = Modifier.fillMaxSize()
        )

        if (batteryGuardTriggered) {
            Surface(
                color = ObsidianSurfaceContainer.copy(alpha = 0.92f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 36.dp)
            ) {
                Text(
                    text = stringResource(R.string.bedside_battery_paused),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Surface(
                color = ObsidianSurfaceContainer.copy(alpha = 0.88f),
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 4.dp,
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.bedside_hint_tap),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                scope.launch { repository.cycleClockStyle() }
                                onCycleStyle()
                            },
                            modifier = Modifier.testTag("bedside_cycle_style_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_next_style),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        val isNightRedActive = manualNightRed ?: (
                            settings.clockAccent == ClockAccent.NIGHT_RED ||
                                (settings.darkRoomRedMode && sensorState.isDarkRoom)
                            )
                        IconButton(
                            onClick = {
                                manualNightRed = !isNightRedActive
                            },
                            modifier = Modifier.testTag("bedside_night_red_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Nightlight,
                                contentDescription = stringResource(R.string.cd_toggle_night_red),
                                tint = if (isNightRedActive) NightVisionRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Slider(
                            value = settings.manualBrightness,
                            onValueChange = { value ->
                                scope.launch {
                                    repository.setAutoDimWithLightSensor(false)
                                    repository.setManualBrightness(value)
                                }
                            },
                            valueRange = 0.05f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bedside_brightness_slider")
                        )

                        IconButton(
                            onClick = onExit,
                            modifier = Modifier.testTag("bedside_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_bedside),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
