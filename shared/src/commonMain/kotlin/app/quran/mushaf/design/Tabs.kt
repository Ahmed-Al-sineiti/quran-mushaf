package app.quran.mushaf.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

private val Outer = RoundedCornerShape(26.dp)
private val Inner = RoundedCornerShape(22.dp)

/** Tabs in Figma. [raised] is the quieter kind: the open tab is a white card. */
@Composable
fun Tabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, raised: Boolean = false) {
    val c = colors
    Row(
        modifier.fillMaxWidth().background(if (raised) c.surfaceMuted else c.surfaceSoft, Outer).padding(Space.s4).selectableGroup(),
        Arrangement.spacedBy(Space.s4),
    ) {
        options.forEachIndexed { i, option ->
            val on = i == selected
            Box(
                Modifier.weight(1f).clip(Inner)
                    .background(if (!on) Color.Transparent else if (raised) c.surfaceRaised else c.actionPrimary)
                    .selectable(on, role = Role.Tab) { onSelect(i) }
                    .heightIn(min = Size.s44),
                Alignment.Center,
            ) {
                val style = if (raised) (if (on) type.titleS else type.bodyM) else if (on) type.titleXs else type.labelS
                Label(option, style, if (raised) (if (on) c.textPrimary else c.textSecondary) else if (on) c.textOnPrimary else c.textPrimary, maxLines = 1)
            }
        }
    }
}
