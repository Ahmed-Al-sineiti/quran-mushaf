package app.quran.mushaf.features.qiraat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Difference
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.between
import app.quran.mushaf.data.differences
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.floating
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.place
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_between
import app.quran.mushaf.resources.ayah_compare_later
import app.quran.mushaf.resources.ayah_number
import app.quran.mushaf.resources.ayah_same
import app.quran.mushaf.resources.difference_in
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.icon_share_linear
import app.quran.mushaf.resources.listen_to
import app.quran.mushaf.resources.share
import app.quran.mushaf.resources.sound_later

/** A8 */
@Composable
fun AyahComparisonScreen(ayah: Ayah, base: Riwayah, other: Riwayah, text: MushafText?, onBack: () -> Unit, onShare: (String) -> Unit) {
    val difference = differences(ayah).let { all -> all.find { it.between(base, other) } ?: all.firstOrNull() }
    val place = ayah.place()
    val note = when {
        difference == null -> str(Res.string.ayah_compare_later)
        !difference.between(base, other) -> str(Res.string.ayah_same)
        else -> difference.summary
    }
    Column(Modifier.fillMaxSize().background(colors.background).topInset(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.padding(horizontal = Space.s16)) {
            AppHeader(str(Res.string.ayah_between), onBack = onBack) { IconButton(Res.drawable.icon_share_linear, str(Res.string.share), { onShare("$place\n${base.fullName}، ${other.fullName}\n$note") }) }
        }
        // The second panel lies over the end of the first.
        val top = RoundedCornerShape(topStart = Radius.r32, topEnd = Radius.r32)
        Box(Modifier.padding(top = Space.s16).widthIn(max = MaxWidth).weight(1f).fillMaxWidth().background(colors.surfaceHero, top)) {
            Column(Modifier.fillMaxSize()) {
                Half(ayah, difference, base, text, Modifier.weight(0.42f), colors.textOnHero, IconButtonStyle.White, colors.surfaceWhite, colors.textHeroInverse, colors.overlayWhite20)
                Half(ayah, difference, other, text, Modifier.weight(0.58f).background(colors.actionHighlightSolid, top).padding(bottom = 96.dp), colors.textOnGold, IconButtonStyle.Ink, colors.actionInkSolid, colors.textGold, colors.actionInkSolid.copy(alpha = 0.16f))
            }
            Column(Modifier.align(Alignment.BottomCenter).floating().fillMaxWidth().card(floating = true).padding(horizontal = Space.s18, vertical = Space.s14)) {
                if (difference != null) Label(str(Res.string.difference_in, difference.letters), type.titleS)
                Label(note, type.bodyS, colors.textSecondary)
            }
        }
    }
}

@Composable
private fun Half(ayah: Ayah, difference: Difference?, riwayah: Riwayah, text: MushafText?, modifier: Modifier, color: Color, button: IconButtonStyle, fill: Color, marked: Color, empty: Color) {
    val overlays = overlays
    val later = str(Res.string.sound_later)
    Column(modifier.fillMaxWidth().padding(horizontal = Space.s22, vertical = Space.s20)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label(riwayah.fullName, type.headingM, color)
                Label(ayah.placeIn(riwayah), type.bodyS, color)
            }
            IconButton(Res.drawable.icon_play_bold, str(Res.string.listen_to, riwayah.fullName), { overlays.say(later) }, style = button, size = Size.s52)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Space.s4)) { RiwayahText(difference, riwayah, text, 28.sp, color, fill, marked, empty, ayah) }
    }
}
