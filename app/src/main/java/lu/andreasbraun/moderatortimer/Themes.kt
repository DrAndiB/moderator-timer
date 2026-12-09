package lu.andreasbraun.moderatortimer

import android.graphics.Typeface
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

data class PhaseColors(val bg: Color, val fg: Color)

data class TimerTheme(
    @StringRes val label: Int,
    val normal: PhaseColors,
    val warning: PhaseColors,
    val finalPhase: PhaseColors,
    val overtime: PhaseColors,
    /** The inverted look used while the screen flashes at zero. */
    val flash: PhaseColors,
    val clock: PhaseColors,
) {
    fun forPhase(p: Phase) = when (p) {
        Phase.NORMAL -> normal
        Phase.WARNING -> warning
        Phase.FINAL -> finalPhase
        Phase.OVERTIME -> overtime
    }
}

private val White = Color(0xFFFFFFFF)
private val Black = Color(0xFF000000)
private val Ink = Color(0xFF111111)

fun timerTheme(id: ThemeId): TimerTheme = when (id) {
    // Whole screen changes colour: readable from the back of a room.
    ThemeId.TRAFFIC -> TimerTheme(
        R.string.theme_traffic,
        normal = PhaseColors(Color(0xFF1E7B34), White),
        warning = PhaseColors(Color(0xFFF2B705), Ink),
        finalPhase = PhaseColors(Color(0xFFE8590C), White),
        overtime = PhaseColors(Color(0xFFC1121F), White),
        flash = PhaseColors(White, Color(0xFFC1121F)),
        clock = PhaseColors(Black, White),
    )
    // Black screen, coloured digits: discreet on a dark stage.
    ThemeId.DARK -> TimerTheme(
        R.string.theme_dark,
        normal = PhaseColors(Black, White),
        warning = PhaseColors(Black, Color(0xFFFFC107)),
        finalPhase = PhaseColors(Black, Color(0xFFFF7A1A)),
        overtime = PhaseColors(Black, Color(0xFFFF3B30)),
        flash = PhaseColors(Color(0xFFFF3B30), Black),
        clock = PhaseColors(Black, White),
    )
    // White screen, for bright rooms and daylight.
    ThemeId.LIGHT -> TimerTheme(
        R.string.theme_light,
        normal = PhaseColors(White, Ink),
        warning = PhaseColors(Color(0xFFFFE9A8), Ink),
        finalPhase = PhaseColors(Color(0xFFFFC49B), Ink),
        overtime = PhaseColors(Color(0xFFD32F2F), White),
        flash = PhaseColors(Ink, White),
        clock = PhaseColors(White, Ink),
    )
    // Okabe–Ito colours, distinguishable with the common colour-vision deficiencies.
    ThemeId.COLORBLIND -> TimerTheme(
        R.string.theme_colorblind,
        normal = PhaseColors(Color(0xFF0072B2), White),
        warning = PhaseColors(Color(0xFFE69F00), Black),
        finalPhase = PhaseColors(Color(0xFFD55E00), White),
        overtime = PhaseColors(Black, Color(0xFFF0E442)),
        flash = PhaseColors(Color(0xFFF0E442), Black),
        clock = PhaseColors(Color(0xFF0072B2), White),
    )
}

fun fontFamily(id: FontId): FontFamily = when (id) {
    FontId.CLASSIC -> FontFamily.SansSerif
    FontId.CONDENSED -> FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))
    FontId.MONO -> FontFamily.Monospace
}

@StringRes
fun fontLabel(id: FontId): Int = when (id) {
    FontId.CLASSIC -> R.string.font_classic
    FontId.CONDENSED -> R.string.font_condensed
    FontId.MONO -> R.string.font_mono
}
