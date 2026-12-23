package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FoldStandSettings
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGlow
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceContainer
import kotlin.math.roundToInt

@Composable
fun SystemIntegrationScreen(
    settings: FoldStandSettings,
    isNotificationAccessGranted: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onToggleBurnIn: (Boolean) -> Unit,
    onToggleAutoDim: (Boolean) -> Unit,
    onToggleDarkRoomRed: (Boolean) -> Unit,
    onManualBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("system_integration_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Banner illustrating Galaxy Z Fold Tent Mode on Nightstand
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .height(186.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_fold_nightstand_1798053159079),
                    contentDescription = stringResource(R.string.cd_nightstand_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ObsidianBackground.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = stringResource(R.string.system_hero_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.system_hero_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Notification Listener Access Card (One UI AOD App Icons)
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isNotificationAccessGranted) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.NotificationsActive
                            },
                            contentDescription = null,
                            tint = if (isNotificationAccessGranted) MintGlow else AmberGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.system_notif_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = if (isNotificationAccessGranted) {
                            MintContainer.copy(alpha = 0.7f)
                        } else {
                            AmberContainer.copy(alpha = 0.7f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isNotificationAccessGranted) {
                                stringResource(R.string.system_notif_granted)
                            } else {
                                stringResource(R.string.system_notif_needed)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isNotificationAccessGranted) MintGlow else AmberGlow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.system_notif_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FilledTonalButton(
                        onClick = onOpenNotificationSettings,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("open_notif_settings_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_open_notif_settings),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 1. Native Android Screen Saver (DreamService)
        item {
            IntegrationStepCard(
                icon = Icons.Rounded.ScreenLockLandscape,
                title = stringResource(R.string.system_dream_title),
                description = stringResource(R.string.system_dream_desc),
                actionLabel = stringResource(R.string.action_open_dream_settings),
                onAction = { openDreamSettings(context) },
                testTag = "open_dream_settings_button"
            )
        }

        // 2. Samsung Quick Panel Tile (Off-Charger Instant Trigger)
        item {
            IntegrationStepCard(
                icon = Icons.Rounded.Tune,
                title = stringResource(R.string.system_tile_title),
                description = stringResource(R.string.system_tile_desc),
                actionLabel = null,
                onAction = null,
                testTag = "tile_info_card"
            )
        }

        // 3. Samsung Modes & Routines Integration Guide
        item {
            IntegrationStepCard(
                icon = Icons.Rounded.AutoMode,
                title = stringResource(R.string.system_routines_title),
                description = stringResource(R.string.system_routines_desc),
                actionLabel = stringResource(R.string.action_open_display_settings),
                onAction = { openDisplaySettings(context) },
                testTag = "open_display_settings_button"
            )
        }

        // OLED & Night Protection Controls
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
                            imageVector = Icons.Rounded.Nightlight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.section_oled_night),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_burn_in_title),
                        subtitle = stringResource(R.string.toggle_burn_in_desc),
                        checked = settings.burnInProtection,
                        onCheckedChange = onToggleBurnIn,
                        testTag = "toggle_burn_in"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_auto_dim_title),
                        subtitle = stringResource(R.string.toggle_auto_dim_desc),
                        checked = settings.autoDimWithLightSensor,
                        onCheckedChange = onToggleAutoDim,
                        testTag = "toggle_auto_dim"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    SettingsToggleRow(
                        title = stringResource(R.string.toggle_night_red_title),
                        subtitle = stringResource(R.string.toggle_night_red_desc),
                        checked = settings.darkRoomRedMode,
                        onCheckedChange = onToggleDarkRoomRed,
                        testTag = "toggle_night_red"
                    )
                    HorizontalDivider(
                        color = ObsidianOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.brightness_slider_label,
                                (settings.manualBrightness * 100f).roundToInt()
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Slider(
                            value = settings.manualBrightness,
                            onValueChange = onManualBrightnessChange,
                            valueRange = 0.05f..1.0f,
                            modifier = Modifier.testTag("manual_brightness_slider")
                        )
                    }
                }
            }
        }

        // Transparent Technical Architecture Note
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.system_aod_note_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.system_aod_note_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun IntegrationStepCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                FilledTonalButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun openDreamSettings(context: Context) {
    val dreamIntent = Intent(Settings.ACTION_DREAM_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(dreamIntent)
    } catch (_: Exception) {
        openDisplaySettings(context)
    }
}

private fun openDisplaySettings(context: Context) {
    val displayIntent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(displayIntent)
    } catch (_: Exception) {
        val fallback = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
    }
}
