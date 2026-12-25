package app.quran.mushaf.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_none
import app.quran.mushaf.resources.icon_alt_arrow_left_linear
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

val colors: Colors @Composable @ReadOnlyComposable get() = LocalColors.current
val type: Typography @Composable @ReadOnlyComposable get() = LocalTypography.current

val PillShape = RoundedCornerShape(Radius.full)
val CardShape = RoundedCornerShape(Radius.r28)

/** A text of the interface, from the resource file. */
@Composable
fun str(id: StringResource, vararg args: Any): String = if (args.isEmpty()) stringResource(id) else stringResource(id, *args)

/** A number with its noun in the right Arabic form. The text holds the forms for one, two, few and many. */
@Composable
fun count(id: StringResource, n: Int): String {
    if (n == 0) return stringResource(Res.string.count_none)
    return if (n <= 2) form(id, n) else n.arabic() + " " + form(id, n)
}

/** The noun alone, for a number that is written apart from it. */
@Composable
fun form(id: StringResource, n: Int): String {
    val forms = stringResource(id).split('|')
    return if (n == 1) forms[0] else if (n == 2) forms[1] else if (n % 100 in 3..10) forms[2] else forms[3]
}

fun Int.arabic(): String = toString().arabic()

/** The size of a file in megabytes, with one digit after the point: "١٫٧". */
fun megabytes(bytes: Int): String {
    val tenths = (bytes * 10L + (1 shl 19)) shr 20
    return "${tenths / 10}٫${tenths % 10}".arabic()
}

/** Digits as the design writes them. */
fun String.arabic(): String = buildString { this@arabic.forEach { append(if (it in '0'..'9') '٠' + (it - '0') else it) } }

@Composable
fun Label(
    text: String,
    style: TextStyle = type.bodyM,
    color: Color = colors.textPrimary,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
) = BasicText(text, if (style.fontFamily == type.mushafS.fontFamily) modifier.exactLines(style) else modifier, style.copy(color = color, textAlign = align), overflow = TextOverflow.Ellipsis, maxLines = maxLines)

/** Amiri is taller than its lines in Figma, and Android then adds the difference over the first line and under the last. This takes it away. */
internal fun Modifier.exactLines(style: TextStyle) = layout { measurable, constraints ->
    val text = measurable.measure(constraints.copy(minHeight = 0))
    val line = style.lineHeight.toPx()
    val height = ((text.height / line + 0.05f).toInt().coerceAtLeast(1) * line).roundToInt().coerceAtLeast(constraints.minHeight)
    layout(text.width, height) { text.place(0, (height - text.height) / 2) }
}

/** For words in a place that cannot grow, such as the tabs: they follow the text size of the phone up to a limit. */
@Composable
fun LimitedText(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.1f)), content = content)
}

/** An icon that only decorates a text next to it has no [description]. */
@Composable
fun Icon(icon: DrawableResource, size: Dp = 24.dp, tint: Color = colors.textPrimary, description: String? = null, modifier: Modifier = Modifier) =
    Image(painterResource(icon), description, modifier.size(size), colorFilter = ColorFilter.tint(tint))

@Composable
fun Chevron() = Icon(Res.drawable.icon_alt_arrow_left_linear, 18.dp, colors.textSecondary)

@Composable
fun Divider(modifier: Modifier = Modifier, color: Color = colors.borderDefault) = Box(modifier.fillMaxWidth().height(1.dp).background(color))

/** A row or a card that can be pressed. */
fun Modifier.press(shape: Shape? = null, label: String? = null, enabled: Boolean = true, role: Role = Role.Button, onClick: () -> Unit): Modifier =
    (if (shape == null) this else clip(shape)).clickable(enabled, onClickLabel = label, role = role, onClick = onClick)

/** The body of a card. One that is [floating] lies over the page, so it keeps its shadow in the dark. */
@Composable
fun Modifier.card(shape: Shape = CardShape, color: Color = colors.surfaceCard, floating: Boolean = false): Modifier {
    val shadow = if (floating) LocalShadows.current.card else LocalShadows.current.resting
    return (if (shadow == null) this else dropShadow(shape, shadow)).clip(shape).background(color)
}

/** The ornament in the top left corner of a dark card or header. It keeps its size and never follows the direction of the text. */
@Composable
fun BoxScope.Ornament(drawing: DrawableResource, width: Dp, height: Dp) {
    val dark = colors === DarkColors
    Image(
        painterResource(drawing), null,
        Modifier.matchParentSize().wrapContentSize(AbsoluteAlignment.TopLeft, unbounded = true).size(width, height),
        alpha = if (dark) 0.45f else 0.5f,
        colorFilter = if (dark) ColorFilter.tint(Color(0xFFA4AAFF)) else null,
    )
}

@Composable
fun Dot(size: Dp, color: Color, modifier: Modifier = Modifier) = Box(modifier.size(size).background(color, PillShape), Alignment.Center) {}
