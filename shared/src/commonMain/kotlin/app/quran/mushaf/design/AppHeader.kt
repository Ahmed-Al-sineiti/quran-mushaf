package app.quran.mushaf.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** App Header in Figma, type Title. The other types come with the screens that use them. */
@Composable
fun AppHeader(title: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().heightIn(min = Size.s52), contentAlignment = Alignment.CenterStart) {
        BasicText(
            title,
            Modifier.semantics { heading() },
            style = LocalTypography.current.headingL.copy(color = LocalColors.current.textPrimary),
        )
    }
}
