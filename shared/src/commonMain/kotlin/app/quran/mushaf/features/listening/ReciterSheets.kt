package app.quran.mushaf.features.listening

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.MUSHAF_PAGES
import app.quran.mushaf.data.Reciter
import app.quran.mushaf.data.Reciters
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.megabytes
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.ProgressRing
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.download_name
import app.quran.mushaf.resources.download_of
import app.quran.mushaf.resources.download_offline
import app.quran.mushaf.resources.download_stop
import app.quran.mushaf.resources.downloading_surah
import app.quran.mushaf.resources.downloading_whole
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_download_minimalistic_linear
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.megabytes
import app.quran.mushaf.resources.no_internet
import app.quran.mushaf.resources.not_saved
import app.quran.mushaf.resources.offline_note
import app.quran.mushaf.resources.on_device
import app.quran.mushaf.resources.on_device_surah
import app.quran.mushaf.resources.only_surah
import app.quran.mushaf.resources.reciter
import app.quran.mushaf.resources.reciter_sample
import app.quran.mushaf.resources.reciter_sample_later
import app.quran.mushaf.resources.reciters_of
import app.quran.mushaf.resources.whole_mushaf
import app.quran.mushaf.resources.works_online

/** B12. The reciters of the riwayah being read, or of Hafs while the others have none here. */
@Composable
fun ReciterSheet(user: UserData, downloads: Downloads, onDownload: (Reciter) -> Unit) {
    val overlays = overlays
    val sample = str(Res.string.reciter_sample_later)
    val riwayah = if (Reciters.any { it.riwayah == user.riwayah }) user.riwayah else Riwayah.Hafs
    val shown = Reciters.filter { it.riwayah == riwayah }
    Sheet(str(Res.string.reciter), str(Res.string.reciters_of, riwayah.short), isStep = true) {
        shown.forEachIndexed { i, reciter ->
            Row(Modifier.fillMaxWidth().heightIn(min = Size.s72), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
                Box(Modifier.size(Size.s44).border(1.5.dp, colors.borderStrong, PillShape).press(PillShape) { overlays.say(sample) }, Alignment.Center) {
                    Icon(Res.drawable.icon_play_bold, 18.dp, description = str(Res.string.reciter_sample, reciter.name))
                }
                Column(Modifier.weight(1f).press { user.reciter = reciter.id; overlays.close() }.heightIn(min = Size.s72), Arrangement.Center) {
                    Label(reciter.name, if (reciter.id == user.reciter) type.titleM else type.bodyL)
                    Label(state(reciter, downloads), type.captionM, colors.textSecondary)
                }
                val running = downloads.progress(reciter.id) ?: downloads.progress(reciter.surahId)
                when {
                    running != null -> ProgressRing(running, str(Res.string.download_stop)) { downloads.stop(reciter.id); downloads.stop(reciter.surahId) }
                    reciter.id == user.reciter -> Box(Modifier.size(Size.s44), Alignment.Center) { Icon(Res.drawable.icon_check_circle_bold, 26.dp, colors.textBrand) }
                    !downloads.isOnPhone(reciter.id) -> IconButton(Res.drawable.icon_download_minimalistic_linear, str(Res.string.download_name, reciter.name), { onDownload(reciter) }, style = IconButtonStyle.Ghost, size = Size.s44)
                }
            }
            if (i < shown.lastIndex) Divider()
        }
    }
}

private val Reciter.surahId get() = "$id-surah"

@Composable
private fun state(reciter: Reciter, downloads: Downloads): String {
    val whole = downloads.progress(reciter.id)
    val surah = downloads.progress(reciter.surahId)
    return when {
        whole != null -> str(Res.string.downloading_whole, (whole * 100).toInt().arabic())
        surah != null -> str(Res.string.downloading_surah, (surah * 100).toInt().arabic())
        downloads.isOnPhone(reciter.id) -> str(Res.string.on_device)
        downloads.isOnPhone(reciter.surahId) -> str(Res.string.on_device_surah)
        else -> str(Res.string.works_online)
    }
}

/** B13 */
@Composable
fun DownloadChoiceSheet(reciter: Reciter, page: Int, downloads: Downloads) {
    val overlays = overlays
    val surah = surahAt(page)
    Sheet(str(Res.string.download_of, reciter.name.substringBeforeLast(' '))) {
        Label(str(Res.string.download_offline), type.bodyL, colors.textSecondary)
        Choice(str(Res.string.only_surah, surah.name), (reciter.megabytes * surah.pageCount / MUSHAF_PAGES).coerceAtLeast(1)) { overlays.close(); downloads.start(reciter.surahId) }
        Divider()
        Choice(str(Res.string.whole_mushaf), reciter.megabytes) { overlays.close(); downloads.start(reciter.id) }
    }
}

@Composable
private fun Choice(title: String, megabytes: Int, onClick: () -> Unit) = Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = Size.s76), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) {
        Label(title, type.titleM)
        Label(str(Res.string.megabytes, megabytes.arabic()), type.bodyS, colors.textSecondary)
    }
    Box(Modifier.size(Size.s48).background(colors.surfaceMuted, PillShape), Alignment.Center) { Icon(Res.drawable.icon_download_minimalistic_linear) }
}

/** B14 */
@Composable
fun OfflineSheet(user: UserData, downloads: Downloads, onChoose: (String) -> Unit) = Sheet(str(Res.string.no_internet)) {
    Label(str(Res.string.not_saved, Reciters.first { it.id == user.reciter }.name), type.bodyL, colors.textSecondary, Modifier.padding(bottom = Space.s8))
    Reciters.filter { downloads.isOnPhone(it.id) }.forEach { reciter ->
        Row(Modifier.fillMaxWidth().press { onChoose(reciter.id) }.heightIn(min = Size.s72), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
            Box(Modifier.size(Size.s48).background(colors.actionGold, PillShape), Alignment.Center) { Icon(Res.drawable.icon_play_bold, 22.dp, colors.textOnGold) }
            Label(reciter.name, type.titleM)
        }
        Divider()
    }
    Label(str(Res.string.offline_note), type.bodyS, colors.textSecondary, Modifier.padding(top = Space.s8))
}
