package app.quran.mushaf.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Juz
import app.quran.mushaf.data.Opening
import app.quran.mushaf.data.Surah
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.index_rosette
import app.quran.mushaf.resources.the_page

/** Index Row in Figma. A row that leads to a choice ends with an arrow. */
@Composable
private fun IndexRow(number: Int, page: Int, note: String, arrow: Boolean, onClick: () -> Unit, title: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = 84.dp), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
        Box(Modifier.size(40.dp), Alignment.Center) {
            Icon(Res.drawable.index_rosette, 40.dp, colors.textDimmed.copy(alpha = 0.6f))
            LimitedText { Label(number.arabic(), type.captionM) }
        }
        Column(Modifier.weight(1f)) {
            title()
            Label(note, type.mushafS, colors.textSecondary, maxLines = 1)
        }
        Column(Modifier.widthIn(min = 46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Label(str(Res.string.the_page), type.mushafXs, colors.textSecondary)
            Label(page.arabic(), type.mushafXxl)
        }
        if (arrow) Chevron()
    }
    Divider()
}

@Composable
fun SurahRow(surah: Surah, arrow: Boolean = false, onClick: () -> Unit) =
    IndexRow(surah.number, surah.page, surah.about("، "), arrow, onClick) { SurahName(surah.number, 28.sp, modifier = Modifier.padding(bottom = Space.s4), inRow = true) }

/** [opening] is the first words of the juz. */
@Composable
fun JuzRow(juz: Juz, opening: Opening, arrow: Boolean = false, onClick: () -> Unit) =
    IndexRow(juz.number, juz.page, Ayah(juz.surah, juz.ayah).place(), arrow, onClick) { CutAyah(opening.text, false, opening.goesOn) }
