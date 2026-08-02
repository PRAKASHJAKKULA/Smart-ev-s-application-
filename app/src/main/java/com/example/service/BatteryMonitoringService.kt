package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.model.EvVehicle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LowBatteryNotification(
    val id: String = "low_battery_${System.currentTimeMillis()}",
    val batteryPercent: Int,
    val estimatedRangeKm: Int,
    val title: String = "CRITICAL: Low EV Battery Alert (<20%)",
    val message: String,
    val timestamp: String,
    val isDismissed: Boolean = false
)

class BatteryMonitoringService {

    private val _lowBatteryNotification = MutableStateFlow<LowBatteryNotification?>(null)
    val lowBatteryNotification: StateFlow<LowBatteryNotification?> = _lowBatteryNotification.asStateFlow()

    private var lastNotifiedPercent: Int? = null

    fun processVehicleTelemetry(vehicle: EvVehicle, context: Context? = null) {
        val currentPercent = vehicle.batteryPercent

        if (currentPercent < 20) {
            // Trigger notification if not already triggered for this battery level drop below 20%
            val shouldNotify = lastNotifiedPercent == null || lastNotifiedPercent!! >= 20 ||
                    (_lowBatteryNotification.value == null && !isDismissedForCurrentLevel(currentPercent))

            if (shouldNotify) {
                val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                val rangeStr = "${vehicle.estimatedRangeKm} km remaining"
                val notificationMsg = "Battery is down to $currentPercent% ($rangeStr). Please find a fast charging station immediately."

                val newAlert = LowBatteryNotification(
                    batteryPercent = currentPercent,
                    estimatedRangeKm = vehicle.estimatedRangeKm,
                    message = notificationMsg,
                    timestamp = timeStr,
                    isDismissed = false
                )

                _lowBatteryNotification.value = newAlert
                lastNotifiedPercent = currentPercent

                // Send Android System Notification if Context is available
                context?.let { sendSystemNotification(it, newAlert) }
            } else if (_lowBatteryNotification.value != null && !_lowBatteryNotification.value!!.isDismissed) {
                // Update live values (percent and range) in existing active notification
                _lowBatteryNotification.value = _lowBatteryNotification.value?.copy(
                    batteryPercent = currentPercent,
                    estimatedRangeKm = vehicle.estimatedRangeKm,
                    message = "Battery is down to $currentPercent% (${vehicle.estimatedRangeKm} km remaining). Please find a fast charging station immediately."
                )
            }
        } else {
            // Reset state when battery charges back to 20% or higher
            if (lastNotifiedPercent != null && lastNotifiedPercent!! < 20) {
                _lowBatteryNotification.value = null
            }
            lastNotifiedPercent = currentPercent
        }
    }

    private var dismissedLevel: Int? = null

    private fun isDismissedForCurrentLevel(percent: Int): Boolean {
        return dismissedLevel == percent
    }

    fun dismissNotification() {
        _lowBatteryNotification.value?.let {
            dismissedLevel = it.batteryPercent
        }
        _lowBatteryNotification.value = null
    }

    private fun sendSystemNotification(context: Context, alert: LowBatteryNotification) {
        try {
            val channelId = "ev_battery_alerts"
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
                val channel = NotificationChannel(
                    channelId,
                    "EV Battery Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications for low EV battery warnings"
                }
                notificationManager.createNotificationChannel(channel)
            }

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(alert.title)
                .setContentText(alert.message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

            notificationManager?.notify(1001, builder.build())
            Log.i("BatteryMonitoringService", "System Notification posted: ${alert.title}")
        } catch (e: Exception) {
            Log.w("BatteryMonitoringService", "Could not send system notification: ${e.message}")
        }
    }
}
