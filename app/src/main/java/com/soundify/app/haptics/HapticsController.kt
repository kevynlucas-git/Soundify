package com.soundify.app.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object HapticsController {
    @Suppress("DEPRECATION")
    private fun vibrator(context: Context): Vibrator = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    fun supported(context: Context): Boolean = vibrator(context).hasVibrator()
    fun preview(context: Context, style: Int) {
        val v = vibrator(context)
        if (!v.hasVibrator()) return
        val effect = when (style) {
            1 -> VibrationEffect.createWaveform(longArrayOf(0, 35, 45, 35), -1)
            2 -> VibrationEffect.createWaveform(longArrayOf(0, 70, 50, 120), -1)
            else -> VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        try { v.vibrate(effect) } catch (_: Exception) { }
    }
}
