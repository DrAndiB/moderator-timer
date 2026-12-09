package lu.andreasbraun.moderatortimer

import java.util.Locale

enum class Phase { NORMAL, WARNING, FINAL, OVERTIME }

/** Pure timing rules, kept free of Android so they can be unit-tested. */
object TimerLogic {

    /** Which colour phase a remaining time falls into. A threshold of 0 switches that phase off. */
    fun phase(remainingMs: Long, warnSec: Int, finalSec: Int): Phase = when {
        remainingMs <= 0 -> Phase.OVERTIME
        finalSec > 0 && remainingMs <= finalSec * 1000L -> Phase.FINAL
        warnSec > 0 && remainingMs <= warnSec * 1000L -> Phase.WARNING
        else -> Phase.NORMAL
    }

    /**
     * Countdown text. Seconds are rounded up while counting down, so "0:00" appears exactly
     * when the time is up; after that it counts the overtime as "+0:01", "+0:02", …
     */
    fun display(remainingMs: Long): String {
        if (remainingMs > 0) return clock((remainingMs + 999) / 1000)
        val over = -remainingMs / 1000
        return if (over == 0L) "0:00" else "+" + clock(over)
    }

    /** "m:ss" below an hour, "h:mm:ss" above. */
    fun clock(totalSec: Long): String {
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.ROOT, "%d:%02d", m, s)
    }

    /** Share of the time used, 0..1. */
    fun progress(elapsedMs: Long, durationMs: Long): Float =
        if (durationMs <= 0) 1f else (elapsedMs.toFloat() / durationMs).coerceIn(0f, 1f)

    /** How many gong strikes / vibration pulses announce a phase. */
    fun signalLevel(phase: Phase): Int = when (phase) {
        Phase.NORMAL -> 0
        Phase.WARNING -> 1
        Phase.FINAL -> 2
        Phase.OVERTIME -> 3
    }
}
