package app.quran.mushaf.features.qiraat

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Difference
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.Word
import app.quran.mushaf.data.reading
import app.quran.mushaf.data.wordOf
import app.quran.mushaf.design.Dot
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.mushaf.PageMarks
import app.quran.mushaf.mushaf.PagePlaces
import app.quran.mushaf.mushaf.PageView
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.card_bigger
import app.quran.mushaf.resources.card_smaller
import app.quran.mushaf.resources.difference_next
import app.quran.mushaf.resources.difference_previous
import app.quran.mushaf.resources.icon_alt_arrow_left_linear
import app.quran.mushaf.resources.icon_alt_arrow_right_linear
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.listen_to
import app.quran.mushaf.resources.sound_differs
import app.quran.mushaf.resources.sound_later
import app.quran.mushaf.resources.step_of
import app.quran.mushaf.resources.word_differs
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The page keeps the shape of the design, 369 by 570, whatever covers it. */
private const val PAGE_SHAPE = 570f / 369f
private val BeforePage = Space.s12
private val AfterPage = Space.s8
private val TopFade = 76.dp
private val BottomFade = 56.dp
private val FadeRamp = 56.dp
private val SmallCard = 72.dp

/** The card under the page, between open and small. Only the layout and drawing phases read [part], so a drag composes nothing again. */
@Stable
internal class CardFold(small: Boolean, private val scope: CoroutineScope) {
    /** 0 when open and 1 when small. */
    var part by mutableFloatStateOf(if (small) 1f else 0f)
        private set
    var small = small
        private set
    private var height by mutableIntStateOf(0)
    private var travel by mutableIntStateOf(0)
    private var moving: Job? = null

    /** How far down the card has gone, and how much of the page it covers. */
    val down: Float get() = travel * part
    val covered: Float get() = height - down

    fun measured(height: Int, small: Int) {
        this.height = height
        travel = (height - small).coerceAtLeast(0)
    }

    fun drag(by: Float) {
        moving?.cancel()
        if (travel > 0) part = (part + by / travel).coerceIn(0f, 1f)
    }

    fun release(velocity: Float, quick: Float) = moveTo(if (abs(velocity) > quick) velocity > 0 else part > 0.5f, velocity)

    fun moveTo(small: Boolean, velocity: Float = 0f) {
        this.small = small
        moving?.cancel()
        moving = scope.launch {
            animate(part, if (small) 1f else 0f, velocity / travel.coerceAtLeast(1), spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = 0.001f)) { value, _ -> part = value.coerceIn(0f, 1f) }
        }
    }
}

@Composable
internal fun rememberCardFold(): CardFold {
    val scope = rememberCoroutineScope()
    return rememberSaveable(saver = Saver({ it.small }, { CardFold(it, scope) })) { CardFold(false, scope) }
}

private fun Density.pageScroll(scroll: ScrollState, covered: Float) =
    PageScroll(scroll.viewportSize - covered, scroll.maxValue.toFloat(), TopFade.toPx(), BottomFade.toPx(), FadeRamp.toPx())

/** Moves the page until the word is in its clear part. */
internal suspend fun ScrollState.show(word: (Word) -> Boolean, places: PagePlaces?, covered: Float, density: Density) {
    val area = places?.of(word) ?: return
    val start = with(density) { BeforePage.toPx() } - places.top
    animateScrollTo(density.pageScroll(this, covered).toShow(area.top + start, area.bottom + start, value.toFloat()).roundToInt())
}

/** The page under the tabs, as wide as the screen. It scrolls by what [covered] hides of it and no further. */
@Composable
internal fun ComparisonPage(page: MushafPage, marks: PageMarks, scroll: ScrollState, places: PagePlaces?, onPlaced: (PagePlaces) -> Unit, covered: () -> Float, onWord: (Word) -> Unit) = Box(
    Modifier
        .fillMaxSize()
        .clipToBounds()
        .drawWithCache {
            // Whole pixels, or a thin line shows where a strip meets the rest.
            val topHeight = TopFade.roundToPx().toFloat()
            val bottomHeight = BottomFade.roundToPx().toFloat()
            val top = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), 0f, topHeight)
            val bottom = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), 0f, bottomHeight)
            val layer = Paint()
            onDrawWithContent {
                val now = scroll.value.toFloat()
                val hidden = covered().roundToInt().toFloat()
                val fades = pageScroll(scroll, hidden)
                val above = fades.topFade(now)
                val below = fades.bottomFade(now)
                val from = if (above > 0f) topHeight else 0f
                val to = if (below > 0f) (size.height - hidden - bottomHeight).coerceAtLeast(from) else size.height
                clipRect(top = from, bottom = to) { this@onDrawWithContent.drawContent() }
                // The fade takes away from the words themselves, so what is behind them shows as it is. Only the two
                // strips need a layer of their own, which is much lighter than one for the whole page.
                fun strip(start: Float, end: Float, fade: Brush, fadeStart: Float, strength: Float) = clipRect(top = start, bottom = end) {
                    drawContext.canvas.saveLayer(Rect(0f, start, size.width, end), layer)
                    this@onDrawWithContent.drawContent()
                    translate(top = fadeStart) { drawRect(fade, size = GeometrySize(size.width, end - fadeStart), alpha = strength, blendMode = BlendMode.DstOut) }
                    drawContext.canvas.restore()
                }
                if (above > 0f) strip(0f, topHeight, top, 0f, above)
                // Below the round corners of the card nothing shows.
                if (below > 0f) strip(to, (size.height - hidden + Radius.r32.toPx()).coerceIn(to, size.height), bottom, size.height - hidden - bottomHeight, below)
            }
        }
        .verticalScroll(scroll, overscrollEffect = null),
) {
    PageView(
        page, marks,
        Modifier.layout { measurable, constraints ->
            val width = minOf(constraints.maxWidth, MaxWidth.roundToPx()) - 2 * Space.s12.roundToPx()
            val placeable = measurable.measure(Constraints.fixed(width, (width * PAGE_SHAPE).roundToInt()))
            val first = places?.top ?: 0f
            val last = places?.bottom ?: placeable.height.toFloat()
            layout(constraints.maxWidth, (BeforePage.toPx() + last - first + AfterPage.toPx() + covered()).roundToInt()) {
                placeable.place((constraints.maxWidth - width) / 2, (BeforePage.toPx() - first).roundToInt())
            }
        },
        onAnyWord = onWord, onPlaced = onPlaced,
    )
}

/** The difference the reader stands at. Open it says everything, and small it leaves the two arrows and the two words. */
@Composable
internal fun StepCard(difference: Difference, step: Int, count: Int, base: Riwayah, other: Riwayah, text: MushafText?, fold: CardFold, modifier: Modifier, onStep: (Int) -> Unit) {
    val density = LocalDensity.current
    val inset = WindowInsets.safeDrawing.getBottom(density)
    val header = with(density) { HeaderHeight.toDp() }.coerceAtLeast(46.dp)
    val folded by remember(fold) { derivedStateOf { fold.part > 0.5f } }
    val bigger = str(Res.string.card_bigger)
    val smaller = str(Res.string.card_smaller)
    val shape = RoundedCornerShape(topStart = Radius.r32, topEnd = Radius.r32)
    Box(
        modifier.widthIn(max = MaxWidth).fillMaxWidth()
            .onSizeChanged { fold.measured(it.height, with(density) { SmallCard.roundToPx() } + inset) }
            .graphicsLayer { translationY = fold.down }
            .card(shape, colors.surfaceSheet, floating = true)
            .draggable(rememberDraggableState(fold::drag), Orientation.Vertical, onDragStopped = { fold.release(it, with(density) { 400.dp.toPx() }) }),
    ) {
        Row(
            Modifier.bottomInset().padding(start = Space.s16, end = Space.s16, top = HeaderTop + header + Space.s12, bottom = Space.s24).graphicsLayer { alpha = 1f - fold.part }.silent(folded),
            Arrangement.spacedBy(Space.s10),
        ) {
            WordPanel(difference, base, text, Modifier.weight(1f), colors.surfaceHero, colors.textOnHero, IconButtonStyle.White)
            WordPanel(difference, other, text, Modifier.weight(1f), colors.actionHighlightSolid, colors.textOnGold, IconButtonStyle.Ink)
        }
        if (folded) Box(Modifier.matchParentSize().press(shape) { fold.moveTo(false) }.semantics { contentDescription = bigger })
        Row(Modifier.fillMaxWidth().padding(start = Space.s16, end = Space.s16, top = HeaderTop).height(header).graphicsLayer { translationY = -(Space.s6 + (header - Size.s44) / 2).toPx() * fold.part }, Arrangement.spacedBy(Space.s10), Alignment.CenterVertically) {
            IconButton(Res.drawable.icon_alt_arrow_right_linear, str(Res.string.difference_previous), { onStep((step - 1).mod(count)) }, style = IconButtonStyle.Secondary, size = Size.s44)
            Box(Modifier.weight(1f), Alignment.Center) {
                Column(Modifier.graphicsLayer { alpha = (1f - 2 * fold.part).coerceAtLeast(0f) }.silent(folded), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s8), verticalAlignment = Alignment.CenterVertically) {
                        Dot(9.dp, if (difference.inWriting) colors.actionQiraah else colors.textPronunciation)
                        Label(if (difference.inWriting) str(Res.string.word_differs) else str(Res.string.sound_differs), type.titleM)
                    }
                    Label(str(Res.string.step_of, (step + 1).arabic(), count.arabic()), type.captionM, colors.textSecondary)
                }
                Row(Modifier.graphicsLayer { alpha = (2 * fold.part - 1f).coerceAtLeast(0f) }.silent(!folded), Arrangement.spacedBy(Space.s8)) {
                    SmallWord(difference, base, text, Modifier.weight(1f), colors.surfaceHero, colors.textOnHero)
                    SmallWord(difference, other, text, Modifier.weight(1f), colors.actionHighlightSolid, colors.textOnGold)
                }
            }
            IconButton(Res.drawable.icon_alt_arrow_left_linear, str(Res.string.difference_next), { onStep((step + 1).mod(count)) }, style = IconButtonStyle.Secondary, size = Size.s44)
        }
        Box(Modifier.align(Alignment.TopCenter).then(if (folded) Modifier else Modifier.press(PillShape) { fold.moveTo(true) }.semantics { contentDescription = smaller }).size(120.dp, HeaderTop), Alignment.TopCenter) {
            Box(Modifier.padding(top = Space.s10).size(40.dp, 4.dp).background(colors.surfaceTrack, PillShape))
        }
    }
}

private val HeaderTop = Space.s24
/** The two lines of the header, so it grows with the size of the text. */
private val HeaderHeight = 46.sp

/** A screen reader does not meet what the card hides. */
private fun Modifier.silent(hidden: Boolean) = if (hidden) clearAndSetSemantics {} else this

/** The word as the riwayah writes it. Only the text of Hafs is in the app, so another one says how it reads. */
private fun Difference.wordIn(riwayah: Riwayah, text: MushafText?): String? = if (riwayah == Riwayah.Hafs) text?.verse(ayah)?.text?.wordOf(this) else null

@Composable
private fun SmallWord(difference: Difference, riwayah: Riwayah, text: MushafText?, modifier: Modifier, fill: Color, color: Color) =
    Box(modifier.height(Size.s44).background(fill, RoundedCornerShape(Radius.r16)).padding(horizontal = Space.s8), Alignment.Center) {
        val word = difference.wordIn(riwayah, text)
        if (word != null) QuranText(word, 20.sp, color, maxLines = 1) else Label(difference.reading(riwayah).name, type.titleXs, color, align = TextAlign.Center, maxLines = 2)
    }

@Composable
private fun WordPanel(difference: Difference, riwayah: Riwayah, text: MushafText?, modifier: Modifier, fill: Color, color: Color, button: IconButtonStyle) = Column(
    modifier.background(fill, RoundedCornerShape(Radius.r20)).padding(horizontal = Space.s14, vertical = Space.s10), horizontalAlignment = Alignment.CenterHorizontally,
) {
    val overlays = overlays
    val later = str(Res.string.sound_later)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Label(riwayah.short, type.titleXs, color, Modifier.weight(1f))
        IconButton(Res.drawable.icon_play_bold, str(Res.string.listen_to, riwayah.fullName), { overlays.say(later) }, style = button, size = 36.dp, iconSize = 18.dp)
    }
    Box(Modifier.heightIn(min = 58.dp), Alignment.Center) {
        val word = difference.wordIn(riwayah, text)
        if (word != null) QuranText(word, 28.sp, color) else Label(difference.reading(riwayah).name, type.titleM, color, align = TextAlign.Center, maxLines = 2)
    }
}
