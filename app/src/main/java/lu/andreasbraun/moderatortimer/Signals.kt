package lu.andreasbraun.moderatortimer

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/** Vibration pulses and a synthesised gong. No sound files: the gong is computed once and cached. */
class Signals(context: Context) {

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    private val audio = Executors.newSingleThreadExecutor()
    private val cache = HashMap<Int, ShortArray>()
    private var track: AudioTrack? = null

    fun vibrate(level: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator() || level <= 0) return
        val pattern = when (level) {
            1 -> longArrayOf(0, 350)
            2 -> longArrayOf(0, 250, 150, 250)
            else -> longArrayOf(0, 700, 200, 700, 200, 700)
        }
        v.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }

    fun gong(strikes: Int) {
        if (strikes <= 0) return
        audio.execute {
            val pcm = cache.getOrPut(strikes) { synthesize(strikes) }
            track?.release()
            val t = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            t.write(pcm, 0, pcm.size)
            t.play()
            track = t
        }
    }

    fun release() {
        audio.execute {
            track?.release()
            track = null
        }
        audio.shutdown()
    }

    /** A soft bell: a few inharmonic partials with exponential decay, struck [strikes] times. */
    private fun synthesize(strikes: Int): ShortArray {
        val spacing = 0.75
        val tail = 2.8
        val n = ((spacing * (strikes - 1) + tail) * RATE).toInt()
        val out = DoubleArray(n)
        val f0 = 587.0
        val ratios = doubleArrayOf(1.0, 2.0, 2.76, 4.07, 5.43)
        val amps = doubleArrayOf(1.0, 0.45, 0.35, 0.18, 0.1)
        val decays = doubleArrayOf(1.4, 2.2, 3.2, 4.8, 6.5)
        for (k in 0 until strikes) {
            val offset = (k * spacing * RATE).toInt()
            for (i in 0 until n - offset) {
                val t = i.toDouble() / RATE
                val attack = min(1.0, t / 0.004)
                var v = 0.0
                for (p in ratios.indices) {
                    v += amps[p] * exp(-decays[p] * t) * sin(2 * PI * f0 * ratios[p] * t)
                }
                out[offset + i] += attack * v
            }
        }
        val peak = out.maxOf { abs(it) }.takeIf { it > 0 } ?: 1.0
        return ShortArray(n) { (out[it] / peak * 0.85 * Short.MAX_VALUE).toInt().toShort() }
    }

    private companion object {
        const val RATE = 44_100
    }
}
