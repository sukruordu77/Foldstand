package com.example.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs

enum class DevicePosture {
    TENT,
    TABLETOP,
    LANDSCAPE,
    PORTRAIT,
    FLAT
}

data class FoldSensorState(
    val hasHingeSensor: Boolean = false,
    val hingeAngleDegrees: Float? = null,
    val ambientLux: Float? = null,
    val posture: DevicePosture = DevicePosture.PORTRAIT,
    val isDarkRoom: Boolean = false,
    val isReverseLandscape: Boolean = false
)

class FoldSensorMonitor(private val context: Context) {

    fun observeSensors(
        minHingeTriggerAngle: Int = 35,
        maxHingeTriggerAngle: Int = 145
    ): Flow<FoldSensorState> = callbackFlow {
        val sensorManager = context.getSystemService(SensorManager::class.java)
        if (sensorManager == null) {
            trySend(FoldSensorState())
            close()
            return@callbackFlow
        }

        val hingeSensor: Sensor? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            sensorManager.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)
        } else {
            null
        }
        val gravitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        var currentHinge: Float? = null
        var currentLux: Float? = null
        var gx = 0f
        var gy = 9.8f
        var gz = 0f

        fun computeState(): FoldSensorState {
            val absX = abs(gx)
            val absY = abs(gy)
            val absZ = abs(gz)

            val isHingeFoldedInRange = currentHinge != null &&
                currentHinge!! >= minHingeTriggerAngle &&
                currentHinge!! <= maxHingeTriggerAngle

            val posture = when {
                isHingeFoldedInRange -> {
                    // Tent posture has the hinge apex facing upward and the display plane tilted upright
                    // Tabletop posture has the base half resting flat (stronger Z component)
                    if (absZ > 6.5f && absY < 6.5f && absX < 6.5f) {
                        DevicePosture.TABLETOP
                    } else if (absX > absY * 0.9f || gy < -2.0f) {
                        DevicePosture.TENT
                    } else {
                        DevicePosture.TABLETOP
                    }
                }
                currentHinge != null && currentHinge!! > maxHingeTriggerAngle && absZ > 7.5f -> {
                    DevicePosture.FLAT
                }
                absX > absY * 1.15f && absX > 4.0f -> DevicePosture.LANDSCAPE
                absZ > 8.2f -> DevicePosture.FLAT
                else -> DevicePosture.PORTRAIT
            }

            val isDark = currentLux != null && currentLux!! < 10f
            val isReverse = gx < -4.0f

            return FoldSensorState(
                hasHingeSensor = hingeSensor != null,
                hingeAngleDegrees = currentHinge,
                ambientLux = currentLux,
                posture = posture,
                isDarkRoom = isDark,
                isReverseLandscape = isReverse
            )
        }

        trySend(computeState())

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_HINGE_ANGLE -> {
                        if (event.values.isNotEmpty()) {
                            currentHinge = event.values[0].coerceIn(0f, 180f)
                            trySend(computeState())
                        }
                    }
                    Sensor.TYPE_GRAVITY, Sensor.TYPE_ACCELEROMETER -> {
                        if (event.values.size >= 3) {
                            // Low-pass filter for smooth posture classification
                            gx = gx * 0.75f + event.values[0] * 0.25f
                            gy = gy * 0.75f + event.values[1] * 0.25f
                            gz = gz * 0.75f + event.values[2] * 0.25f
                            trySend(computeState())
                        }
                    }
                    Sensor.TYPE_LIGHT -> {
                        if (event.values.isNotEmpty()) {
                            currentLux = event.values[0].coerceAtLeast(0f)
                            trySend(computeState())
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        hingeSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        gravitySensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        lightSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
