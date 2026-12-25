package app.quran.mushaf.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.ornament_card
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** A card that holds rows. */
@Composable
fun CardSection(modifier: Modifier = Modifier, vertical: Dp = Space.s4, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.fillMaxWidth().card().padding(horizontal = Space.s18, vertical = vertical), content = content)

/** List Row in Figma. */
@Composable
fun ListRow(
    title: String,
    onClick: () -> Unit,
    icon: DrawableResource? = null,
    value: String = "",
    last: Boolean = false,
    height: Dp = 49.dp,
    color: Color = colors.textPrimary,
    chevron: Boolean = true,
) {
    Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = height), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
        if (icon != null) Icon(icon, tint = color)
        Label(title, type.labelM, color, Modifier.weight(1f))
        if (value.isNotEmpty()) Label(value, type.bodyS, colors.textSecondary, maxLines = 1)
        if (chevron) Chevron()
    }
    if (!last) Divider()
}

/** A name and its value, which cannot be pressed. */
@Composable
fun InfoRow(label: String, value: String, last: Boolean = false, icon: DrawableResource? = null, height: Dp = Size.s52, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth().heightIn(min = height), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
        if (icon != null) Icon(icon)
        Label(label, if (strong) type.labelM else type.bodyM, if (strong) colors.textPrimary else colors.textSecondary, Modifier.weight(1f))
        Label(value, type.titleM, maxLines = 1)
    }
    if (!last) Divider()
}

/** Option Row in Figma: one choice of a list. */
@Composable
fun OptionRow(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(PillShape).background(if (selected) colors.surfaceHero else Color.Transparent)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = if (selected) Size.s60 else Size.s56).padding(horizontal = Space.s20),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label(title, if (selected) type.headingS else type.titleM, if (selected) colors.textOnHero else colors.textPrimary, Modifier.weight(1f))
        if (selected) Icon(Res.drawable.icon_check_circle_bold, 28.dp, colors.actionGold)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) = Label(text, type.titleS, colors.textSecondary, modifier.padding(horizontal = Space.s4))

/** A dark card with the eight-pointed star of the design in its corner. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, shape: Shape = CardShape, ornament: DrawableResource = Res.drawable.ornament_card, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxWidth().card(shape, colors.surfaceHero)) {
        Image(painterResource(ornament), null, Modifier.matchParentSize(), Alignment.TopStart, ContentScale.Crop)
        Column(Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun Tag(text: String, fill: Color = colors.surfaceCard, color: Color = colors.textPrimary) =
    Label(text, type.labelS, color, Modifier.background(fill, RoundedCornerShape(Radius.r16)).padding(horizontal = Space.s12, vertical = Space.s5))
