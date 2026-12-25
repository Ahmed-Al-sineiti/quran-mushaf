package app.quran.mushaf.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Only what the first screen needs. Ticket 202 brings the rest of the Figma variables. */
@Immutable
class Colors(
    val textPrimary: Color,
    /** Repeated in androidApp's colors.xml and fractions.xml for the moment before the first frame. */
    val background: Brush,
)

private val Light = Colors(
    textPrimary = Color(0xFF1C1640),
    background = Brush.verticalGradient(0f to Color(0xFFFFFFFF), 0.45f to Color(0xFFFFFFFF), 1f to Color(0xFFF1EDFA)),
)

private val Dark = Colors(
    textPrimary = Color(0xFFFBF4E6),
    background = Brush.verticalGradient(0f to Color(0xFF080B1D), 0.6f to Color(0xFF0D1130), 1f to Color(0xFF171A45)),
)

val LocalColors = staticCompositionLocalOf { Light }

@Composable
fun Theme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalColors provides if (isSystemInDarkTheme()) Dark else Light, content = content)
}
