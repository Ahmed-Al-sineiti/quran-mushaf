package app.quran.mushaf.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.icon_alt_arrow_down_linear
import app.quran.mushaf.resources.icon_magnifier_linear

private val FieldShape = RoundedCornerShape(Radius.r24)

/** Search Field in Figma. The microphone waits for its decision (question 8 of the map). */
@Composable
fun SearchField(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier, fieldModifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().card(FieldShape, floating = true).heightIn(min = Size.s48).padding(horizontal = Space.s16),
        Arrangement.spacedBy(Space.s10),
        Alignment.CenterVertically,
    ) {
        Icon(Res.drawable.icon_magnifier_linear, 22.dp, colors.textSecondary)
        Input(value, onChange, hint, fieldModifier.weight(1f), action = ImeAction.Search)
    }
}

/** Search Field that only opens the search. */
@Composable
fun SearchButton(hint: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().card(FieldShape, floating = true).press(onClick = onClick).heightIn(min = Size.s52).padding(horizontal = Space.s16),
        Arrangement.spacedBy(Space.s10),
        Alignment.CenterVertically,
    ) {
        Icon(Res.drawable.icon_magnifier_linear, 22.dp, colors.textSecondary)
        Label(hint, type.bodyM, colors.textSecondary)
    }
}

/** Text Field in Figma. */
@Composable
fun TextField(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier, lines: Int = 1, keyboard: KeyboardType = KeyboardType.Text, error: Boolean = false) {
    val shape = RoundedCornerShape(Radius.r24)
    Box(
        modifier.fillMaxWidth().card(shape, floating = true).border(2.dp, if (error) colors.textDanger else Color.Transparent, shape)
            .heightIn(min = if (lines == 1) Size.s56 else 28.dp * lines).padding(horizontal = Space.s18, vertical = Space.s14),
        if (lines == 1) Alignment.CenterStart else Alignment.TopStart,
    ) { Input(value, onChange, hint, Modifier.fillMaxWidth(), lines, keyboard) }
}

@Composable
private fun Input(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier, lines: Int = 1, keyboard: KeyboardType = KeyboardType.Text, action: ImeAction = ImeAction.Default) {
    BasicTextField(
        value, onChange, modifier,
        textStyle = type.bodyL.copy(color = colors.textPrimary),
        singleLine = lines == 1,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = action),
        cursorBrush = SolidColor(colors.actionCaret),
    ) { field ->
        Box(contentAlignment = if (lines == 1) Alignment.CenterStart else Alignment.TopStart) {
            if (value.isEmpty()) Label(hint, type.bodyM, colors.textSecondary)
            field()
        }
    }
}

/** Select Field in Figma: opens a sheet to choose from. */
@Composable
fun SelectField(title: String, note: String, onClick: () -> Unit, modifier: Modifier = Modifier, small: Boolean = false) {
    val shape = FieldShape
    Row(
        (if (small) modifier.card(shape) else modifier.fillMaxWidth()).press(shape, onClick = onClick)
            .background(if (small) colors.surfaceCard else colors.surfaceSoft)
            .heightIn(min = if (small) Size.s60 else Size.s72).padding(horizontal = Space.s16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (small) Label(note, type.captionS, colors.textSecondary)
            Label(title, if (small) type.titleM else type.headingS, maxLines = 1)
            if (!small) Label(note, type.captionM, colors.textSecondary)
        }
        Icon(Res.drawable.icon_alt_arrow_down_linear, if (small) 18.dp else 22.dp)
    }
}
