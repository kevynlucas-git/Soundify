package com.soundify.app.services

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.Context

/** Vibrates for notifications explicitly categorized as CALL or ALARM.
 * Requires the user to grant Notification Access in Android settings. */
class CallAlarmVibrationListener : NotificationListenerService() {
    @Suppress("DEPRECATION")
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val category = sbn.notification.category
        if (category != Notification.CATEGORY_CALL && category != Notification.CATEGORY_ALARM) return
        val prefs = getSharedPreferences("soundify", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("call_alarm_vibration_enabled", true)) return
        val vibrator = if (Build.VERSION.SDK_INT >= 31)
            getSystemService(VibratorManager::class.java).defaultVibrator
        else getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            val pattern = if (category == Notification.CATEGORY_CALL) longArrayOf(0, 350, 180, 350) else longArrayOf(0, 120, 100, 120, 100, 250)
            try { vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1)) } catch (_: Exception) { }
        }
    }
}
