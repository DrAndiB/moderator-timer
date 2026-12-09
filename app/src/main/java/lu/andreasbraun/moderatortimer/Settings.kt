package lu.andreasbraun.moderatortimer

import android.content.Context
import androidx.core.content.edit

enum class ThemeId { TRAFFIC, DARK, LIGHT, COLORBLIND }
enum class FontId { CLASSIC, CONDENSED, MONO }

data class Settings(
    val durationSec: Int = 600,
    val warnSec: Int = 120,
    val finalSec: Int = 30,
    val flash: Boolean = true,
    val vibrate: Boolean = true,
    val sound: Boolean = true,
    val theme: ThemeId = ThemeId.TRAFFIC,
    val font: FontId = FontId.CONDENSED,
    val showProgress: Boolean = true,
    val fullBrightness: Boolean = true,
    val clockSeconds: Boolean = false,
    val volumeKeys: Boolean = false,
    val messages: List<String> = emptyList(),
)

/** Keeps the settings between sessions in plain SharedPreferences. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val defaultMessages = listOf(
        context.getString(R.string.default_msg_1),
        context.getString(R.string.default_msg_2),
        context.getString(R.string.default_msg_3),
        context.getString(R.string.default_msg_4),
    )

    fun load(): Settings {
        val d = Settings()
        return Settings(
            durationSec = prefs.getInt("duration", d.durationSec),
            warnSec = prefs.getInt("warn", d.warnSec),
            finalSec = prefs.getInt("final", d.finalSec),
            flash = prefs.getBoolean("flash", d.flash),
            vibrate = prefs.getBoolean("vibrate", d.vibrate),
            sound = prefs.getBoolean("sound", d.sound),
            theme = enumOr(prefs.getString("theme", null), d.theme),
            font = enumOr(prefs.getString("font", null), d.font),
            showProgress = prefs.getBoolean("progress", d.showProgress),
            fullBrightness = prefs.getBoolean("brightness", d.fullBrightness),
            clockSeconds = prefs.getBoolean("clockSeconds", d.clockSeconds),
            volumeKeys = prefs.getBoolean("volumeKeys", d.volumeKeys),
            messages = defaultMessages.indices.map { i ->
                prefs.getString("msg$i", null) ?: defaultMessages[i]
            },
        )
    }

    fun save(s: Settings) = prefs.edit {
        putInt("duration", s.durationSec)
        putInt("warn", s.warnSec)
        putInt("final", s.finalSec)
        putBoolean("flash", s.flash)
        putBoolean("vibrate", s.vibrate)
        putBoolean("sound", s.sound)
        putString("theme", s.theme.name)
        putString("font", s.font.name)
        putBoolean("progress", s.showProgress)
        putBoolean("brightness", s.fullBrightness)
        putBoolean("clockSeconds", s.clockSeconds)
        putBoolean("volumeKeys", s.volumeKeys)
        s.messages.forEachIndexed { i, m -> putString("msg$i", m) }
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, fallback: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: fallback
}
