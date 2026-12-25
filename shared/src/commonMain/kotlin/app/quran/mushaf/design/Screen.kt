package app.quran.mushaf.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Room under a tab's content for the navigation bar that floats over it. */
val NavBarSpace = 104.dp

private val Sides = WindowInsetsSides.Horizontal + WindowInsetsSides.Top

/**
 * The frame of every full screen: background, the phone's own bars, a fixed [header] and content that scrolls.
 * [footer] stays at the bottom, above the keyboard.
 */
@Composable
fun Screen(
    header: @Composable () -> Unit,
    footer: (@Composable () -> Unit)? = null,
    bottom: Dp = Space.s24,
    gap: Dp = 0.dp,
    side: Dp = Space.s16,
    content: @Composable ColumnScope.() -> Unit,
) = ScreenFrame(header, footer, side) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = side).bottomInset().padding(top = Space.s12, bottom = bottom),
        Arrangement.spacedBy(gap),
        content = content,
    )
}

/** The same frame for long lists. */
@Composable
fun ListScreen(header: @Composable () -> Unit, bottom: Dp = Space.s24, first: Int = 0, content: LazyListScope.() -> Unit) = ScreenFrame(header, null, Space.s16) {
    val inset = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
    LazyColumn(
        Modifier.fillMaxSize(),
        rememberLazyListState(first),
        PaddingValues(start = Space.s20, end = Space.s20, top = Space.s8, bottom = bottom + inset),
        content = content,
    )
}

@Composable
private fun ScreenFrame(header: @Composable () -> Unit, footer: (@Composable () -> Unit)?, side: Dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(colors.background).windowInsetsPadding(WindowInsets.safeDrawing.only(Sides)), Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MaxWidth).fillMaxSize()) {
            Box(Modifier.padding(horizontal = Space.s16)) { header() }
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            if (footer != null) Box(Modifier.fillMaxWidth().bottomInset().padding(horizontal = side.coerceAtLeast(Space.s20)).padding(top = Space.s8, bottom = Space.s20)) { footer() }
        }
    }
}

/** Wide screens keep the reading width of a phone. */
val MaxWidth = 560.dp

@Composable
fun Modifier.bottomInset(): Modifier = windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))

@Composable
fun Modifier.topInset(): Modifier = windowInsetsPadding(WindowInsets.safeDrawing.only(Sides))
