package app.quran.mushaf.features.qiraat

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import app.quran.mushaf.app.compare
import app.quran.mushaf.data.Reader
import app.quran.mushaf.data.Readers
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.NavBarSpace
import app.quran.mushaf.design.Ornament
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.press
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.compare
import app.quran.mushaf.resources.icon_transfer_horizontal_linear
import app.quran.mushaf.resources.ornament_card
import app.quran.mushaf.resources.qiraat_title
import app.quran.mushaf.resources.you_read
import org.jetbrains.compose.resources.painterResource

/** A6 */
@Composable
fun QiraatScreen(user: UserData, onCompare: () -> Unit, onReader: (Reader) -> Unit) = Screen(
    {
        AppHeader(str(Res.string.qiraat_title), subtitle = {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s4), verticalAlignment = Alignment.CenterVertically) {
                Label(str(Res.string.you_read), type.captionM, colors.textSecondary)
                Label(user.riwayah.fullName, type.titleXs, maxLines = 1)
            }
        }) { Button(str(Res.string.compare), onCompare, style = ButtonStyle.Secondary, size = ButtonSize.M, icon = Res.drawable.icon_transfer_horizontal_linear) }
    },
    bottom = NavBarSpace, gap = Space.s12,
) {
    Readers.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s12)) { pair.forEach { ReaderCard(it, user.riwayah, Modifier.weight(1f)) { onReader(it) } } }
    }
}

@Composable
private fun ReaderCard(reader: Reader, chosen: Riwayah, modifier: Modifier, onClick: () -> Unit) {
    val on = chosen in reader.riwayat
    val shape = RoundedCornerShape(Radius.r24)
    val main = if (on) colors.textOnHero else colors.textPrimary
    val soft = if (on) colors.textOnHeroMuted else colors.textSecondary
    Box(modifier.card(shape, if (on) colors.surfaceHero else colors.surfaceCard).press(onClick = onClick).heightIn(min = 104.dp)) {
        if (on) Ornament(Res.drawable.ornament_card, 256.dp, 120.dp)
        Column(Modifier.padding(horizontal = Space.s16, vertical = Space.s12)) {
            Label(reader.city, type.captionS, soft)
            Label(reader.name, type.headingS, main)
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s4)) {
                reader.riwayat.forEachIndexed { i, riwayah ->
                    if (i > 0) Label("·", type.captionM, soft)
                    Label(riwayah.short, if (riwayah == chosen) type.titleXs else type.captionM, if (riwayah == chosen) colors.textGold else soft, maxLines = 1)
                }
            }
        }
    }
}
