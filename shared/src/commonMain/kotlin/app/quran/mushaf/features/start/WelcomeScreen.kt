package app.quran.mushaf.features.start

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.account_optional
import app.quran.mushaf.resources.app_name
import app.quran.mushaf.resources.create_account
import app.quran.mushaf.resources.mushaf_name
import app.quran.mushaf.resources.mushaf_qiraat
import app.quran.mushaf.resources.sign_in
import app.quran.mushaf.resources.sky
import app.quran.mushaf.resources.start_reading
import app.quran.mushaf.resources.ten_qiraat
import org.jetbrains.compose.resources.painterResource

/** A1 */
@Composable
fun WelcomeScreen(onStart: () -> Unit, onSignIn: () -> Unit, onCreate: () -> Unit) {
    Box(Modifier.fillMaxSize(), Alignment.TopCenter) {
        Image(painterResource(Res.drawable.sky), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.widthIn(max = MaxWidth).fillMaxSize().topInset().bottomInset().padding(horizontal = Space.s24), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(0.42f))
            Image(painterResource(Res.drawable.mushaf_name), str(Res.string.app_name), Modifier.widthIn(max = 318.dp).fillMaxWidth(), contentScale = ContentScale.FillWidth, colorFilter = ColorFilter.tint(colors.textOnHero))
            Image(painterResource(Res.drawable.mushaf_qiraat), str(Res.string.ten_qiraat), Modifier.padding(top = Space.s20).width(208.dp), contentScale = ContentScale.FillWidth)
            Spacer(Modifier.weight(0.58f))
            Button(str(Res.string.start_reading), onStart, Modifier.fillMaxWidth(), ButtonStyle.Gold)
            Row(Modifier.padding(top = Space.s12), Arrangement.spacedBy(Space.s10)) {
                Button(str(Res.string.create_account), onCreate, Modifier.weight(1f), ButtonStyle.Glass)
                Button(str(Res.string.sign_in), onSignIn, Modifier.weight(1f), ButtonStyle.Glass)
            }
            Label(str(Res.string.account_optional), type.bodyS, colors.textOnHeroMuted, Modifier.padding(top = Space.s14, bottom = Space.s40), TextAlign.Center)
        }
    }
}
