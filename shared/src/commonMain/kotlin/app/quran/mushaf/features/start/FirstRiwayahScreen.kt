package app.quran.mushaf.features.start

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.AppLanguage
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.DarkColors
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.OptionRow
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.RiwayatSheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.label
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.app_language
import app.quran.mushaf.resources.app_name
import app.quran.mushaf.resources.back
import app.quran.mushaf.resources.icon_alt_arrow_down_linear
import app.quran.mushaf.resources.icon_arrow_right_linear
import app.quran.mushaf.resources.more_riwayat
import app.quran.mushaf.resources.mushaf_name
import app.quran.mushaf.resources.next
import app.quran.mushaf.resources.sky_half
import app.quran.mushaf.resources.sky_half_dark
import app.quran.mushaf.resources.which_riwayah
import org.jetbrains.compose.resources.painterResource

private val Suggested = listOf(Riwayah.Hafs, Riwayah.Warsh, Riwayah.Qalun, Riwayah.DuriAmr)

/** A2 */
@Composable
fun FirstRiwayahScreen(user: UserData, onBack: () -> Unit, onDone: () -> Unit) {
    val overlays = overlays
    // A riwayah from the full list takes the first place, as in the design.
    val shown = if (user.riwayah in Suggested) Suggested else listOf(user.riwayah) + Suggested.dropLast(1)
    Box(Modifier.fillMaxSize(), Alignment.TopCenter) {
        Image(painterResource(if (colors === DarkColors) Res.drawable.sky_half_dark else Res.drawable.sky_half), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        Column(Modifier.widthIn(max = MaxWidth).fillMaxSize().topInset().bottomInset().padding(horizontal = Space.s24)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth().heightIn(min = 184.dp)) {
                    IconButton(Res.drawable.icon_arrow_right_linear, str(Res.string.back), onBack, style = IconButtonStyle.Glass)
                    Image(painterResource(Res.drawable.mushaf_name), str(Res.string.app_name), Modifier.padding(top = Space.s48).width(212.dp).align(Alignment.TopCenter), contentScale = ContentScale.FillWidth, colorFilter = ColorFilter.tint(colors.textOnHero))
                }
                Label(str(Res.string.which_riwayah), type.displayM, modifier = Modifier.fillMaxWidth().padding(top = Space.s28, bottom = Space.s20), align = TextAlign.Center)
                shown.forEach { riwayah -> OptionRow(riwayah.fullName, riwayah == user.riwayah) { user.riwayah = riwayah } }
                Row(
                    Modifier.align(Alignment.CenterHorizontally).press(PillShape) { overlays.open { RiwayatSheet(user.riwayah) { user.riwayah = it } } }.heightIn(min = Size.s48).padding(horizontal = Space.s20),
                    Arrangement.spacedBy(Space.s6), Alignment.CenterVertically,
                ) {
                    Label(str(Res.string.more_riwayat), type.titleS, colors.textOnHighlight)
                    Icon(Res.drawable.icon_alt_arrow_down_linear, 18.dp, colors.textOnHighlight)
                }
                Label(str(Res.string.app_language), type.bodyS, colors.textSecondary, Modifier.padding(start = Space.s20, top = Space.s16, bottom = Space.s8))
                Tabs(AppLanguage.entries.map { it.label }, user.language.ordinal, { user.language = AppLanguage.entries[it] }, raised = true)
            }
            Button(str(Res.string.next), onDone, Modifier.padding(top = Space.s12, bottom = Space.s28).fillMaxWidth())
        }
    }
}
