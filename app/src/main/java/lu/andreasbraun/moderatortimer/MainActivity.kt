package lu.andreasbraun.moderatortimer

import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import lu.andreasbraun.moderatortimer.ui.ClockScreen
import lu.andreasbraun.moderatortimer.ui.SetupScreen
import lu.andreasbraun.moderatortimer.ui.TimerScreen

class MainActivity : ComponentActivity() {

    private val vm: TimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContent { App(vm) }
    }

    /**
     * Presentation clickers and Bluetooth keyboards: they send Page Down / Page Up, arrows,
     * Space or Enter. Handled before Compose sees them, so focus never gets in the way.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (vm.screen != Screen.TIMER) return super.dispatchKeyEvent(event)
        val volume = vm.settings.volumeKeys
        val action = when (event.keyCode) {
            KeyEvent.KEYCODE_PAGE_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE,
            KeyEvent.KEYCODE_HEADSETHOOK -> KeyAction.TOGGLE

            KeyEvent.KEYCODE_PAGE_UP, KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_UP -> KeyAction.ADD_MINUTE

            KeyEvent.KEYCODE_VOLUME_UP -> if (volume) KeyAction.TOGGLE else null
            KeyEvent.KEYCODE_VOLUME_DOWN -> if (volume) KeyAction.ADD_MINUTE else null
            else -> null
        } ?: return super.dispatchKeyEvent(event)

        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            when (action) {
                KeyAction.TOGGLE -> vm.toggle()
                KeyAction.ADD_MINUTE -> vm.adjust(60_000)
            }
        }
        return true
    }

    private enum class KeyAction { TOGGLE, ADD_MINUTE }
}

@Composable
private fun App(vm: TimerViewModel) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF6FD68A),
            onPrimary = Color(0xFF00210B),
            background = Color(0xFF0E1216),
            surface = Color(0xFF0E1216),
            surfaceVariant = Color(0xFF1C2329),
        )
    ) {
        when (vm.screen) {
            Screen.SETUP -> SetupScreen(vm)
            Screen.TIMER -> TimerScreen(vm)
            Screen.CLOCK -> ClockScreen(vm)
        }
    }
}
