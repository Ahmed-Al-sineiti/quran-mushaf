package app.quran.mushaf.features.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.Reader
import app.quran.mushaf.data.Readers
import app.quran.mushaf.data.Reciters
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.Tafsirs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.megabytes
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.CardSection
import app.quran.mushaf.design.ConfirmSheet
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ProgressRing
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.SectionTitle
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.megabytes
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.delete_him
import app.quran.mushaf.resources.delete_it
import app.quran.mushaf.resources.delete_name
import app.quran.mushaf.resources.delete_recitation
import app.quran.mushaf.resources.delete_recitation_note
import app.quran.mushaf.resources.delete_riwayah
import app.quran.mushaf.resources.delete_riwayah_note
import app.quran.mushaf.resources.delete_tafsir
import app.quran.mushaf.resources.delete_tafsir_note
import app.quran.mushaf.resources.download_name
import app.quran.mushaf.resources.download_stop
import app.quran.mushaf.resources.downloading_now
import app.quran.mushaf.resources.downloads
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_download_minimalistic_linear
import app.quran.mushaf.resources.icon_trash_bin_minimalistic_linear
import app.quran.mushaf.resources.megabytes
import app.quran.mushaf.resources.of_basra
import app.quran.mushaf.resources.of_kufa
import app.quran.mushaf.resources.of_madinah
import app.quran.mushaf.resources.of_makkah
import app.quran.mushaf.resources.of_sham
import app.quran.mushaf.resources.on_phone
import app.quran.mushaf.resources.reciters
import app.quran.mushaf.resources.riwayat
import app.quran.mushaf.resources.tafsirs
import app.quran.mushaf.resources.tafsirs_available
import app.quran.mushaf.resources.undo

/** One thing that can be kept on the phone. */
private class Item(val id: String, val name: String, val note: String, val megabytes: String, val group: String, val fixed: Boolean = false)

/** A18 */
@Composable
fun DownloadsScreen(user: UserData, downloads: Downloads, onBack: () -> Unit) {
    val overlays = overlays
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val others = str(Res.string.tafsirs_available)
    val items = when (tab) {
        0 -> Reciters.map { Item(it.id, it.name, it.riwayah.fullName, it.megabytes.arabic(), reader(it.riwayah).title()) }
        // The one being read stays, and Hafs is a part of the app.
        1 -> Riwayah.entries.map { Item(it.name, it.fullName, "", it.megabytes().arabic(), reader(it).title(), it == user.riwayah || it == Riwayah.Hafs) }
        // The same here: al-Muyassar is a part of the app.
        else -> Tafsirs.map { Item(it.id, it.name, it.author, megabytes(it.bytes), others, it.inApp || it.id == user.tafsir) }
    }
    Screen({ AppHeader(str(Res.string.downloads), onBack = onBack) }, gap = Space.s14) {
        Tabs(listOf(str(Res.string.reciters), str(Res.string.riwayat), str(Res.string.tafsirs)), tab, { tab = it })
        val (here, available) = items.partition { downloads.isOnPhone(it.id) }
        if (here.isNotEmpty()) Group(str(Res.string.on_phone), here, downloads) { item -> overlays.open { DeleteSheet(item, tab) { downloads.delete(item.id); overlays.close() } } }
        available.groupBy { it.group }.forEach { (name, group) -> Group(name, group, downloads) {} }
    }
}

private fun reader(riwayah: Riwayah): Reader = Readers.first { riwayah in it.riwayat }

/** The name of a reader with the city he taught in. */
@Composable
private fun Reader.title(): String = if (this == Readers.last()) name else "$name " + when (city) {
    "المدينة" -> str(Res.string.of_madinah)
    "مكة" -> str(Res.string.of_makkah)
    "البصرة" -> str(Res.string.of_basra)
    "الشام" -> str(Res.string.of_sham)
    else -> str(Res.string.of_kufa)
}

@Composable
private fun Group(title: String, items: List<Item>, downloads: Downloads, onDelete: (Item) -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(Space.s14)) {
    SectionTitle(title)
    CardSection { items.forEachIndexed { i, item -> key(item.id) { ItemRow(item, downloads, onDelete); if (i < items.lastIndex) Divider() } } }
}

@Composable
private fun ItemRow(item: Item, downloads: Downloads, onDelete: (Item) -> Unit) = Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(vertical = Space.s8), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
    val progress = downloads.progress(item.id)
    Column(Modifier.weight(1f)) {
        Label(item.name, type.titleM)
        val size = if (progress != null) str(Res.string.downloading_now, (progress * 100).toInt().arabic()) else str(Res.string.megabytes, item.megabytes)
        Label(if (item.note.isEmpty()) size else item.note + " · " + size, type.bodyS, colors.textSecondary)
    }
    when {
        progress != null -> ProgressRing(progress, str(Res.string.download_stop)) { downloads.stop(item.id) }
        downloads.isOnPhone(item.id) -> {
            Icon(Res.drawable.icon_check_circle_bold, tint = colors.textSuccess)
            if (!item.fixed) IconButton(Res.drawable.icon_trash_bin_minimalistic_linear, str(Res.string.delete_name, item.name), { onDelete(item) }, style = IconButtonStyle.Soft, size = Size.s44, iconSize = 22.dp, tint = colors.textSecondary)
        }
        else -> IconButton(Res.drawable.icon_download_minimalistic_linear, str(Res.string.download_name, item.name), { downloads.start(item.id) }, style = IconButtonStyle.Soft, size = Size.s44)
    }
}

/** B22 */
@Composable
private fun DeleteSheet(item: Item, tab: Int, onDelete: () -> Unit) {
    val size = item.megabytes
    when (tab) {
        0 -> ConfirmSheet(str(Res.string.delete_recitation, item.name), str(Res.string.delete_recitation_note, size), str(Res.string.delete_it), str(Res.string.undo), onDelete)
        1 -> ConfirmSheet(str(Res.string.delete_riwayah, item.name), str(Res.string.delete_riwayah_note, size), str(Res.string.delete_it), str(Res.string.undo), onDelete)
        else -> ConfirmSheet(str(Res.string.delete_tafsir, item.name), str(Res.string.delete_tafsir_note, size), str(Res.string.delete_him), str(Res.string.undo), onDelete)
    }
}
