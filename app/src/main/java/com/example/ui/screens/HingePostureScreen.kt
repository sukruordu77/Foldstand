package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DevicesFold
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FoldStandSettings
import com.example.sensors.DevicePosture
import com.example.sensors.FoldSensorState
import com.example.ui.theme.MintGlow
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceContainer
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OneUiIceBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HingePostureScreen(
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    onToggleAutoLaunch: (Boolean) -> Unit,
    onToggleForceLandscape: (Boolean) -> Unit,
    onToggleFlexSplit: (Boolean) -> Unit,
    onHingeRangeChange: (Int, Int) -> Unit,
    onToggleBatteryGuard: (Boolean) -> Unit,
    onBatteryThresholdChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val postureText = when (sensorState.posture) {
        DevicePosture.TENT -> stringResource(R.string.posture_tent)
        DevicePosture.TABLETOP -> stringResource(R.string.posture_tabletop)
        DevicePosture.LANDSCAPE -> stringResource(R.string.posture_landscape)
        DevicePosture.FLAT -> stringResource(R.string.posture_flat)
        DevicePosture.PORTRAIT -> stringResource(R.string.posture_portrait)
    }

    val angleDisplay = sensorState.hingeAngleDegrees?.let { "${it.roundToInt()}°" }
        ?: stringResource(R.string.hinge_angle_unavailable)

    val luxDisplay = sensorState.ambientLux?.let { "${it.roundToInt()} lx" } ?: "--"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hinge_posture_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live Hinge & Posture Telemetry Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DevicesFold,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hinge_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (sensorState.hasHingeSensor) {
                                    stringResource(R.string.hinge_sensor_available)
                                } else {
                                    stringResource(R.string.hinge_sensor_fallback)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (sensorState.hasHingeSensor) {
                                    MintGlow
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Semi-circular Hinge Angle Gauge
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                    ) {
                        HingeAngleArcGauge(
                            currentAngle = sensorState.hingeAngleDegrees,
                            minTrigger = settings.minHingeTriggerAngle.toFloat(),
                            maxTrigger = settings.maxHingeTriggerAngle.toFloat(),
                            modifier = Modifier.size(220.dp, 124.dp)
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = angleDisplay,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = postureText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryChip(
                            label = stringResource(R.string.hinge_angle_label),
                            value = angleDisplay,
                            icon = Icons.Rounded.Sensors,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryChip(
                            label = stringResource(R.string.detected_posture_label),
                            value = postureText,
                            icon = Icons.Rounded.DevicesFold,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryChip(
                            label = stringResource(R.string.ambient_light_label),
                            value = luxDisplay,
                            icon = Icons.Rounded.LightMode,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Fold Automation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = stringResource(R.string.section_fold_automation),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )

                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_auto_launch_title),
                        subtitle = stringResource(R.string.toggle_auto_launch_desc),
                        checked = settings.autoLaunchOnFoldPosture,
                        onCheckedChange = onToggleAutoLaunch,
                        testTag = "toggle_auto_launch_fold"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_force_landscape_title),
                        subtitle = stringResource(R.string.toggle_force_landscape_desc),
                        checked = settings.forceLandscapeInTentMode,
                        onCheckedChange = onToggleForceLandscape,
                        testTag = "toggle_force_landscape"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_flex_split_title),
                        subtitle = stringResource(R.string.toggle_flex_split_desc),
                        checked = settings.flexSplitEnabled,
                        onCheckedChange = onToggleFlexSplit,
                        testTag = "toggle_flex_split"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.hinge_range_title),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                R.string.hinge_range_desc,
                                settings.minHingeTriggerAngle,
                                settings.maxHingeTriggerAngle
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        RangeSlider(
                            value = settings.minHingeTriggerAngle.toFloat()..settings.maxHingeTriggerAngle.toFloat(),
                            onValueChange = { range ->
                                val minVal = range.start.roundToInt().coerceIn(15, 90)
                                val maxVal = range.endInclusive.roundToInt().coerceIn(100, 175)
                                onHingeRangeChange(minVal, maxVal)
                            },
                            valueRange = 15f..175f,
                            modifier = Modifier.testTag("hinge_angle_range_slider")
                        )
                    }
                }
            }
        }

        // Off-Charger Battery Guard Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.section_unplugged_guard),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_unplugged_guard_title),
                        subtitle = stringResource(R.string.toggle_unplugged_guard_desc),
                        checked = settings.unpluggedBatteryGuard,
                        onCheckedChange = onToggleBatteryGuard,
                        testTag = "toggle_unplugged_guard"
                    )

                    if (settings.unpluggedBatteryGuard) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.battery_threshold_label,
                                    settings.batteryGuardThreshold
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Slider(
                                value = settings.batteryGuardThreshold.toFloat(),
                                onValueChange = { onBatteryThresholdChange(it.roundToInt()) },
                                valueRange = 5f..40f,
                                modifier = Modifier.testTag("battery_threshold_slider")
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HingeAngleArcGauge(
    currentAngle: Float?,
    minTrigger: Float,
    maxTrigger: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 10.dp.toPx()
        val diameter = size.width - strokeWidth * 2
        val topLeft = Offset(strokeWidth, strokeWidth)
        val arcSize = Size(diameter, diameter)

        // Background 180-degree arc
        drawArc(
            color = ObsidianOutline,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Active trigger zone arc (minTrigger..maxTrigger)
        val triggerStart = 180f + minTrigger.coerceIn(0f, 180f)
        val triggerSweep = (maxTrigger - minTrigger).coerceIn(10f, 180f)
        drawArc(
            color = OneUiIceBlue.copy(alpha = 0.5f),
            startAngle = triggerStart,
            sweepAngle = triggerSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Current angle indicator needle dot
        if (currentAngle != null) {
            val angleRad = (180.0 + currentAngle.coerceIn(0f, 180f)) * PI / 180.0
            val radius = diameter / 2f
            val centerX = topLeft.x + radius
            val centerY = topLeft.y + radius
            val dotX = centerX + (radius * cos(angleRad)).toFloat()
            val dotY = centerY + (radius * sin(angleRad)).toFloat()
            drawCircle(
                color = MintGlow,
                radius = 7.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }
    }
}

@Composable
private fun TelemetryChip(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
