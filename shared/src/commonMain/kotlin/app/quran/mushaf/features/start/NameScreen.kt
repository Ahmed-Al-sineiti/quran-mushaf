package app.quran.mushaf.features.start

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import app.quran.mushaf.design.LocalColors
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.app_name
import app.quran.mushaf.resources.mushaf_name
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The app's name as drawn in Figma. The welcome screen (A1) takes its place in ticket 302. */
@Composable
fun NameScreen() {
    val colors = LocalColors.current
    Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(Res.drawable.mushaf_name),
            contentDescription = stringResource(Res.string.app_name),
            modifier = Modifier.padding(horizontal = 24.dp).widthIn(max = 318.dp).fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
            colorFilter = ColorFilter.tint(colors.textPrimary),
        )
    }
}
