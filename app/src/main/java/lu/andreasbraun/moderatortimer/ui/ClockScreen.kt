package lu.andreasbraun.moderatortimer.ui

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import lu.andreasbraun.moderatortimer.Screen
import lu.andreasbraun.moderatortimer.TimerViewModel
import lu.andreasbraun.moderatortimer.fontFamily
import lu.andreasbraun.moderatortimer.timerTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun ClockScreen(vm: TimerViewModel) {
    val s = vm.settings
    FullScreenEffect(s.fullBrightness)
    val colors = timerTheme(s.theme).clock

    val is24h = DateFormat.is24HourFormat(LocalContext.current)
    val pattern = (if (is24h) "HH:mm" else "h:mm") + if (s.clockSeconds) ":ss" else ""
    val formatter = remember(pattern) { DateTimeFormatter.ofPattern(pattern) }
    val time by produceState(LocalTime.now()) {
        while (true) {
            value = LocalTime.now()
            delay(1_000 - System.currentTimeMillis() % 1_000 + 5)
        }
    }

    var controls by remember { mutableStateOf(true) }
    LaunchedEffect(controls) {
        if (controls) {
            delay(3_000)
            controls = false
        }
    }
    BackHandler { vm.screen = Screen.SETUP }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.bg)
            .pointerInput(Unit) { detectTapGestures(onTap = { controls = !controls }) }
    ) {
        FitText(
            time.format(formatter), colors.fg, fontFamily(s.font),
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout).padding(12.dp),
        )
        AnimatedVisibility(controls, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
                Surface(
                    onClick = { vm.screen = Screen.SETUP },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) { CloseIcon(Color.White) }
                }
            }
        }
    }
}
