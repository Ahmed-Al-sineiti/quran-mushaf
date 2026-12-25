package app.quran.mushaf.features.ayah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.Tafsirs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.megabytes
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ProgressRing
import app.quran.mushaf.design.SectionTitle
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.choose_tafsir
import app.quran.mushaf.resources.download_name
import app.quran.mushaf.resources.download_stop
import app.quran.mushaf.resources.downloading_now
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_download_minimalistic_linear
import app.quran.mushaf.resources.megabytes
import app.quran.mushaf.resources.on_phone
import app.quran.mushaf.resources.reading_now
import app.quran.mushaf.resources.tafsirs_to_download

/** B6 */
@Composable
fun TafsirSheet(user: UserData, downloads: Downloads) {
    val overlays = overlays
    Sheet(str(Res.string.choose_tafsir)) {
        val (here, others) = Tafsirs.partition { downloads.isOnPhone(it.id) }
        SectionTitle(str(Res.string.on_phone), Modifier.padding(top = Space.s10))
        here.forEachIndexed { i, tafsir ->
            val on = tafsir.id == user.tafsir
            TafsirRow(tafsir.name, if (on) str(Res.string.reading_now) else tafsir.author, i == here.lastIndex, { user.tafsir = tafsir.id; overlays.close() }) {
                if (on) Icon(Res.drawable.icon_check_circle_bold, 26.dp)
            }
        }
        if (others.isNotEmpty()) SectionTitle(str(Res.string.tafsirs_to_download), Modifier.padding(top = Space.s10))
        others.forEachIndexed { i, tafsir ->
            val progress = downloads.progress(tafsir.id)
            val note = if (progress != null) str(Res.string.downloading_now, (progress * 100).toInt().arabic()) else str(Res.string.megabytes, tafsir.megabytes.arabic())
            TafsirRow(tafsir.name, note, i == others.lastIndex, { downloads.start(tafsir.id) }) {
                if (progress != null) ProgressRing(progress, str(Res.string.download_stop)) { downloads.stop(tafsir.id) }
                else IconButton(Res.drawable.icon_download_minimalistic_linear, str(Res.string.download_name, tafsir.name), { downloads.start(tafsir.id) }, style = IconButtonStyle.Secondary, size = Size.s44)
            }
        }
    }
}

@Composable
private fun TafsirRow(name: String, note: String, last: Boolean, onClick: () -> Unit, end: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = 66.dp), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Label(name, type.titleM)
            Label(note, type.captionM, colors.textSecondary)
        }
        Box(Modifier.widthIn(min = Size.s44), Alignment.Center) { end() }
    }
    if (!last) Divider()
}
