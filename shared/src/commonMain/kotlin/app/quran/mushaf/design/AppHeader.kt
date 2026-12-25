package app.quran.mushaf.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.back
import app.quran.mushaf.resources.icon_arrow_right_linear

/** App Header in Figma: a title, with a back arrow on inner screens. */
@Composable
fun AppHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    subtitle: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(modifier.fillMaxWidth().heightIn(min = Size.s52), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
        if (onBack != null) IconButton(Res.drawable.icon_arrow_right_linear, str(Res.string.back), onBack)
        Column(Modifier.weight(1f)) {
            Label(title, type.headingL, modifier = Modifier.semantics { heading() })
            subtitle?.invoke()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s8), content = actions)
    }
}
