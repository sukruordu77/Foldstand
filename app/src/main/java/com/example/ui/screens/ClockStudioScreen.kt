package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DevicesFold
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClockAccent
import com.example.data.ClockStyle
import com.example.data.FoldStandSettings
import com.example.sensors.FoldSensorState
import com.example.sensors.SystemStatusState
import com.example.system.NotificationFeedState
import com.example.ui.clock.AodClockCanvas
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceContainer
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.PureOledBlack

@Composable
fun ClockStudioScreen(
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    notificationFeed: NotificationFeedState,
    isNotificationAccessGranted: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onLaunchBedside: () -> Unit,
    onSelectStyle: (ClockStyle) -> Unit,
    onSelectAccent: (ClockAccent) -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onToggleSeconds: (Boolean) -> Unit,
    onToggleDate: (Boolean) -> Unit,
    onToggleNotificationIcons: (Boolean) -> Unit,
    onToggleStatusStrip: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("clock_studio_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = stringResource(R.string.studio_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live AMOLED Foldable Preview Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_live_preview),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AMOLED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Realistic Galaxy Z Fold dark titanium bezel frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.5f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF394257),
                                    Color(0xFF1A1E28),
                                    Color(0xFF2B3242)
                                )
                            )
                        )
                        .padding(3.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(PureOledBlack)
                        .clickable(onClick = onLaunchBedside)
                        .testTag("live_preview_card")
                ) {
                    AodClockCanvas(
                        settings = settings,
                        sensorState = sensorState,
                        systemStatus = systemStatus,
                        notificationFeed = notificationFeed,
                        isPreview = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onLaunchBedside,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 16.dp, horizontal = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("launch_bedside_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_launch_bedside),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (settings.showNotificationIcons && !isNotificationAccessGranted) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = onOpenNotificationSettings,
                        color = AmberContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_notif_permission_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = AmberGlow,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.banner_notif_prompt_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberGlow
                                )
                                Text(
                                    text = stringResource(R.string.banner_notif_prompt_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clock Style Picker (2x2)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.section_clock_style),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClockStyleCard(
                        title = stringResource(R.string.style_one_ui_landscape),
                        subtitle = stringResource(R.string.style_one_ui_landscape_desc),
                        icon = Icons.Rounded.StayCurrentLandscape,
                        selected = settings.clockStyle == ClockStyle.ONE_UI_LANDSCAPE,
                        onClick = { onSelectStyle(ClockStyle.ONE_UI_LANDSCAPE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_one_ui_landscape")
                    )
                    ClockStyleCard(
                        title = stringResource(R.string.style_standby_ultra),
                        subtitle = stringResource(R.string.style_standby_ultra_desc),
                        icon = Icons.Rounded.Bedtime,
                        selected = settings.clockStyle == ClockStyle.STANDBY_ULTRA,
                        onClick = { onSelectStyle(ClockStyle.STANDBY_ULTRA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_standby_ultra")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClockStyleCard(
                        title = stringResource(R.string.style_analog_minimal),
                        subtitle = stringResource(R.string.style_analog_minimal_desc),
                        icon = Icons.Rounded.AccessTime,
                        selected = settings.clockStyle == ClockStyle.ANALOG_MINIMAL,
                        onClick = { onSelectStyle(ClockStyle.ANALOG_MINIMAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_analog_minimal")
                    )
                    ClockStyleCard(
                        title = stringResource(R.string.style_flex_split),
                        subtitle = stringResource(R.string.style_flex_split_desc),
                        icon = Icons.Rounded.DevicesFold,
                        selected = settings.clockStyle == ClockStyle.FLEX_SPLIT,
                        onClick = { onSelectStyle(ClockStyle.FLEX_SPLIT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_flex_split")
                    )
                }
            }
        }

        // Clock Color Swatches
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_clock_color),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClockAccent.entries.forEach { accent ->
                            val isSelected = settings.clockAccent == accent
                            val label = when (accent) {
                                ClockAccent.ICE_WHITE -> stringResource(R.string.color_ice_white)
                                ClockAccent.ONE_UI_BLUE -> stringResource(R.string.color_one_ui_blue)
                                ClockAccent.NIGHT_RED -> stringResource(R.string.color_night_red)
                                ClockAccent.WARM_AMBER -> stringResource(R.string.color_warm_amber)
                                ClockAccent.MINT_GLOW -> stringResource(R.string.color_mint_glow)
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(
                                        role = Role.RadioButton,
                                        onClick = { onSelectAccent(accent) }
                                    )
                                    .testTag("accent_${accent.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(accent.primaryColor)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) Color.White else ObsidianOutline,
                                            shape = CircleShape
                                        )
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = label,
                                            tint = PureOledBlack,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Display & AOD Status Strip Toggles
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
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.section_display_items),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_24h_title),
                        subtitle = stringResource(R.string.toggle_24h_desc),
                        checked = settings.use24HourFormat,
                        onCheckedChange = onToggle24h,
                        testTag = "toggle_24h"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_seconds_title),
                        subtitle = stringResource(R.string.toggle_seconds_desc),
                        checked = settings.showSeconds,
                        onCheckedChange = onToggleSeconds,
                        testTag = "toggle_seconds"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_date_title),
                        subtitle = stringResource(R.string.toggle_date_desc),
                        checked = settings.showDate,
                        onCheckedChange = onToggleDate,
                        testTag = "toggle_date"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_notification_icons_title),
                        subtitle = stringResource(R.string.toggle_notification_icons_desc),
                        checked = settings.showNotificationIcons,
                        onCheckedChange = onToggleNotificationIcons,
                        testTag = "toggle_notification_icons"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_status_strip_title),
                        subtitle = stringResource(R.string.toggle_status_strip_desc),
                        checked = settings.showStatusStrip,
                        onCheckedChange = onToggleStatusStrip,
                        testTag = "toggle_status_strip"
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ClockStyleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            ObsidianSurfaceContainer
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ObsidianOutline
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
