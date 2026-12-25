package app.quran.mushaf.features.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.AppLanguage
import app.quran.mushaf.data.TAFSIR_SAMPLE
import app.quran.mushaf.data.TafsirSize
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.design.tafsirStyle
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.app_language
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.language_later
import app.quran.mushaf.resources.language_note
import app.quran.mushaf.resources.size_large
import app.quran.mushaf.resources.size_largest
import app.quran.mushaf.resources.size_normal
import app.quran.mushaf.resources.size_small
import app.quran.mushaf.resources.tafsir_size
import app.quran.mushaf.resources.tafsir_size_note

@Composable
internal fun TafsirSize.label(): String = when (this) {
    TafsirSize.Small -> str(Res.string.size_small)
    TafsirSize.Normal -> str(Res.string.size_normal)
    TafsirSize.Large -> str(Res.string.size_large)
    TafsirSize.Largest -> str(Res.string.size_largest)
}

/** B22 */
@Composable
fun TafsirSizeSheet(user: UserData) = Sheet(str(Res.string.tafsir_size)) {
    Box(Modifier.fillMaxWidth().height(232.dp).clip(RoundedCornerShape(Radius.r24)).background(colors.surfaceSoft).padding(horizontal = Space.s18, vertical = Space.s12)) {
        Label(TAFSIR_SAMPLE, tafsirStyle(user.tafsirSize))
    }
    Row(Modifier.padding(top = Space.s14).selectableGroup(), Arrangement.spacedBy(Space.s8)) {
        TafsirSize.entries.forEach { size ->
            val on = size == user.tafsirSize
            val color = if (on) colors.textOnPrimary else colors.textPrimary
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(Radius.r24)).background(if (on) colors.actionPrimary else colors.surfaceSoft)
                    .selectable(on, role = Role.RadioButton) { user.tafsirSize = size }.heightIn(min = Size.s72),
                Arrangement.Center, Alignment.CenterHorizontally,
            ) {
                Label("أ", tafsirStyle(size).copy(lineHeight = 38.sp), color)
                Label(size.label(), type.captionM, color)
            }
        }
    }
    Label(str(Res.string.tafsir_size_note), type.bodyS, colors.textSecondary, Modifier.padding(top = Space.s12))
}

/** B21. Only the choice is kept: the French and English texts come with ticket 802. */
@Composable
fun LanguageSheet(user: UserData) = Sheet(str(Res.string.app_language)) {
    val overlays = overlays
    val later = str(Res.string.language_later)
    AppLanguage.entries.forEachIndexed { i, language ->
        Row(
            Modifier.fillMaxWidth().selectable(language == user.language, role = Role.RadioButton) {
                user.language = language
                overlays.close()
                if (language != AppLanguage.Arabic) overlays.say(later)
            }.heightIn(min = Size.s64),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(language.label, type.titleM, modifier = Modifier.weight(1f))
            if (language == user.language) Icon(Res.drawable.icon_check_circle_bold, 26.dp)
        }
        if (i < AppLanguage.entries.lastIndex) Divider()
    }
    Label(str(Res.string.language_note), type.bodyS, colors.textSecondary, Modifier.padding(top = Space.s10))
}
