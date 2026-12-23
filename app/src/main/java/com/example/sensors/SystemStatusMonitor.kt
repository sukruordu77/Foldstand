package com.example.sensors

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ChargeSource {
    NONE,
    AC,
    USB,
    WIRELESS
}

enum class RingerState {
    NORMAL,
    VIBRATE,
    SILENT
}

data class SystemStatusState(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val chargeSource: ChargeSource = ChargeSource.NONE,
    val nextAlarmFormatted: String? = null,
    val ringerState: RingerState = RingerState.NORMAL
)

class SystemStatusMonitor(private val context: Context) {

    fun observeStatus(use24HourFormat: Boolean = true): Flow<SystemStatusState> = callbackFlow {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val audioManager = context.getSystemService(AudioManager::class.java)

        var batteryPct = 100
        var charging = false
        var source = ChargeSource.NONE

        fun readBattery(intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0 && scale > 0) {
                batteryPct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
            }
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            source = when {
                (plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS) != 0 -> ChargeSource.WIRELESS
                (plugged and BatteryManager.BATTERY_PLUGGED_AC) != 0 -> ChargeSource.AC
                (plugged and BatteryManager.BATTERY_PLUGGED_USB) != 0 -> ChargeSource.USB
                else -> ChargeSource.NONE
            }
        }

        fun readNextAlarm(): String? {
            val next = try {
                alarmManager?.nextAlarmClock
            } catch (_: SecurityException) {
                null
            } ?: return null
            val triggerMillis = next.triggerTime
            val pattern = if (use24HourFormat) "HH:mm" else "hh:mm a"
            val formatter = SimpleDateFormat(pattern, Locale("tr", "TR"))
            return formatter.format(Date(triggerMillis))
        }

        fun readRinger(): RingerState {
            return when (audioManager?.ringerMode) {
                AudioManager.RINGER_MODE_SILENT -> RingerState.SILENT
                AudioManager.RINGER_MODE_VIBRATE -> RingerState.VIBRATE
                else -> RingerState.NORMAL
            }
        }

        fun emitCurrent() {
            trySend(
                SystemStatusState(
                    batteryPercent = batteryPct,
                    isCharging = charging,
                    chargeSource = source,
                    nextAlarmFormatted = readNextAlarm(),
                    ringerState = readRinger()
                )
            )
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    readBattery(intent)
                }
                emitCurrent()
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }

        val initialBattery = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        readBattery(initialBattery)

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        emitCurrent()

        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }
}
