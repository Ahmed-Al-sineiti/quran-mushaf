package app.quran.mushaf.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Readers
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.all_riwayat

/** B3. The twenty riwayat, each reader with his two narrators. */
@Composable
fun RiwayatSheet(chosen: Riwayah?, onChoose: (Riwayah) -> Unit) {
    val overlays = overlays
    Sheet(str(Res.string.all_riwayat)) {
        Readers.forEachIndexed { i, reader ->
            Row(Modifier.heightIn(min = 58.dp), Arrangement.spacedBy(Space.s8), Alignment.CenterVertically) {
                Label(reader.name, type.titleM, modifier = Modifier.width(100.dp))
                reader.riwayat.forEach { riwayah ->
                    val style = if (riwayah == chosen) ButtonStyle.Primary else ButtonStyle.Secondary
                    Button(riwayah.short, { overlays.close(); onChoose(riwayah) }, Modifier.weight(1f).padding(vertical = Space.s6), style, ButtonSize.S, textStyle = if (riwayah == chosen) type.titleS else type.labelM)
                }
            }
            if (i < Readers.lastIndex) Divider()
        }
    }
}
