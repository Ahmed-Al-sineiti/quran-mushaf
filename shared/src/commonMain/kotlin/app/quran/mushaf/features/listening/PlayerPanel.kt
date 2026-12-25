package app.quran.mushaf.features.listening

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.audio.Recitation
import app.quran.mushaf.audio.Repeat
import app.quran.mushaf.data.Reciters
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_next
import app.quran.mushaf.resources.ayah_previous
import app.quran.mushaf.resources.ayah_riwayah
import app.quran.mushaf.resources.icon_close_linear
import app.quran.mushaf.resources.icon_pause_bold
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.icon_skip_next_bold
import app.quran.mushaf.resources.icon_skip_previous_bold
import app.quran.mushaf.resources.icon_tuning_2_linear
import app.quran.mushaf.resources.pause
import app.quran.mushaf.resources.play
import app.quran.mushaf.resources.range_round
import app.quran.mushaf.resources.recitation_end
import app.quran.mushaf.resources.recitation_settings
import app.quran.mushaf.resources.sheikh
import kotlin.math.roundToInt

private val Wave = listOf(6, 12, 6, 14, 13, 19, 15, 9, 7, 10, 20, 8, 18, 6, 8, 9, 19, 15, 15, 10, 7, 16, 10, 21)

/** Player in Figma. */
@Composable
fun PlayerPanel(recitation: Recitation, user: UserData, modifier: Modifier, onSettings: () -> Unit) {
    val ayah = recitation.ayah ?: return
    val reciter = Reciters.first { it.id == user.reciter }
    Column(modifier.fillMaxWidth().card(RoundedCornerShape(Radius.r32), floating = true).padding(start = Space.s14, end = Space.s14, top = Space.s12, bottom = Space.s14)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s12), verticalAlignment = Alignment.CenterVertically) {
            IconButton(if (recitation.playing) Res.drawable.icon_pause_bold else Res.drawable.icon_play_bold, if (recitation.playing) str(Res.string.pause) else str(Res.string.play), recitation::toggle, style = IconButtonStyle.Primary, size = Size.s56, iconSize = 26.dp)
            Column(Modifier.weight(1f)) {
                Label(str(Res.string.sheikh, reciter.name.substringAfterLast(' ')), type.titleM, maxLines = 1)
                val place = if (recitation.repeat == Repeat.Range) str(Res.string.range_round, recitation.from.arabic(), recitation.to.arabic(), recitation.round.arabic(), recitation.times.arabic())
                else str(Res.string.ayah_riwayah, ayah.number.arabic(), reciter.riwayah.short)
                Label(place, type.mushafXs, colors.textSecondary, maxLines = 1)
            }
            IconButton(Res.drawable.icon_tuning_2_linear, str(Res.string.recitation_settings), onSettings, style = IconButtonStyle.Soft)
            IconButton(Res.drawable.icon_close_linear, str(Res.string.recitation_end), recitation::stop, style = IconButtonStyle.Soft)
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Label(clock(recitation.elapsed), type.captionM, colors.textSecondary, Modifier.widthIn(min = 36.dp), maxLines = 1)
            IconButton(Res.drawable.icon_skip_next_bold, str(Res.string.ayah_previous), recitation::previous, style = IconButtonStyle.Ghost, size = Size.s44, iconSize = 20.dp)
            WaveBar(recitation, Modifier.weight(1f, fill = false))
            IconButton(Res.drawable.icon_skip_previous_bold, str(Res.string.ayah_next), recitation::next, style = IconButtonStyle.Ghost, size = Size.s44, iconSize = 20.dp)
            Label(clock(recitation.total), type.captionM, colors.textSecondary, Modifier.widthIn(min = 36.dp), TextAlign.End, maxLines = 1)
        }
    }
}

/** Redrawn alone while the recitation moves. Beside a long time it is shorter, with fewer bars. */
@Composable
private fun WaveBar(recitation: Recitation, modifier: Modifier) {
    val on = colors.actionAccent
    val off = colors.surfaceTrack
    Canvas(modifier.size(141.dp, 22.dp)) {
        val bars = Wave.take(((size.width + 3.dp.toPx()) / 6.dp.toPx()).roundToInt())
        val done = recitation.elapsed / recitation.total * bars.size
        bars.forEachIndexed { i, tall ->
            val height = tall.dp.toPx()
            val x = size.width - (i * 6 + 3).dp.toPx()
            drawRoundRect(if (i < done) on else off, Offset(x, (size.height - height) / 2), GeometrySize(3.dp.toPx(), height), CornerRadius(1.5.dp.toPx()))
        }
    }
}

/** A long surah takes hours. */
private fun clock(seconds: Float): String {
    val all = seconds.toInt()
    fun two(number: Int) = number.toString().padStart(2, '0')
    return (if (all < 3600) "${all / 60}:${two(all % 60)}" else "${all / 3600}:${two(all / 60 % 60)}:${two(all % 60)}").arabic()
}
