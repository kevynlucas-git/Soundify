package com.soundify.app.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Effects are attached to the global output mix (session 0) where the device permits it.
 * Android/OEM audio policies may reject global effects or bypass them for some apps/routes. */
object AudioEffectsController {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var enhancer: LoudnessEnhancer? = null
    var bandCount: Int = 5; private set
    var minLevelMb: Short = -1500; private set
    var maxLevelMb: Short = 1500; private set

    suspend fun initialize(): Boolean = withContext(Dispatchers.IO) {
        release()
        var ok = false
        try {
            val eq = Equalizer(1000, 0)
            bandCount = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            minLevelMb = range[0]; maxLevelMb = range[1]
            equalizer = eq
            ok = true
        } catch (_: Exception) { equalizer = null }
        try { bassBoost = BassBoost(1000, 0) } catch (_: Exception) { bassBoost = null }
        try { enhancer = LoudnessEnhancer(0) } catch (_: Exception) { enhancer = null }
        ok
    }

    suspend fun setEqualizerEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        try { equalizer?.enabled = enabled } catch (_: Exception) { }
    }
    suspend fun setBand(index: Int, db: Float) = withContext(Dispatchers.IO) {
        try {
            val eq = equalizer ?: return@withContext
            if (index in 0 until eq.numberOfBands.toInt()) {
                val mb = (db * 100f).toInt().coerceIn(minLevelMb.toInt(), maxLevelMb.toInt()).toShort()
                eq.setBandLevel(index.toShort(), mb)
            }
        } catch (_: Exception) { }
    }
    suspend fun setBass(enabled: Boolean, strength: Int) = withContext(Dispatchers.IO) {
        try { bassBoost?.setStrength(strength.coerceIn(0, 1000).toShort()); bassBoost?.enabled = enabled }
        catch (_: Exception) { }
    }
    suspend fun setBoost(enabled: Boolean, gainMb: Int) = withContext(Dispatchers.IO) {
        try { enhancer?.setTargetGain(gainMb.coerceIn(0, 1000)); enhancer?.enabled = enabled }
        catch (_: Exception) { }
    }
    fun release() {
        try { equalizer?.release() } catch (_: Exception) { }; equalizer = null
        try { bassBoost?.release() } catch (_: Exception) { }; bassBoost = null
        try { enhancer?.release() } catch (_: Exception) { }; enhancer = null
    }
}
