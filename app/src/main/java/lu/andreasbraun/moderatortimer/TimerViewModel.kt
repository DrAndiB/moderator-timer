package lu.andreasbraun.moderatortimer

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class Screen { SETUP, TIMER, CLOCK }

/**
 * Holds the timer. Time is measured with the monotonic elapsedRealtime clock, so the countdown
 * stays exact however often the screen redraws, and it survives rotation.
 */
class TimerViewModel(app: Application) : AndroidViewModel(app) {

    private val store = SettingsStore(app)
    private val signals = Signals(app)

    var settings by mutableStateOf(store.load())
        private set

    var screen by mutableStateOf(Screen.SETUP)

    /** A timer has been opened and not closed. */
    var active by mutableStateOf(false)
        private set
    var running by mutableStateOf(false)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set
    /** Last tick of the clock; reading it makes Compose redraw on every tick. */
    var now by mutableLongStateOf(SystemClock.elapsedRealtime())
        private set
    var flashUntil by mutableLongStateOf(0L)
        private set

    private var accumulatedMs = 0L
    private var startedAt = 0L
    private var lastPhase = Phase.NORMAL
    private var ticker: Job? = null

    val elapsedMs: Long get() = accumulatedMs + if (running) now - startedAt else 0L
    val remainingMs: Long get() = durationMs - elapsedMs
    val phase: Phase get() = TimerLogic.phase(remainingMs, settings.warnSec, settings.finalSec)

    fun update(transform: (Settings) -> Settings) {
        settings = transform(settings)
        store.save(settings)
        // Changing a threshold must not ring a bell by itself.
        lastPhase = phase
    }

    fun openTimer() {
        pause()
        durationMs = settings.durationSec * 1000L
        accumulatedMs = 0
        flashUntil = 0
        now = SystemClock.elapsedRealtime()
        lastPhase = phase
        active = true
        screen = Screen.TIMER
    }

    fun start() {
        if (running || !active) return
        startedAt = SystemClock.elapsedRealtime()
        now = startedAt
        running = true
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                tick()
                delay(40)
            }
        }
    }

    fun pause() {
        if (!running) return
        tick()
        accumulatedMs += now - startedAt
        running = false
        flashUntil = 0
        ticker?.cancel()
    }

    fun toggle() = if (running) pause() else start()

    fun reset() {
        pause()
        accumulatedMs = 0
        flashUntil = 0
        lastPhase = phase
    }

    /** Add or take away time; never below zero. Crossing a threshold this way stays silent. */
    fun adjust(deltaMs: Long) {
        if (!active) return
        durationMs = (durationMs + deltaMs).coerceAtLeast(0L)
        if (phase != Phase.OVERTIME) flashUntil = 0
        lastPhase = phase
    }

    fun closeTimer() {
        pause()
        active = false
        screen = Screen.SETUP
    }

    fun testGong() = signals.gong(1)

    private fun tick() {
        now = SystemClock.elapsedRealtime()
        val p = phase
        if (p.ordinal > lastPhase.ordinal) onEnter(p)
        lastPhase = p
    }

    private fun onEnter(p: Phase) {
        val level = TimerLogic.signalLevel(p)
        if (p == Phase.OVERTIME && settings.flash) flashUntil = now + 5_000
        if (settings.vibrate) signals.vibrate(level)
        if (settings.sound) signals.gong(level)
    }

    override fun onCleared() {
        signals.release()
    }
}
