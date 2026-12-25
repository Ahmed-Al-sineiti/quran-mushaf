package app.quran.mushaf.features.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.Verse
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.place
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.image
import app.quran.mushaf.resources.image_later
import app.quran.mushaf.resources.mushaf_name
import app.quran.mushaf.resources.save_image
import app.quran.mushaf.resources.share_ayah
import app.quran.mushaf.resources.share_do
import app.quran.mushaf.resources.sky
import app.quran.mushaf.resources.surah_riwayah
import app.quran.mushaf.resources.text
import org.jetbrains.compose.resources.painterResource

/** B9. The picture waits for the font of the mushaf, so only the text can leave the app now. */
@Composable
fun ShareSheet(verse: Verse, riwayah: Riwayah, onShare: (String) -> Unit) {
    var asText by rememberSaveable { mutableStateOf(false) }
    val overlays = overlays
    val place = str(Res.string.surah_riwayah, surah(verse.ayah.surah).name, riwayah.short)
    val quote = "﴿${verse.text}﴾\n${verse.ayah.place()}"
    val later = str(Res.string.image_later)
    Sheet(str(Res.string.share_ayah), footer = {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s10)) {
            Button(str(Res.string.share_do), { if (asText) onShare(quote) else overlays.say(later) }, Modifier.weight(1.25f))
            if (!asText) Button(str(Res.string.save_image), { overlays.say(later) }, Modifier.weight(1f), ButtonStyle.Secondary)
        }
    }) {
        Tabs(listOf(str(Res.string.image), str(Res.string.text)), if (asText) 1 else 0, { asText = it == 1 }, Modifier.padding(bottom = Space.s14))
        if (asText) {
            Column(Modifier.fillMaxWidth().background(colors.surfaceSoft, RoundedCornerShape(Radius.r24)).padding(Space.s20)) {
                QuranText(verse.numbered, 24.sp)
                Label(place, type.mushafS, colors.textSecondary, Modifier.padding(top = Space.s12))
            }
        } else {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.r24)).heightIn(min = 348.dp), Alignment.Center) {
                Image(painterResource(Res.drawable.sky), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Column(Modifier.padding(horizontal = Space.s22, vertical = Space.s24), Arrangement.spacedBy(Space.s12), Alignment.CenterHorizontally) {
                    QuranText(verse.numbered, 26.sp, colors.textOnHero, align = TextAlign.Center)
                    Label(place, type.mushafS, colors.textGold)
                    Image(painterResource(Res.drawable.mushaf_name), null, Modifier.padding(top = Space.s16).width(92.dp), contentScale = ContentScale.FillWidth, colorFilter = ColorFilter.tint(colors.textOnHero))
                }
            }
        }
    }
}
