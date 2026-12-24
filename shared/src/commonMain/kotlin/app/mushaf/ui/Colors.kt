package app.mushaf.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** The names are those of the variables in the Figma file, so that a colour is found in both places. */
@Immutable
class Colors(
    val background: Brush,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDimmed: Color,
    val textBrand: Color,
    val surfaceTint: Color,
)

val LightColors = Colors(
    background = Brush.verticalGradient(0f to Color(0xFFFFFFFF), .45f to Color(0xFFFFFFFF), 1f to Color(0xFFF1EDFA)),
    textPrimary = Color(0xFF1C1640),
    textSecondary = Color(0xFF544F78),
    textDimmed = Color(0xFF625D86),
    textBrand = Color(0xFF2C1C63),
    surfaceTint = Color(0xFFEFEAFA),
)

val DarkColors = Colors(
    background = Brush.verticalGradient(0f to Color(0xFF080B1D), .6f to Color(0xFF0D1130), 1f to Color(0xFF171A45)),
    textPrimary = Color(0xFFFBF4E6),
    textSecondary = Color(0xFFB9BBD8),
    textDimmed = Color(0xFF8D90B4),
    textBrand = Color(0xFFFFD08A),
    surfaceTint = Color(0xFF20245A),
)

val LocalColors = staticCompositionLocalOf { LightColors }
