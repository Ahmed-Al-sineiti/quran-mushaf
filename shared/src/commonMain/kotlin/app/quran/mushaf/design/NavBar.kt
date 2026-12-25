package app.quran.mushaf.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

class NavItem(val label: StringResource, val icon: DrawableResource, val activeIcon: DrawableResource)

private val BarShape = RoundedCornerShape(Radius.r32)
private val ItemShape = RoundedCornerShape(Radius.r28)

/** Nav Bar in Figma. */
@Composable
fun NavBar(items: List<NavItem>, active: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalColors.current
    Row(
        modifier
            .fillMaxWidth()
            .dropShadow(BarShape, LocalShadows.current.card)
            .background(colors.surfaceCard, BarShape)
            .padding(Space.s8)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Space.s4),
    ) {
        items.forEachIndexed { index, item -> Item(item, index == active, { onSelect(index) }, Modifier.weight(1f)) }
    }
}

@Composable
private fun Item(item: NavItem, active: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = LocalColors.current
    val content = if (active) colors.textOnPrimary else colors.textSecondary
    Column(
        modifier
            .clip(ItemShape)
            .background(if (active) colors.actionPrimary else Color.Transparent)
            .selectable(active, role = Role.Tab, onClick = onClick)
            .heightIn(min = Size.s56),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(if (active) item.activeIcon else item.icon),
            contentDescription = null,
            Modifier.size(22.dp),
            colorFilter = ColorFilter.tint(content),
        )
        LimitedText { BasicText(stringResource(item.label), style = LocalTypography.current.captionS.copy(color = content), maxLines = 1) }
    }
}
