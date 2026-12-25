package app.quran.mushaf.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource

enum class ButtonStyle { Primary, Secondary, Soft, Gold, Glass, Outline, Danger }

enum class ButtonSize(val height: Dp, val padding: Dp) { L(Size.s56, Space.s24), M(Size.s48, Space.s20), S(Size.s44, Space.s16) }

/** Button in Figma. */
@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    size: ButtonSize = ButtonSize.L,
    icon: DrawableResource? = null,
    enabled: Boolean = true,
) {
    val c = colors
    val (fill, content) = when (style) {
        ButtonStyle.Primary -> c.actionPrimary to c.textOnPrimary
        ButtonStyle.Secondary -> c.surfaceMuted to c.textPrimary
        ButtonStyle.Soft -> c.surfaceSoft to c.textPrimary
        ButtonStyle.Gold -> c.actionGold to c.textOnGold
        ButtonStyle.Glass -> c.overlayWhite10 to c.textOnHero
        ButtonStyle.Outline -> Color.Transparent to c.textPrimary
        ButtonStyle.Danger -> c.actionDanger to c.textOnPrimary
    }
    val border = when (style) {
        ButtonStyle.Glass -> c.overlayWhite20
        ButtonStyle.Outline -> c.borderStrong
        else -> Color.Transparent
    }
    Row(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .press(PillShape, enabled = enabled, onClick = onClick)
            .background(fill)
            .border(1.dp, border, PillShape)
            .heightIn(min = size.height)
            .padding(horizontal = size.padding),
        Arrangement.spacedBy(Space.s8, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, 22.dp, content)
        Label(text, if (size == ButtonSize.L) type.titleM else type.titleS, content, maxLines = 1)
    }
}

enum class IconButtonStyle { Card, Soft, Secondary, Primary, Track, Ghost, Glass, Avatar, White, Gold }

/** Icon Button in Figma. [description] is what a screen reader says. */
@Composable
fun IconButton(
    icon: DrawableResource,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: IconButtonStyle = IconButtonStyle.Card,
    size: Dp = Size.s48,
    iconSize: Dp = if (size < Size.s48) 22.dp else 24.dp,
) {
    val c = colors
    val (fill, content) = when (style) {
        IconButtonStyle.Card -> c.surfaceCard to c.textPrimary
        IconButtonStyle.Soft -> c.surfaceSoft to c.textPrimary
        IconButtonStyle.Secondary -> c.surfaceMuted to c.textPrimary
        IconButtonStyle.Primary -> c.actionPrimary to c.textOnPrimary
        IconButtonStyle.Track -> c.surfaceTrack to c.textPrimary
        IconButtonStyle.Ghost -> Color.Transparent to c.textPrimary
        IconButtonStyle.Glass -> c.overlayWhite13 to c.textOnHero
        IconButtonStyle.Avatar -> c.surfaceAvatar to c.textPrimary
        IconButtonStyle.White -> c.surfaceWhite to c.textHeroInverse
        IconButtonStyle.Gold -> c.actionGold to c.textOnGold
    }
    val shadow = if (style == IconButtonStyle.Card) Modifier.dropShadow(PillShape, LocalShadows.current.card) else Modifier
    Box(
        modifier.then(shadow).size(size).press(PillShape, role = Role.Button, onClick = onClick).background(fill),
        Alignment.Center,
    ) { Icon(icon, iconSize, content, description) }
}
