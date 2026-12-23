package com.example.ui.clock

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DevicesFold
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockAccent
import com.example.data.ClockStyle
import com.example.data.FoldStandSettings
import com.example.sensors.DevicePosture
import com.example.sensors.FoldSensorState
import com.example.sensors.RingerState
import com.example.sensors.SystemStatusState
import com.example.system.NotificationFeedState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NightVisionRedDim
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureOledBlack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val BurnInOffsets = listOf(
    0 to 0,
    6 to -4,
    -5 to -6,
    8 to 3,
    -7 to 5,
    4 to 7,
    -8 to -2,
    2 to -7
)

@Composable
fun AodClockCanvas(
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    modifier: Modifier = Modifier,
    notificationFeed: NotificationFeedState = NotificationFeedState(),
    isPreview: Boolean = false,
    forceNightRedOverride: Boolean? = null,
    isTabletopFoldFeature: Boolean = false,
    hingeTopFraction: Float? = null
) {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var burnInStep by remember { mutableIntStateOf(0) }

    LaunchedEffect(settings.showSeconds, settings.clockStyle) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            val tickMs = if (settings.showSeconds || settings.clockStyle == ClockStyle.ANALOG_MINIMAL) {
                1000L
            } else {
                val remainder = 1000L - (currentTimeMillis % 1000L)
                remainder.coerceAtLeast(250L)
            }
            delay(tickMs)
        }
    }

    LaunchedEffect(settings.burnInProtection, isPreview) {
        if (!settings.burnInProtection || isPreview) {
            burnInStep = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(60_000L)
            burnInStep = (burnInStep + 1) % BurnInOffsets.size
        }
    }

    val shiftPair = if (settings.burnInProtection && !isPreview) {
        BurnInOffsets[burnInStep]
    } else {
        0 to 0
    }
    val offsetX by animateDpAsState(
        targetValue = shiftPair.first.dp,
        animationSpec = tween(durationMillis = 1200, easing = LinearOutSlowInEasing),
        label = "oled_shift_x"
    )
    val offsetY by animateDpAsState(
        targetValue = shiftPair.second.dp,
        animationSpec = tween(durationMillis = 1200, easing = LinearOutSlowInEasing),
        label = "oled_shift_y"
    )

    val nightRedActive = forceNightRedOverride ?: (
        settings.clockAccent == ClockAccent.NIGHT_RED ||
            (settings.darkRoomRedMode && sensorState.isDarkRoom && !isPreview)
        )

    val primaryColor = if (nightRedActive) NightVisionRedDim else settings.clockAccent.primaryColor
    val secondaryColor = primaryColor.copy(alpha = if (nightRedActive) 0.68f else 0.72f)
    val subtleColor = primaryColor.copy(alpha = if (nightRedActive) 0.42f else 0.48f)

    val calendar = remember(currentTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }
    val turkishLocale = remember { Locale("tr", "TR") }
    val dateString = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("d MMMM EEEE", turkishLocale).format(Date(currentTimeMillis))
    }

    val hourValue = if (settings.use24HourFormat) {
        calendar.get(Calendar.HOUR_OF_DAY)
    } else {
        val h = calendar.get(Calendar.HOUR)
        if (h == 0) 12 else h
    }
    val minuteValue = calendar.get(Calendar.MINUTE)
    val secondValue = calendar.get(Calendar.SECOND)
    val amPmLabel = if (settings.use24HourFormat) {
        null
    } else {
        if (calendar.get(Calendar.AM_PM) == Calendar.AM) "ÖÖ" else "ÖS"
    }

    val hourText = String.format(Locale.US, "%02d", hourValue)
    val minuteText = String.format(Locale.US, "%02d", minuteValue)
    val secondText = String.format(Locale.US, "%02d", secondValue)

    val useFlexSplit = settings.clockStyle == ClockStyle.FLEX_SPLIT ||
        (settings.flexSplitEnabled && (isTabletopFoldFeature || sensorState.posture == DevicePosture.TABLETOP))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(PureOledBlack),
        contentAlignment = Alignment.Center
    ) {
        val availWidth = maxWidth
        val availHeight = maxHeight
        val minSide = min(availWidth.value, availHeight.value)
        val isWide = availWidth > availHeight * 1.15f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = offsetX, y = offsetY)
                .padding(horizontal = if (isPreview) 14.dp else 28.dp, vertical = if (isPreview) 12.dp else 20.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                useFlexSplit -> {
                    FlexTabletopClockFace(
                        hourText = hourText,
                        minuteText = minuteText,
                        secondText = secondText,
                        amPmLabel = amPmLabel,
                        dateString = dateString,
                        settings = settings,
                        sensorState = sensorState,
                        systemStatus = systemStatus,
                        notificationFeed = notificationFeed,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        subtleColor = subtleColor,
                        scaleBase = minSide,
                        isPreview = isPreview,
                        hingeTopFraction = hingeTopFraction ?: 0.5f
                    )
                }

                settings.clockStyle == ClockStyle.ANALOG_MINIMAL -> {
                    AnalogMinimalClockFace(
                        hour24 = calendar.get(Calendar.HOUR_OF_DAY),
                        minute = minuteValue,
                        second = secondValue,
                        dateString = dateString,
                        settings = settings,
                        sensorState = sensorState,
                        systemStatus = systemStatus,
                        notificationFeed = notificationFeed,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        subtleColor = subtleColor,
                        maxWidth = availWidth,
                        maxHeight = availHeight,
                        isWide = isWide,
                        isPreview = isPreview
                    )
                }

                settings.clockStyle == ClockStyle.STANDBY_ULTRA -> {
                    StandByUltraClockFace(
                        hourText = hourText,
                        minuteText = minuteText,
                        secondText = secondText,
                        amPmLabel = amPmLabel,
                        dateString = dateString,
                        settings = settings,
                        sensorState = sensorState,
                        systemStatus = systemStatus,
                        notificationFeed = notificationFeed,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        subtleColor = subtleColor,
                        scaleBase = minSide,
                        isWide = isWide,
                        isPreview = isPreview
                    )
                }

                else -> {
                    OneUiLandscapeClockFace(
                        hourText = hourText,
                        minuteText = minuteText,
                        secondText = secondText,
                        amPmLabel = amPmLabel,
                        dateString = dateString,
                        settings = settings,
                        sensorState = sensorState,
                        systemStatus = systemStatus,
                        notificationFeed = notificationFeed,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        subtleColor = subtleColor,
                        scaleBase = minSide,
                        isPreview = isPreview
                    )
                }
            }
        }
    }
}

@Composable
private fun OneUiLandscapeClockFace(
    hourText: String,
    minuteText: String,
    secondText: String,
    amPmLabel: String?,
    dateString: String,
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    notificationFeed: NotificationFeedState,
    primaryColor: Color,
    secondaryColor: Color,
    subtleColor: Color,
    scaleBase: Float,
    isPreview: Boolean
) {
    val digitSp = (scaleBase * (if (isPreview) 0.36f else 0.34f)).coerceIn(48f, 152f).sp
    val dateSp = (scaleBase * (if (isPreview) 0.075f else 0.055f)).coerceIn(12f, 22f).sp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$hourText:$minuteText",
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = digitSp,
                    letterSpacing = (-2.5).sp,
                    color = primaryColor
                ),
                maxLines = 1
            )
            if (settings.showSeconds) {
                Text(
                    text = secondText,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = (digitSp.value * 0.28f).coerceIn(14f, 34f).sp,
                        color = secondaryColor
                    ),
                    modifier = Modifier.padding(start = 6.dp, bottom = if (isPreview) 6.dp else 16.dp)
                )
            }
            if (amPmLabel != null) {
                Text(
                    text = amPmLabel,
                    style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = (digitSp.value * 0.2f).coerceIn(11f, 22f).sp,
                        color = subtleColor
                    ),
                    modifier = Modifier.padding(start = 6.dp, bottom = if (isPreview) 8.dp else 18.dp)
                )
            }
        }

        if (settings.showDate) {
            Spacer(modifier = Modifier.height(if (isPreview) 2.dp else 6.dp))
            Text(
                text = dateString,
                style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = dateSp,
                    letterSpacing = 0.6.sp,
                    color = secondaryColor
                ),
                textAlign = TextAlign.Center
            )
        }

        if (settings.showNotificationIcons && notificationFeed.apps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 18.dp))
            AodNotificationIconsRow(
                notificationFeed = notificationFeed,
                primaryColor = primaryColor,
                subtleColor = subtleColor,
                compact = isPreview
            )
        }

        if (settings.showStatusStrip) {
            Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 18.dp))
            AodStatusIconStrip(
                systemStatus = systemStatus,
                sensorState = sensorState,
                primaryColor = primaryColor,
                subtleColor = subtleColor,
                compact = isPreview
            )
        }
    }
}

@Composable
private fun StandByUltraClockFace(
    hourText: String,
    minuteText: String,
    secondText: String,
    amPmLabel: String?,
    dateString: String,
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    notificationFeed: NotificationFeedState,
    primaryColor: Color,
    secondaryColor: Color,
    subtleColor: Color,
    scaleBase: Float,
    isWide: Boolean,
    isPreview: Boolean
) {
    val digitSp = (scaleBase * (if (isWide) 0.44f else 0.36f)).coerceIn(54f, 184f).sp
    val dateSp = (scaleBase * 0.058f).coerceIn(12f, 22f).sp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = hourText,
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = digitSp,
                    letterSpacing = (-3).sp,
                    color = primaryColor
                )
            )
            Text(
                text = ":",
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (digitSp.value * 0.85f).sp,
                    color = secondaryColor
                ),
                modifier = Modifier.padding(horizontal = if (isPreview) 2.dp else 6.dp)
            )
            Text(
                text = minuteText,
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = digitSp,
                    letterSpacing = (-3).sp,
                    color = primaryColor
                )
            )
            if (settings.showSeconds) {
                Text(
                    text = secondText,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (digitSp.value * 0.24f).coerceIn(14f, 34f).sp,
                        color = subtleColor
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        if (settings.showDate || amPmLabel != null) {
            Spacer(modifier = Modifier.height(if (isPreview) 4.dp else 8.dp))
            Text(
                text = buildString {
                    if (settings.showDate) append(dateString.uppercase(Locale("tr", "TR")))
                    if (amPmLabel != null) {
                        if (isNotEmpty()) append("  •  ")
                        append(amPmLabel)
                    }
                },
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = dateSp,
                    letterSpacing = 1.6.sp,
                    color = secondaryColor
                ),
                textAlign = TextAlign.Center
            )
        }

        if (settings.showNotificationIcons && notificationFeed.apps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 16.dp))
            AodNotificationIconsRow(
                notificationFeed = notificationFeed,
                primaryColor = primaryColor,
                subtleColor = subtleColor,
                compact = isPreview
            )
        }

        if (settings.showStatusStrip) {
            Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 16.dp))
            AodStatusIconStrip(
                systemStatus = systemStatus,
                sensorState = sensorState,
                primaryColor = primaryColor,
                subtleColor = subtleColor,
                compact = isPreview
            )
        }
    }
}

@Composable
private fun AnalogMinimalClockFace(
    hour24: Int,
    minute: Int,
    second: Int,
    dateString: String,
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    notificationFeed: NotificationFeedState,
    primaryColor: Color,
    secondaryColor: Color,
    subtleColor: Color,
    maxWidth: Dp,
    maxHeight: Dp,
    isWide: Boolean,
    isPreview: Boolean
) {
    val dialSize = (min(maxWidth.value, maxHeight.value) * (if (isWide) 0.72f else 0.56f))
        .coerceIn(96f, 280f).dp

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MinimalAnalogDial(
                hour24 = hour24,
                minute = minute,
                second = second,
                showSeconds = settings.showSeconds,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                subtleColor = subtleColor,
                modifier = Modifier.size(dialSize)
            )
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(start = 16.dp)
            ) {
                if (settings.showDate) {
                    Text(
                        text = dateString,
                        style = TextStyle(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (isPreview) 15.sp else 24.sp,
                            color = primaryColor
                        )
                    )
                    Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 14.dp))
                }
                if (settings.showNotificationIcons && notificationFeed.apps.isNotEmpty()) {
                    AodNotificationIconsRow(
                        notificationFeed = notificationFeed,
                        primaryColor = primaryColor,
                        subtleColor = subtleColor,
                        compact = isPreview
                    )
                    Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 14.dp))
                }
                if (settings.showStatusStrip) {
                    AodStatusIconStrip(
                        systemStatus = systemStatus,
                        sensorState = sensorState,
                        primaryColor = primaryColor,
                        subtleColor = subtleColor,
                        compact = isPreview
                    )
                }
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MinimalAnalogDial(
                hour24 = hour24,
                minute = minute,
                second = second,
                showSeconds = settings.showSeconds,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                subtleColor = subtleColor,
                modifier = Modifier.size(dialSize)
            )
            if (settings.showDate) {
                Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 14.dp))
                Text(
                    text = dateString,
                    style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (isPreview) 13.sp else 18.sp,
                        color = secondaryColor
                    )
                )
            }
            if (settings.showNotificationIcons && notificationFeed.apps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 14.dp))
                AodNotificationIconsRow(
                    notificationFeed = notificationFeed,
                    primaryColor = primaryColor,
                    subtleColor = subtleColor,
                    compact = isPreview
                )
            }
            if (settings.showStatusStrip) {
                Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 14.dp))
                AodStatusIconStrip(
                    systemStatus = systemStatus,
                    sensorState = sensorState,
                    primaryColor = primaryColor,
                    subtleColor = subtleColor,
                    compact = isPreview
                )
            }
        }
    }
}

@Composable
private fun MinimalAnalogDial(
    hour24: Int,
    minute: Int,
    second: Int,
    showSeconds: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    subtleColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Subtle outer dial ring
        drawCircle(
            color = subtleColor.copy(alpha = 0.25f),
            radius = radius - 2.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // 12 hour markers
        for (i in 0 until 12) {
            val angleRad = (i * 30.0 - 90.0) * PI / 180.0
            val isCardinal = i % 3 == 0
            val innerR = radius * (if (isCardinal) 0.78f else 0.86f)
            val outerR = radius * 0.94f
            drawLine(
                color = if (isCardinal) primaryColor else subtleColor,
                start = Offset(
                    center.x + (innerR * cos(angleRad)).toFloat(),
                    center.y + (innerR * sin(angleRad)).toFloat()
                ),
                end = Offset(
                    center.x + (outerR * cos(angleRad)).toFloat(),
                    center.y + (outerR * sin(angleRad)).toFloat()
                ),
                strokeWidth = (if (isCardinal) 3.dp else 1.5.dp).toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = (((hour24 % 12) + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
        val hourLen = radius * 0.50f
        drawLine(
            color = primaryColor,
            start = center,
            end = Offset(
                center.x + (hourLen * cos(hourAngle)).toFloat(),
                center.y + (hourLen * sin(hourAngle)).toFloat()
            ),
            strokeWidth = 4.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Minute hand
        val minAngle = ((minute + second / 60.0) * 6.0 - 90.0) * PI / 180.0
        val minLen = radius * 0.72f
        drawLine(
            color = secondaryColor,
            start = center,
            end = Offset(
                center.x + (minLen * cos(minAngle)).toFloat(),
                center.y + (minLen * sin(minAngle)).toFloat()
            ),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Second hand
        if (showSeconds) {
            val secAngle = (second * 6.0 - 90.0) * PI / 180.0
            val secLen = radius * 0.80f
            drawLine(
                color = primaryColor.copy(alpha = 0.85f),
                start = center,
                end = Offset(
                    center.x + (secLen * cos(secAngle)).toFloat(),
                    center.y + (secLen * sin(secAngle)).toFloat()
                ),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Center pivot
        drawCircle(
            color = primaryColor,
            radius = 4.5.dp.toPx(),
            center = center
        )
        drawCircle(
            color = PureOledBlack,
            radius = 1.8.dp.toPx(),
            center = center
        )
    }
}

@Composable
private fun FlexTabletopClockFace(
    hourText: String,
    minuteText: String,
    secondText: String,
    amPmLabel: String?,
    dateString: String,
    settings: FoldStandSettings,
    sensorState: FoldSensorState,
    systemStatus: SystemStatusState,
    notificationFeed: NotificationFeedState,
    primaryColor: Color,
    secondaryColor: Color,
    subtleColor: Color,
    scaleBase: Float,
    isPreview: Boolean,
    hingeTopFraction: Float
) {
    val topWeight = hingeTopFraction.coerceIn(0.42f, 0.58f)
    val bottomWeight = (1f - topWeight).coerceAtLeast(0.40f)
    val digitSp = (scaleBase * (if (isPreview) 0.25f else 0.28f)).coerceIn(38f, 124f).sp

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper display half (above physical fold crease)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(topWeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$hourText:$minuteText",
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = digitSp,
                        letterSpacing = (-2).sp,
                        color = primaryColor
                    )
                )
                if (settings.showSeconds) {
                    Text(
                        text = secondText,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = (digitSp.value * 0.28f).coerceIn(12f, 28f).sp,
                            color = secondaryColor
                        ),
                        modifier = Modifier.padding(start = 6.dp, bottom = if (isPreview) 4.dp else 14.dp)
                    )
                }
                if (amPmLabel != null) {
                    Text(
                        text = amPmLabel,
                        style = TextStyle(
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = (digitSp.value * 0.2f).coerceIn(10f, 20f).sp,
                            color = subtleColor
                        ),
                        modifier = Modifier.padding(start = 4.dp, bottom = if (isPreview) 6.dp else 14.dp)
                    )
                }
            }
            if (settings.showDate) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateString,
                    style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = if (isPreview) 12.sp else 18.sp,
                        color = secondaryColor
                    )
                )
            }
        }

        // Subtle hinge crease hairline indicator
        Box(
            modifier = Modifier
                .fillMaxWidth(0.32f)
                .height(1.dp)
                .background(subtleColor.copy(alpha = 0.22f))
        )

        // Lower display half (tabletop base plane)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(bottomWeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (settings.showNotificationIcons && notificationFeed.apps.isNotEmpty()) {
                AodNotificationIconsRow(
                    notificationFeed = notificationFeed,
                    primaryColor = primaryColor,
                    subtleColor = subtleColor,
                    compact = isPreview
                )
                Spacer(modifier = Modifier.height(if (isPreview) 8.dp else 16.dp))
            }
            if (settings.showStatusStrip) {
                AodStatusIconStrip(
                    systemStatus = systemStatus,
                    sensorState = sensorState,
                    primaryColor = primaryColor,
                    subtleColor = subtleColor,
                    compact = isPreview
                )
            }
        }
    }
}

@Composable
fun AodNotificationIconsRow(
    notificationFeed: NotificationFeedState,
    primaryColor: Color,
    subtleColor: Color,
    compact: Boolean
) {
    val badgeSize = if (compact) 26.dp else 36.dp
    val iconSize = if (compact) 15.dp else 21.dp
    val notifCd = stringResource(R.string.cd_notification_app_icon)

    Row(
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        notificationFeed.apps.forEach { app ->
            Box(contentAlignment = Alignment.TopEnd) {
                Surface(
                    color = primaryColor.copy(alpha = 0.12f),
                    shape = CircleShape,
                    modifier = Modifier.size(badgeSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (app.iconBitmap != null) {
                            Image(
                                bitmap = app.iconBitmap,
                                contentDescription = notifCd,
                                colorFilter = ColorFilter.tint(primaryColor),
                                modifier = Modifier.size(iconSize)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = notifCd,
                                tint = primaryColor,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }
                }
                if (app.count > 1) {
                    Surface(
                        color = primaryColor,
                        shape = CircleShape,
                        modifier = Modifier.offset(x = 3.dp, y = (-2).dp)
                    ) {
                        Text(
                            text = if (app.count > 9) "9+" else app.count.toString(),
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 8.sp else 9.sp,
                                color = PureOledBlack
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }

        if (notificationFeed.overflowCount > 0) {
            Surface(
                color = subtleColor.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(badgeSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "+${notificationFeed.overflowCount}",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 10.sp else 12.sp,
                            color = primaryColor
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AodStatusIconStrip(
    systemStatus: SystemStatusState,
    sensorState: FoldSensorState,
    primaryColor: Color,
    subtleColor: Color,
    compact: Boolean
) {
    val iconSize = if (compact) 14.dp else 18.dp
    val fontSize = if (compact) 11.sp else 13.sp

    val postureLabel = when (sensorState.posture) {
        DevicePosture.TENT -> stringResource(R.string.posture_tent)
        DevicePosture.TABLETOP -> stringResource(R.string.posture_tabletop)
        DevicePosture.LANDSCAPE -> stringResource(R.string.posture_landscape)
        DevicePosture.FLAT -> stringResource(R.string.posture_flat)
        DevicePosture.PORTRAIT -> stringResource(R.string.posture_portrait)
    }

    val angleSuffix = sensorState.hingeAngleDegrees?.let { " ${it.toInt()}°" } ?: ""

    val ringerIcon = when (systemStatus.ringerState) {
        RingerState.SILENT -> Icons.Rounded.NotificationsOff
        RingerState.VIBRATE -> Icons.Rounded.Vibration
        RingerState.NORMAL -> Icons.Rounded.NotificationsActive
    }
    val ringerLabel = when (systemStatus.ringerState) {
        RingerState.SILENT -> stringResource(R.string.bedside_ringer_silent)
        RingerState.VIBRATE -> stringResource(R.string.bedside_ringer_vibrate)
        RingerState.NORMAL -> stringResource(R.string.bedside_ringer_normal)
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Next Alarm chip
        StatusMiniBadge(
            icon = Icons.Rounded.Alarm,
            contentDescription = stringResource(R.string.cd_alarm_status),
            text = systemStatus.nextAlarmFormatted ?: stringResource(R.string.bedside_no_alarm),
            tint = if (systemStatus.nextAlarmFormatted != null) primaryColor else subtleColor,
            iconSize = iconSize,
            fontSize = fontSize
        )

        // Battery & charging chip
        StatusMiniBadge(
            icon = if (systemStatus.isCharging) {
                Icons.Rounded.BatteryChargingFull
            } else {
                Icons.Rounded.BatteryStd
            },
            contentDescription = stringResource(R.string.cd_battery_status),
            text = "%${systemStatus.batteryPercent}",
            tint = primaryColor.copy(alpha = 0.85f),
            iconSize = iconSize,
            fontSize = fontSize
        )

        // Sound / Ringer chip
        StatusMiniBadge(
            icon = ringerIcon,
            contentDescription = stringResource(R.string.cd_ringer_status),
            text = if (compact) "" else ringerLabel,
            tint = subtleColor,
            iconSize = iconSize,
            fontSize = fontSize
        )

        // Posture / Hinge Angle badge
        if (!compact || sensorState.hasHingeSensor) {
            StatusMiniBadge(
                icon = if (sensorState.hasHingeSensor) {
                    Icons.Rounded.DevicesFold
                } else {
                    Icons.Rounded.StayCurrentLandscape
                },
                contentDescription = stringResource(R.string.cd_posture_status),
                text = "$postureLabel$angleSuffix",
                tint = subtleColor,
                iconSize = iconSize,
                fontSize = fontSize
            )
        }
    }
}

@Composable
private fun StatusMiniBadge(
    icon: ImageVector,
    contentDescription: String,
    text: String,
    tint: Color,
    iconSize: Dp,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Surface(
        color = tint.copy(alpha = 0.08f),
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
            if (text.isNotEmpty()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = text,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = fontSize,
                        color = tint
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
