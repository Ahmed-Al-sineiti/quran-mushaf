package app.quran.mushaf.features.reading

import androidx.compose.foundation.Image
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
import app.quran.mushaf.design.Space
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.app_name
import app.quran.mushaf.resources.mushaf_name
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** A3. The app's name holds the place of the mushaf page until ticket 301. */
@Composable
fun MushafScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(Res.drawable.mushaf_name),
            contentDescription = stringResource(Res.string.app_name),
            modifier = Modifier.padding(horizontal = Space.s8).widthIn(max = 318.dp).fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
            colorFilter = ColorFilter.tint(LocalColors.current.textPrimary),
        )
    }
}
