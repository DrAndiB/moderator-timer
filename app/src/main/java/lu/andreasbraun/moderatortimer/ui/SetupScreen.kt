package lu.andreasbraun.moderatortimer.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import lu.andreasbraun.moderatortimer.FontId
import lu.andreasbraun.moderatortimer.R
import lu.andreasbraun.moderatortimer.Screen
import lu.andreasbraun.moderatortimer.ThemeId
import lu.andreasbraun.moderatortimer.TimerLogic
import lu.andreasbraun.moderatortimer.TimerViewModel
import lu.andreasbraun.moderatortimer.fontFamily
import lu.andreasbraun.moderatortimer.fontLabel
import lu.andreasbraun.moderatortimer.timerTheme

private val presetsMin = listOf(1, 2, 3, 5, 7, 8, 10, 12, 15, 20, 30, 45, 60)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(vm: TimerViewModel) {
    val s = vm.settings
    val theme = timerTheme(s.theme)

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)

            if (vm.active) {
                FilledTonalButton(onClick = { vm.screen = Screen.TIMER }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.resume_timer, TimerLogic.display(vm.remainingMs)))
                }
            }

            // --- Speaking time ---
            SectionTitle(R.string.speaking_time)
            Text(
                TimerLogic.clock(s.durationSec.toLong()),
                fontSize = 76.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily(s.font),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(-60 to "−1′", -15 to "−15″", 15 to "+15″", 60 to "+1′").forEach { (delta, label) ->
                    OutlinedButton(
                        onClick = { vm.update { it.copy(durationSec = (it.durationSec + delta).coerceIn(15, 5 * 3600)) } },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp),
                    ) { Text(label, fontSize = 18.sp) }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presetsMin.forEach { min ->
                    FilterChip(
                        selected = s.durationSec == min * 60,
                        onClick = { vm.update { it.copy(durationSec = min * 60) } },
                        label = { Text("$min′", fontSize = 16.sp) },
                    )
                }
            }
            Button(onClick = vm::openTimer, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                Text(stringResource(R.string.open_timer), fontSize = 22.sp)
            }
            OutlinedButton(onClick = { vm.screen = Screen.CLOCK }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.show_clock))
            }

            // --- Colour warnings ---
            SectionTitle(R.string.section_warnings)
            ThresholdRow(stringResource(R.string.amber_from), s.warnSec, theme.warning.bg) { v ->
                vm.update { it.copy(warnSec = v) }
            }
            ThresholdRow(stringResource(R.string.red_from), s.finalSec, theme.finalPhase.bg) { v ->
                vm.update { it.copy(finalSec = v) }
            }

            // --- Signals ---
            SectionTitle(R.string.section_signals)
            SwitchRow(stringResource(R.string.flash_at_zero), s.flash) { b -> vm.update { it.copy(flash = b) } }
            SwitchRow(stringResource(R.string.vibration), s.vibrate) { b -> vm.update { it.copy(vibrate = b) } }
            Row(verticalAlignment = Alignment.CenterVertically) {
                SwitchRow(stringResource(R.string.sound), s.sound, Modifier.weight(1f)) { b ->
                    vm.update { it.copy(sound = b) }
                }
                TextButton(onClick = vm::testGong) { Text(stringResource(R.string.test)) }
            }
            Hint(stringResource(R.string.signals_hint))

            // --- Display ---
            SectionTitle(R.string.section_display)
            Text(stringResource(R.string.colours), style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeId.entries.forEach { id ->
                    ThemeSwatch(id, selected = s.theme == id, modifier = Modifier.weight(1f)) {
                        vm.update { it.copy(theme = id) }
                    }
                }
            }
            Text(stringResource(R.string.digits), style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontId.entries.forEach { id ->
                    FontChoice(id, selected = s.font == id, modifier = Modifier.weight(1f)) {
                        vm.update { it.copy(font = id) }
                    }
                }
            }
            SwitchRow(stringResource(R.string.progress_bar), s.showProgress) { b -> vm.update { it.copy(showProgress = b) } }
            SwitchRow(stringResource(R.string.full_brightness), s.fullBrightness) { b -> vm.update { it.copy(fullBrightness = b) } }
            SwitchRow(stringResource(R.string.clock_seconds), s.clockSeconds) { b -> vm.update { it.copy(clockSeconds = b) } }

            // --- Messages ---
            SectionTitle(R.string.section_messages)
            s.messages.forEachIndexed { i, m ->
                OutlinedTextField(
                    value = m,
                    onValueChange = { v ->
                        vm.update { st -> st.copy(messages = st.messages.toMutableList().also { it[i] = v }) }
                    },
                    label = { Text(stringResource(R.string.message_n, i + 1)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // --- Discreet control ---
            SectionTitle(R.string.section_remote)
            SwitchRow(stringResource(R.string.volume_keys), s.volumeKeys) { b -> vm.update { it.copy(volumeKeys = b) } }
            Hint(stringResource(R.string.remote_hint))

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(@StringRes id: Int) {
    Text(
        stringResource(id),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 14.dp),
    )
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SwitchRow(text: String, checked: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    Row(
        modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Step 15 s up to a minute, 30 s above; 0 means off. */
private fun stepUp(v: Int) = (if (v < 60) v + 15 else v + 30).coerceAtMost(3600)
private fun stepDown(v: Int) = (if (v <= 60) v - 15 else v - 30).coerceAtLeast(0)

@Composable
private fun ThresholdRow(label: String, valueSec: Int, swatch: Color, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).background(swatch, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(label, Modifier.weight(1f))
        OutlinedButton(onClick = { onChange(stepDown(valueSec)) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(48.dp)) {
            Text("−", fontSize = 22.sp)
        }
        Text(
            if (valueSec == 0) stringResource(R.string.off) else TimerLogic.clock(valueSec.toLong()),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(76.dp),
        )
        OutlinedButton(onClick = { onChange(stepUp(valueSec)) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(48.dp)) {
            Text("+", fontSize = 22.sp)
        }
    }
}

@Composable
private fun ThemeSwatch(id: ThemeId, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val t = timerTheme(id)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().height(40.dp)) {
                listOf(t.normal, t.warning, t.finalPhase, t.overtime).forEach { c ->
                    Box(Modifier.weight(1f).height(40.dp).background(c.bg), contentAlignment = Alignment.Center) {
                        Text("5", color = c.fg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
            Text(
                stringResource(t.label),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                modifier = Modifier.padding(4.dp),
            )
        }
    }
}

@Composable
private fun FontChoice(id: FontId, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray),
        modifier = modifier,
    ) {
        Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("12:34", fontFamily = fontFamily(id), fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text(stringResource(fontLabel(id)), fontSize = 12.sp)
        }
    }
}
