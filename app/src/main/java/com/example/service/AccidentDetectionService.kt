package com.example.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

data class AccidentSensorData(
    val isSensorAvailable: Boolean = true,
    val isMonitoringActive: Boolean = true,
    val currentGForce: Float = 1.0f,
    val peakGForce: Float = 1.0f,
    val currentGyroRadPerSec: Float = 0.0f,
    val gForceThreshold: Float = 3.2f,
    val gyroThreshold: Float = 4.5f,
    val totalImpactsDetected: Int = 0,
    val lastImpactTimestamp: String? = null,
    val statusMessage: String = "Sensors Active (Accelerometer & Gyroscope Monitoring)"
)

class AccidentDetectionService : SensorEventListener {

    private val _sensorData = MutableStateFlow(AccidentSensorData())
    val sensorData: StateFlow<AccidentSensorData> = _sensorData.asStateFlow()

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null

    private var impactCallback: ((String) -> Unit)? = null
    private var lastImpactTimeMs: Long = 0

    fun startMonitoring(context: Context, onImpactDetected: (String) -> Unit) {
        this.impactCallback = onImpactDetected
        try {
            sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

            val accelAvailable = accelerometer != null
            val gyroAvailable = gyroscope != null

            if (accelAvailable) {
                sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            }
            if (gyroAvailable) {
                sensorManager?.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME)
            }

            _sensorData.update {
                it.copy(
                    isSensorAvailable = accelAvailable || gyroAvailable,
                    isMonitoringActive = true,
                    statusMessage = if (accelAvailable || gyroAvailable) {
                        "Sensors Live: Accelerometer & Gyroscope Active"
                    } else {
                        "Hardware sensors inactive. Fallback simulation engine active."
                    }
                )
            }
            Log.i("AccidentDetection", "Accident detection sensor monitoring started.")
        } catch (e: Exception) {
            Log.w("AccidentDetection", "Could not register sensors: ${e.message}")
        }
    }

    fun stopMonitoring() {
        try {
            sensorManager?.unregisterListener(this)
            _sensorData.update { it.copy(isMonitoringActive = false, statusMessage = "Monitoring Paused") }
        } catch (e: Exception) {
            Log.w("AccidentDetection", "Error stopping sensor monitoring: ${e.message}")
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !_sensorData.value.isMonitoringActive) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val accelMagnitude = sqrt(x * x + y * y + z * z)
                val gForce = accelMagnitude / 9.80665f

                _sensorData.update {
                    it.copy(
                        currentGForce = gForce,
                        peakGForce = maxOf(it.peakGForce, gForce)
                    )
                }

                // Check G-Force Impact threshold
                if (gForce >= _sensorData.value.gForceThreshold) {
                    triggerImpactAlert("Severe G-Force Spike: ${"%.2f".format(gForce)}G (Threshold: ${_sensorData.value.gForceThreshold}G)")
                }
            }

            Sensor.TYPE_GYROSCOPE -> {
                val gx = event.values[0]
                val gy = event.values[1]
                val gz = event.values[2]
                val gyroSpeed = sqrt(gx * gx + gy * gy + gz * gz)

                _sensorData.update {
                    it.copy(currentGyroRadPerSec = gyroSpeed)
                }

                // Check Gyroscope Rollover / Spin threshold
                if (gyroSpeed >= _sensorData.value.gyroThreshold) {
                    triggerImpactAlert("Sudden Vehicle Rotation / Rollover: ${"%.2f".format(gyroSpeed)} rad/s")
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun triggerImpactAlert(reason: String) {
        val now = System.currentTimeMillis()
        if (now - lastImpactTimeMs < 10000) return // 10 second cooldown
        lastImpactTimeMs = now

        val timeStr = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())

        _sensorData.update {
            it.copy(
                totalImpactsDetected = it.totalImpactsDetected + 1,
                lastImpactTimestamp = timeStr,
                statusMessage = "CRASH DETECTED: $reason"
            )
        }

        impactCallback?.invoke(reason)
    }

    fun simulateSuddenCrash(reason: String = "Simulated Impact (3.8G + High Gyro Spin)") {
        val timeStr = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        _sensorData.update {
            it.copy(
                currentGForce = 3.85f,
                peakGForce = maxOf(it.peakGForce, 3.85f),
                currentGyroRadPerSec = 5.20f,
                totalImpactsDetected = it.totalImpactsDetected + 1,
                lastImpactTimestamp = timeStr,
                statusMessage = "CRASH SIMULATION TRIGGERED: $reason"
            )
        }
        impactCallback?.invoke(reason)
    }

    fun updateThresholds(gForceThreshold: Float, gyroThreshold: Float) {
        _sensorData.update {
            it.copy(
                gForceThreshold = gForceThreshold,
                gyroThreshold = gyroThreshold
            )
        }
    }
}
