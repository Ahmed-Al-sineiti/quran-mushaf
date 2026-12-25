package app.quran.mushaf.features.start

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.InfoRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.backup_found
import app.quran.mushaf.resources.backup_page
import app.quran.mushaf.resources.backup_restore
import app.quran.mushaf.resources.backup_when
import app.quran.mushaf.resources.bookmarks
import app.quran.mushaf.resources.count_marks
import app.quran.mushaf.resources.count_plans
import app.quran.mushaf.resources.hifz_plans
import app.quran.mushaf.resources.last_page
import app.quran.mushaf.resources.riwayah

/** B2. The numbers are the example of the design until ticket 804. */
@Composable
fun BackupSheet(onRestore: () -> Unit) = Sheet(str(Res.string.backup_found), footer = { Button(str(Res.string.backup_restore), onRestore, Modifier.fillMaxWidth()) }) {
    Label(str(Res.string.backup_when), type.bodyM, colors.textSecondary)
    InfoRow(str(Res.string.riwayah), Riwayah.Hafs.fullName)
    InfoRow(str(Res.string.last_page), str(Res.string.backup_page), valueStyle = type.mushafL)
    InfoRow(str(Res.string.hifz_plans), count(Res.string.count_plans, 2))
    InfoRow(str(Res.string.bookmarks), count(Res.string.count_marks, 6), last = true)
}
