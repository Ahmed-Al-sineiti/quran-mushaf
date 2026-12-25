package app.quran.mushaf.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.icon_close_linear

/** Progress Ring in Figma: a download that can be stopped. */
@Composable
fun ProgressRing(progress: Float, description: String, onStop: () -> Unit) {
    val track = colors.surfaceTrack
    val fill = colors.actionAccent
    Box(Modifier.size(46.dp).press(PillShape, onClick = onStop), Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
            val inset = Offset(1.5.dp.toPx(), 1.5.dp.toPx())
            val area = GeometrySize(size.width - 2 * inset.x, size.height - 2 * inset.y)
            drawArc(track, 0f, 360f, false, inset, area, style = stroke)
            drawArc(fill, -90f, 360f * progress, false, inset, area, style = stroke)
        }
        Icon(Res.drawable.icon_close_linear, 18.dp, description = description)
    }
}

/** A column of values that turns, as in the reminder and the repeated range. */
@Composable
fun Wheel(values: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val state = rememberLazyListState(selected)
    val row = 46.dp
    val center by remember(values) {
        derivedStateOf {
            val info = state.layoutInfo
            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { kotlin.math.abs(it.offset + it.size / 2 - middle) }?.index ?: selected
        }
    }
    val report by rememberUpdatedState(onSelect)
    LaunchedEffect(values) {
        if (selected in values.indices && state.firstVisibleItemIndex != selected) state.scrollToItem(selected)
        snapshotFlow { center to state.isScrollInProgress }.collect { (index, moving) -> if (!moving && index in values.indices) report(index) }
    }
    LazyColumn(modifier.fillMaxWidth().height(row * 3), state, PaddingValues(vertical = row), flingBehavior = rememberSnapFlingBehavior(state)) {
        items(values.size) { i ->
            val on = i == center
            Box(Modifier.fillMaxWidth().height(row), Alignment.Center) {
                Label(values[i], if (on) type.displayM else type.bodyXl, if (on) colors.textPrimary else colors.textSecondary, align = TextAlign.Center, maxLines = 1)
            }
        }
    }
}
