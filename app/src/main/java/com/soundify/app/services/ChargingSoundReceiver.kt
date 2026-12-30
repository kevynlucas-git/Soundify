package com.soundify.app.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri

class ChargingSoundReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_POWER_CONNECTED) return
        val prefs = context.getSharedPreferences("soundify", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("charging_sound_enabled", false)) return
        val uri = prefs.getString("charging_sound_uri", null)?.let(Uri::parse) ?: return
        try {
            val player = MediaPlayer().apply {
                setDataSource(context, uri)
                setOnCompletionListener { it.release() }
                setOnErrorListener { mp, _, _ -> mp.release(); true }
                prepare()
                start()
            }
        } catch (_: Exception) { }
    }
}
