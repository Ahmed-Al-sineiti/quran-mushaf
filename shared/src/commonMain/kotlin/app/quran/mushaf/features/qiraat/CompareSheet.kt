package app.quran.mushaf.features.qiraat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Difference
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.between
import app.quran.mushaf.data.differences
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Chevron
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tag
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.press
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.all_riwayat
import app.quran.mushaf.resources.compare_ayah_note
import app.quran.mushaf.resources.compare_ayah_with
import app.quran.mushaf.resources.compare_page_note
import app.quran.mushaf.resources.compare_with
import app.quran.mushaf.resources.count_words
import app.quran.mushaf.resources.no_difference
import app.quran.mushaf.resources.sound_differs

private val Known = listOf(Riwayah.Warsh, Riwayah.Qalun, Riwayah.DuriAmr, Riwayah.Hisham, Riwayah.Layth, Riwayah.Shubah, Riwayah.Hafs)

/** B7. Compares one [ayah], or the open page when it is null. [ayat] are those to count differences in. */
@Composable
fun CompareSheet(user: UserData, ayah: Ayah?, ayat: List<Ayah>, onAll: () -> Unit, onChoose: (Riwayah) -> Unit) {
    val mine = user.riwayah
    val title = if (ayah != null) str(Res.string.compare_ayah_with, ayah.number.arabic()) else str(Res.string.compare_with, mine.short)
    Sheet(title) {
        val note = if (ayah != null) str(Res.string.compare_ayah_note, mine.short)
        else str(Res.string.compare_page_note, surahAt(user.page).name, user.page.arabic())
        Label(note, type.bodyM, colors.textSecondary, Modifier.padding(bottom = Space.s6))
        val found = ayat.distinct().flatMap(::differences)
        Known.filter { it != mine }.take(5).forEachIndexed { i, riwayah ->
            Row(Modifier.fillMaxWidth().press { onChoose(riwayah) }.heightIn(min = Size.s72), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
                Label(riwayah.fullName, type.titleM, modifier = Modifier.weight(1f))
                // Without the table of differences for this place, nothing is claimed about it.
                if (found.isNotEmpty()) DifferenceTag(found.filter { it.between(mine, riwayah) })
                Chevron()
            }
            if (i < 4) Divider()
        }
        Button(str(Res.string.all_riwayat), onAll, Modifier.padding(top = Space.s8).fillMaxWidth().heightIn(min = 52.dp), ButtonStyle.Soft, ButtonSize.M)
    }
}

@Composable
private fun DifferenceTag(found: List<Difference>) {
    val words = found.count { it.inWriting }
    when {
        words > 0 -> Tag(count(Res.string.count_words, words), colors.actionHighlight, colors.textOnHighlight)
        found.isNotEmpty() -> Tag(str(Res.string.sound_differs), colors.surfaceSoft, colors.textSecondary)
        else -> Tag(str(Res.string.no_difference), colors.surfaceSoft, colors.textSecondary)
    }
}
