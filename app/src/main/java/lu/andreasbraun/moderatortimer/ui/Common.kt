package lu.andreasbraun.moderatortimer.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.min

/**
 * One line of text, as large as fits its box. The size is computed from a template with every
 * digit replaced by 0, so the digits don't jump in size as the seconds change.
 */
@Composable
fun FitText(
    text: String,
    color: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    widthFill: Float = 0.94f,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val measurer = rememberTextMeasurer()
        val baseStyle = remember(fontFamily) {
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            )
        }
        val template = remember(text) { text.map { if (it.isDigit()) '0' else it }.joinToString("") }
        val maxW = constraints.maxWidth
        val maxH = constraints.maxHeight
        val fontSize = remember(template, maxW, maxH, baseStyle) {
            val m = measurer.measure(template, style = baseStyle.copy(fontSize = 100.sp), softWrap = false, maxLines = 1)
            if (m.size.width == 0 || m.size.height == 0 || maxW == Constraints.Infinity) {
                24.sp
            } else {
                val byWidth = maxW * widthFill / m.size.width
                val byHeight = if (maxH == Constraints.Infinity) byWidth else maxH * 0.98f / m.size.height
                (100f * min(byWidth, byHeight)).sp
            }
        }
        Text(text, style = baseStyle.copy(fontSize = fontSize, color = color), maxLines = 1, softWrap = false)
    }
}

/** Hides the system bars, keeps the screen on and optionally turns the brightness up, while shown. */
@Composable
fun FullScreenEffect(fullBrightness: Boolean) {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(fullBrightness) {
        val window = activity.window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (fullBrightness) {
            window.attributes = window.attributes.apply { screenBrightness = 1f }
        }
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window.attributes = window.attributes.apply {
                screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

@Composable
fun ProgressBar(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(color.copy(alpha = 0.25f))
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(color))
    }
}

@Composable
fun PlayIcon(color: Color, size: Dp = 30.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.22f, h * 0.1f)
            lineTo(w * 0.92f, h * 0.5f)
            lineTo(w * 0.22f, h * 0.9f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
fun PauseIcon(color: Color, size: Dp = 30.dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bar = Size(w * 0.26f, h * 0.8f)
        drawRect(color, Offset(w * 0.16f, h * 0.1f), bar)
        drawRect(color, Offset(w * 0.58f, h * 0.1f), bar)
    }
}

@Composable
fun CloseIcon(color: Color, size: Dp = 22.dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width
        val stroke = s * 0.13f
        drawLine(color, Offset(s * 0.15f, s * 0.15f), Offset(s * 0.85f, s * 0.85f), stroke, StrokeCap.Round)
        drawLine(color, Offset(s * 0.85f, s * 0.15f), Offset(s * 0.15f, s * 0.85f), stroke, StrokeCap.Round)
    }
}
