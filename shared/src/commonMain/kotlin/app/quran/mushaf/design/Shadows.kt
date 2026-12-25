package app.quran.mushaf.design

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** The Figma effect styles Shadow/Card and Shadow/Small. [resting] is under the cards of a page, which the dark design leaves flat. */
@Immutable
class Shadows(val card: Shadow, val small: Shadow, val resting: Shadow?)

private val LightCard = Shadow(radius = 30.dp, color = Color(0x242C1C63), offset = DpOffset(0.dp, 10.dp))

val LightShadows = Shadows(
    card = LightCard,
    small = Shadow(radius = 10.dp, color = Color(0x242C1C63), offset = DpOffset(0.dp, 3.dp)),
    resting = LightCard,
)

val DarkShadows = Shadows(
    card = Shadow(radius = 36.dp, color = Color(0x80030412), offset = DpOffset(0.dp, 14.dp)),
    small = Shadow(radius = 10.dp, color = Color(0x66030412), offset = DpOffset(0.dp, 3.dp)),
    resting = null,
)

val LocalShadows = staticCompositionLocalOf { LightShadows }
