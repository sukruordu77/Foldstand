package com.example

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DevicesFold
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material.icons.rounded.DevicesFold
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bedside.BedsideClockActivity
import com.example.sensors.DevicePosture
import com.example.system.NotificationFeedState
import com.example.system.NotificationIconStore
import com.example.ui.FoldStandViewModel
import com.example.ui.screens.ClockStudioScreen
import com.example.ui.screens.HingePostureScreen
import com.example.ui.screens.SystemIntegrationScreen
import com.example.ui.theme.FoldStandTheme
import com.example.ui.theme.ObsidianSurface

private enum class FoldStandTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    CLOCK(R.string.nav_clock, Icons.Rounded.Schedule, Icons.Outlined.Schedule, "tab_clock"),
    HINGE(R.string.nav_hinge, Icons.Rounded.DevicesFold, Icons.Outlined.DevicesFold, "tab_hinge"),
    SYSTEM(
        R.string.nav_system,
        Icons.Rounded.SettingsSuggest,
        Icons.Outlined.SettingsSuggest,
        "tab_system"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoldStandTheme {
                FoldStandApp()
            }
        }
    }
}

@Composable
fun FoldStandApp(viewModel: FoldStandViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val sensorState by viewModel.sensorState.collectAsStateWithLifecycle()
    val systemStatus by viewModel.systemStatus.collectAsStateWithLifecycle()
    val notificationFeed by viewModel.notificationFeed.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(FoldStandTab.CLOCK) }
    var lastObservedPosture by remember { mutableStateOf(sensorState.posture) }
    var isNotificationAccessGranted by remember {
        mutableStateOf(NotificationIconStore.isNotificationAccessEnabled(context))
    }

    LifecycleResumeEffect(Unit) {
        isNotificationAccessGranted = NotificationIconStore.isNotificationAccessEnabled(context)
        onPauseOrDispose { }
    }

    val openNotificationSettings: () -> Unit = remember(context) {
        {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    val launchBedside: () -> Unit = remember(context) {
        {
            val intent = Intent(context, BedsideClockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            context.startActivity(intent)
        }
    }

    // Auto-launch Bedside Mode when the user folds the device into Tent or Tabletop posture
    LaunchedEffect(sensorState.posture, sensorState.hasHingeSensor, settings.autoLaunchOnFoldPosture) {
        val current = sensorState.posture
        val previous = lastObservedPosture
        lastObservedPosture = current

        val enteredFoldStandPosture = (current == DevicePosture.TENT || current == DevicePosture.TABLETOP) &&
            (previous != DevicePosture.TENT && previous != DevicePosture.TABLETOP)

        if (settings.autoLaunchOnFoldPosture && sensorState.hasHingeSensor && enteredFoldStandPosture) {
            launchBedside()
        }
    }

    BackHandler(enabled = currentTab != FoldStandTab.CLOCK) {
        currentTab = FoldStandTab.CLOCK
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        FoldStandTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }

                    TabScreenHost(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        settings = settings,
                        sensorState = sensorState,
                        systemStatus = systemStatus,
                        notificationFeed = notificationFeed,
                        isNotificationAccessGranted = isNotificationAccessGranted,
                        onOpenNotificationSettings = openNotificationSettings,
                        onLaunchBedside = launchBedside,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = ObsidianSurface) {
                        FoldStandTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                TabScreenHost(
                    currentTab = currentTab,
                    viewModel = viewModel,
                    settings = settings,
                    sensorState = sensorState,
                    systemStatus = systemStatus,
                    notificationFeed = notificationFeed,
                    isNotificationAccessGranted = isNotificationAccessGranted,
                    onOpenNotificationSettings = openNotificationSettings,
                    onLaunchBedside = launchBedside,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun TabScreenHost(
    currentTab: FoldStandTab,
    viewModel: FoldStandViewModel,
    settings: com.example.data.FoldStandSettings,
    sensorState: com.example.sensors.FoldSensorState,
    systemStatus: com.example.sensors.SystemStatusState,
    notificationFeed: NotificationFeedState,
    isNotificationAccessGranted: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onLaunchBedside: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (currentTab) {
        FoldStandTab.CLOCK -> ClockStudioScreen(
            settings = settings,
            sensorState = sensorState,
            systemStatus = systemStatus,
            notificationFeed = notificationFeed,
            isNotificationAccessGranted = isNotificationAccessGranted,
            onOpenNotificationSettings = onOpenNotificationSettings,
            onLaunchBedside = onLaunchBedside,
            onSelectStyle = viewModel::selectClockStyle,
            onSelectAccent = viewModel::selectClockAccent,
            onToggle24h = viewModel::setUse24HourFormat,
            onToggleSeconds = viewModel::setShowSeconds,
            onToggleDate = viewModel::setShowDate,
            onToggleNotificationIcons = viewModel::setShowNotificationIcons,
            onToggleStatusStrip = viewModel::setShowStatusStrip,
            modifier = modifier
        )

        FoldStandTab.HINGE -> HingePostureScreen(
            settings = settings,
            sensorState = sensorState,
            onToggleAutoLaunch = viewModel::setAutoLaunchOnFoldPosture,
            onToggleForceLandscape = viewModel::setForceLandscapeInTentMode,
            onToggleFlexSplit = viewModel::setFlexSplitEnabled,
            onHingeRangeChange = viewModel::setHingeTriggerRange,
            onToggleBatteryGuard = viewModel::setUnpluggedBatteryGuard,
            onBatteryThresholdChange = viewModel::setBatteryGuardThreshold,
            modifier = modifier
        )

        FoldStandTab.SYSTEM -> SystemIntegrationScreen(
            settings = settings,
            isNotificationAccessGranted = isNotificationAccessGranted,
            onOpenNotificationSettings = onOpenNotificationSettings,
            onToggleBurnIn = viewModel::setBurnInProtection,
            onToggleAutoDim = viewModel::setAutoDimWithLightSensor,
            onToggleDarkRoomRed = viewModel::setDarkRoomRedMode,
            onManualBrightnessChange = viewModel::setManualBrightness,
            modifier = modifier
        )
    }
}
