package app.quran.mushaf.features.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.LimitedText
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.place
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.copy
import app.quran.mushaf.resources.deselect
import app.quran.mushaf.resources.icon_bookmark_bold
import app.quran.mushaf.resources.icon_bookmark_linear
import app.quran.mushaf.resources.icon_close_linear
import app.quran.mushaf.resources.icon_copy_linear
import app.quran.mushaf.resources.icon_document_text_linear
import app.quran.mushaf.resources.icon_layers_linear
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.icon_share_linear
import app.quran.mushaf.resources.listening
import app.quran.mushaf.resources.mark
import app.quran.mushaf.resources.share
import app.quran.mushaf.resources.tab_qiraat
import app.quran.mushaf.resources.tafsir
import org.jetbrains.compose.resources.DrawableResource

/** Ayah Actions in Figma: what can be done with the ayah that was touched. */
@Composable
fun AyahPanel(
    ayah: Ayah,
    marked: Boolean,
    modifier: Modifier,
    onClose: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onListen: () -> Unit,
    onTafsir: () -> Unit,
    onQiraat: () -> Unit,
    onMark: () -> Unit,
) {
    Column(modifier.fillMaxWidth().card(RoundedCornerShape(Radius.r32), floating = true).padding(start = Space.s14, end = Space.s14, top = Space.s10, bottom = Space.s14)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(ayah.place(), type.titleM, modifier = Modifier.weight(1f), maxLines = 1)
            IconButton(Res.drawable.icon_copy_linear, str(Res.string.copy), onCopy, style = IconButtonStyle.Ghost, size = Size.s44)
            IconButton(Res.drawable.icon_share_linear, str(Res.string.share), onShare, style = IconButtonStyle.Ghost, size = Size.s44)
            IconButton(Res.drawable.icon_close_linear, str(Res.string.deselect), onClose, style = IconButtonStyle.Ghost, size = Size.s44)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s8)) {
            Action(Res.drawable.icon_play_bold, str(Res.string.listening), Modifier.weight(1f), main = true, onClick = onListen)
            Action(Res.drawable.icon_document_text_linear, str(Res.string.tafsir), Modifier.weight(1f), onClick = onTafsir)
            Action(Res.drawable.icon_layers_linear, str(Res.string.tab_qiraat), Modifier.weight(1f), onClick = onQiraat)
            Action(if (marked) Res.drawable.icon_bookmark_bold else Res.drawable.icon_bookmark_linear, str(Res.string.mark), Modifier.weight(1f), onClick = onMark)
        }
    }
}

@Composable
private fun Action(icon: DrawableResource, label: String, modifier: Modifier, main: Boolean = false, onClick: () -> Unit) {
    val color = if (main) colors.textOnPrimary else colors.textPrimary
    Column(
        modifier.press(RoundedCornerShape(Radius.r20), onClick = onClick).background(if (main) colors.actionPrimary else colors.surfaceSoft).heightIn(min = 68.dp),
        Arrangement.spacedBy(Space.s4, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        Icon(icon, tint = color)
        LimitedText { Label(label, type.captionM, color, maxLines = 1) }
    }
}
