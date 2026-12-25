package app.quran.mushaf.features.more

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.CardSection
import app.quran.mushaf.design.InfoRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ListRow
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.about
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.about
import app.quran.mushaf.resources.about_1
import app.quran.mushaf.resources.about_2
import app.quran.mushaf.resources.about_3
import app.quran.mushaf.resources.app_name
import app.quran.mushaf.resources.in_ten_qiraat
import app.quran.mushaf.resources.mushaf_name
import app.quran.mushaf.resources.mushaf_qiraat
import app.quran.mushaf.resources.privacy
import app.quran.mushaf.resources.privacy_later
import app.quran.mushaf.resources.version
import org.jetbrains.compose.resources.painterResource

/** A19 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val overlays = overlays
    val later = str(Res.string.privacy_later)
    Screen({ AppHeader(str(Res.string.about), onBack = onBack) }, side = Space.s24) {
        Column(Modifier.fillMaxWidth().padding(top = Space.s22, bottom = Space.s28), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(Res.drawable.mushaf_name), str(Res.string.app_name), Modifier.width(228.dp), contentScale = ContentScale.FillWidth, colorFilter = ColorFilter.tint(colors.textPrimary))
            Image(painterResource(Res.drawable.mushaf_qiraat), str(Res.string.in_ten_qiraat), Modifier.width(146.dp), contentScale = ContentScale.FillWidth, colorFilter = ColorFilter.tint(colors.textAccent))
        }
        listOf(
            str(Res.string.about_1),
            str(Res.string.about_2),
            str(Res.string.about_3),
        ).forEach { Label(it, type.bodyL, modifier = Modifier.padding(bottom = Space.s12)) }
        CardSection(Modifier.padding(top = Space.s10)) {
            ListRow(str(Res.string.privacy), { overlays.say(later) }, height = Size.s56)
            InfoRow(str(Res.string.version), "1.0".arabic(), last = true, height = Size.s56)
        }
    }
}
