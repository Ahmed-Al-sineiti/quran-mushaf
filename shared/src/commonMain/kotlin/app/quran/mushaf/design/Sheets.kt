package app.quran.mushaf.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.back
import app.quran.mushaf.resources.close
import app.quran.mushaf.resources.icon_arrow_right_linear
import app.quran.mushaf.resources.icon_close_linear
import kotlinx.coroutines.delay

/** The bottom sheets and the short message over a screen. Any screen opens its own; back closes the last one. */
@Stable
class Overlays {
    internal class Sheet(val content: @Composable () -> Unit)
    internal class Message(val text: String, val action: String?, val onAction: () -> Unit)

    internal val sheets = mutableStateListOf<Sheet>()
    internal var message by mutableStateOf<Message?>(null)
    val hasSheet: Boolean get() = sheets.isNotEmpty()

    fun open(sheet: @Composable () -> Unit) {
        message = null
        sheets += Sheet(sheet)
    }
    /** What the back button closes before the last sheet: a card that is open inside it. */
    var inner: (() -> Unit)? = null

    fun close() { sheets.removeLastOrNull() }
    fun back() = inner?.invoke() ?: close()
    fun closeAll() = sheets.clear()
    fun say(text: String, action: String? = null, onAction: () -> Unit = {}) { message = Message(text, action, onAction) }
    fun hush() { message = null }
}

val LocalOverlays = compositionLocalOf<Overlays> { error("No overlays here") }
val overlays: Overlays @Composable get() = LocalOverlays.current

/** Draws what [Overlays] holds, over the whole app. */
@Composable
fun OverlayHost(state: Overlays) {
    Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
        state.sheets.forEach { sheet ->
            key(sheet) {
                Box(Modifier.fillMaxSize().background(colors.surfaceScrim).clickable(remember { MutableInteractionSource() }, null, onClickLabel = str(Res.string.close)) { state.close() })
                sheet.content()
            }
        }
        state.message?.let { message ->
            LaunchedEffect(message) {
                delay(3500)
                if (state.message == message) state.message = null
            }
            // On the line of the two buttons under the page.
            Box(Modifier.floating().padding(bottom = 84.dp).heightIn(min = Size.s56), Alignment.Center) {
                Toast(message.text, message.action) {
                    state.message = null
                    message.onAction()
                }
            }
        }
    }
}

/** Toast in Figma. */
@Composable
private fun Toast(text: String, action: String?, onAction: () -> Unit) {
    Row(
        Modifier.card(RoundedCornerShape(Radius.r24), colors.surfaceToast, floating = true).heightIn(min = Size.s48).padding(start = Space.s18, end = if (action == null) Space.s18 else Space.s8, top = Space.s6, bottom = Space.s6),
        Arrangement.spacedBy(Space.s16),
        Alignment.CenterVertically,
    ) {
        Label(text, type.bodyS, colors.surfaceWhite)
        if (action != null) Box(Modifier.press(PillShape, onClick = onAction).heightIn(min = Size.s44).padding(horizontal = Space.s10), Alignment.Center) { Label(action, type.titleXs, colors.textGold) }
    }
}

private val SheetShape = RoundedCornerShape(topStart = Radius.r32, topEnd = Radius.r32)

/** Bottom sheet in Figma: handle, header, content that scrolls when it is long, and a [footer] that does not. A [header] takes the place of the usual one.
 * A very long content is a [list], which draws only what is on the screen. What is [over] the sheet lies at its bottom, on the footer. */
@Composable
fun Sheet(
    title: String,
    subtitle: String? = null,
    isStep: Boolean = false,
    onClose: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    list: (LazyListScope.() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    over: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val overlays = overlays
    val close = onClose ?: overlays::close
    val entry = remember { Animatable(1f) }
    var dragged by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { entry.animateTo(0f, tween(220)) }
    Box(
        Modifier
            .topInset()
            .padding(top = Space.s48)
            .widthIn(max = MaxWidth)
            .fillMaxWidth()
            .graphicsLayer { translationY = size.height * entry.value + dragged }
            .clip(SheetShape)
            .background(colors.surfaceSheet)
            .pointerInput(Unit) {} // a press on the sheet must not reach what is under it
            .bottomInset(),
        Alignment.BottomCenter,
    ) {
        Column(Modifier.padding(horizontal = Space.s20).padding(top = Space.s10, bottom = Space.s20)) {
            val drag = rememberDraggableState { dragged = (dragged + it).coerceAtLeast(0f) }
            Column(Modifier.draggable(drag, Orientation.Vertical, onDragStopped = { velocity -> if (dragged > 240f || velocity > 1500f) close() else dragged = 0f })) {
                Box(Modifier.align(Alignment.CenterHorizontally).size(40.dp, 4.dp).background(colors.surfaceTrack, PillShape))
                if (header != null) Box(Modifier.padding(top = Space.s10)) { header() }
                else Row(Modifier.fillMaxWidth().padding(top = Space.s10), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
                    if (isStep) IconButton(Res.drawable.icon_arrow_right_linear, str(Res.string.back), close, style = IconButtonStyle.Soft, size = Size.s44)
                    Column(Modifier.weight(1f)) {
                        Label(title, type.headingM, modifier = Modifier.semantics { heading() })
                        if (subtitle != null) Label(subtitle, type.captionM, colors.textSecondary)
                    }
                    if (!isStep) IconButton(Res.drawable.icon_close_linear, str(Res.string.close), close, style = IconButtonStyle.Soft, size = Size.s44)
                }
            }
            if (list != null) LazyColumn(Modifier.weight(1f, fill = false).heightIn(min = 440.dp), listState, PaddingValues(top = Space.s6), content = list)
            else Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = Space.s6), content = content)
            if (footer != null) Box(Modifier.fillMaxWidth().padding(top = Space.s14)) { footer() }
        }
        over()
    }
}

/** B4. Asks before something is deleted. */
@Composable
fun ConfirmSheet(title: String, text: String, confirm: String, cancel: String, onConfirm: () -> Unit) {
    val overlays = overlays
    Sheet(title) {
        Label(text, type.bodyL, colors.textSecondary, Modifier.padding(bottom = Space.s20))
        Button(confirm, { overlays.close(); onConfirm() }, Modifier.fillMaxWidth(), ButtonStyle.Danger)
        Button(cancel, overlays::close, Modifier.padding(top = Space.s10).fillMaxWidth(), ButtonStyle.Secondary)
    }
}
