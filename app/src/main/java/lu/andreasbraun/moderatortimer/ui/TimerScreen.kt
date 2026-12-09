package lu.andreasbraun.moderatortimer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import lu.andreasbraun.moderatortimer.Phase
import lu.andreasbraun.moderatortimer.R
import lu.andreasbraun.moderatortimer.TimerLogic
import lu.andreasbraun.moderatortimer.TimerViewModel
import lu.andreasbraun.moderatortimer.fontFamily
import lu.andreasbraun.moderatortimer.timerTheme

@Composable
fun TimerScreen(vm: TimerViewModel) {
    val s = vm.settings
    FullScreenEffect(s.fullBrightness)

    val theme = timerTheme(s.theme)
    val font = fontFamily(s.font)
    val remaining = vm.remainingMs
    val phase = TimerLogic.phase(remaining, s.warnSec, s.finalSec)

    // Flash: swap to the inverted colours every 250 ms for a few seconds after zero.
    val flashing = vm.running && vm.now < vm.flashUntil
    val inverted = flashing && ((vm.flashUntil - vm.now) / 250) % 2 == 0L
    val colors = if (inverted) theme.flash else theme.forPhase(phase)
    val spec: AnimationSpec<Color> = if (flashing) snap() else tween(400)
    val bg by animateColorAsState(colors.bg, spec, label = "bg")
    val fg by animateColorAsState(colors.fg, spec, label = "fg")

    var controls by remember { mutableStateOf(true) }
    var poke by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    var picker by remember { mutableStateOf(false) }

    // While running, the controls fade out after a few seconds so only the time remains.
    LaunchedEffect(controls, vm.running, poke) {
        if (controls && vm.running) {
            delay(4_000)
            controls = false
        }
    }

    // A stray back gesture at the lectern first only shows the controls.
    BackHandler {
        when {
            picker -> picker = false
            !controls -> { controls = true; poke++ }
            else -> vm.closeTimer()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { controls = !controls; poke++ },
                    onDoubleTap = { vm.toggle() },
                )
            }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val time = TimerLogic.display(remaining)
            val msg = message
            if (msg != null) {
                FitText(msg, fg, font, Modifier.weight(0.5f).fillMaxWidth())
                FitText(time, fg, font, Modifier.weight(0.5f).fillMaxWidth())
            } else {
                FitText(time, fg, font, Modifier.weight(1f).fillMaxWidth())
            }
            if (phase == Phase.OVERTIME && remaining <= -1_000) {
                FitText(
                    stringResource(R.string.overtime), fg, font,
                    Modifier.weight(0.13f).fillMaxWidth(), widthFill = 0.6f,
                )
            }
            if (s.showProgress) {
                Spacer(Modifier.height(8.dp))
                ProgressBar(TimerLogic.progress(vm.elapsedMs, vm.durationMs), fg)
            }
        }

        AnimatedVisibility(
            visible = controls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Controls(
                running = vm.running,
                canReset = !vm.running && vm.elapsedMs > 0,
                messageShown = message != null,
                onClose = vm::closeTimer,
                onToggle = { vm.toggle(); poke++ },
                onMinus = { vm.adjust(-60_000); poke++ },
                onPlus = { vm.adjust(60_000); poke++ },
                onReset = { vm.reset(); poke++ },
                onMessage = {
                    if (message != null) message = null else picker = true
                    poke++
                },
            )
        }
    }

    if (picker) {
        MessagePicker(
            messages = s.messages.filter { it.isNotBlank() },
            onPick = { message = it; picker = false },
            onDismiss = { picker = false },
        )
    }
}

@Composable
private fun Controls(
    running: Boolean,
    canReset: Boolean,
    messageShown: Boolean,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onReset: () -> Unit,
    onMessage: () -> Unit,
) {
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
        Surface(
            onClick = onClose,
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier.align(Alignment.TopStart).size(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) { CloseIcon(Color.White) }
        }
        Text(
            stringResource(R.string.tap_hint),
            color = Color.White,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(start = 64.dp, end = 64.dp, top = 12.dp)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Pill("−1′", onClick = onMinus)
                Surface(onClick = onToggle, shape = CircleShape, color = Color.White, modifier = Modifier.size(76.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        if (running) PauseIcon(Color.Black) else PlayIcon(Color.Black)
                    }
                }
                Pill("+1′", onClick = onPlus)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill(stringResource(R.string.reset), enabled = canReset, onClick = onReset)
                Pill(
                    stringResource(if (messageShown) R.string.hide_message else R.string.message),
                    onClick = onMessage,
                )
            }
        }
    }
}

@Composable
private fun Pill(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = if (enabled) 0.18f else 0.06f),
    ) {
        Text(
            label,
            color = Color.White.copy(alpha = if (enabled) 1f else 0.4f),
            fontSize = 18.sp,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun MessagePicker(messages: List<String>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                messages.forEach { m ->
                    Surface(
                        onClick = { onPick(m) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(m, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp))
                    }
                }
            }
        }
    }
}
