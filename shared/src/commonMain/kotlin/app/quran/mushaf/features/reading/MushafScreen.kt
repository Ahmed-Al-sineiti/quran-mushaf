package app.quran.mushaf.features.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.app.listen
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MUSHAF_PAGES
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.Word
import app.quran.mushaf.data.difference
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.Rise
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.SurahName
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.floating
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.mushaf.PageMarks
import app.quran.mushaf.mushaf.PageView
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.icon_bookmark_bold
import app.quran.mushaf.resources.icon_bookmark_linear
import app.quran.mushaf.resources.icon_headphones_round_linear
import app.quran.mushaf.resources.icon_list_linear
import app.quran.mushaf.resources.icon_magnifier_linear
import app.quran.mushaf.resources.index
import app.quran.mushaf.resources.listen
import app.quran.mushaf.resources.page_mark
import app.quran.mushaf.resources.page_unmark
import app.quran.mushaf.resources.ribbon_page
import app.quran.mushaf.resources.riwayah_page
import app.quran.mushaf.resources.search
import org.jetbrains.compose.resources.painterResource

/** A3 */
@Composable
fun MushafScreen(
    state: ReadingState,
    user: UserData,
    text: MushafText?,
    playing: Ayah?,
    showTools: Boolean,
    onIndex: () -> Unit,
    onSearch: () -> Unit,
    onListen: () -> Unit,
    onMark: (page: Int) -> Unit,
    onAyah: (Ayah) -> Unit,
    onWord: (Word) -> Unit,
) {
    val pager = rememberPagerState(user.page - 1) { MUSHAF_PAGES }
    LaunchedEffect(state.jump) {
        state.jump?.let {
            pager.scrollToPage(it - 1)
            state.jump = null
        }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { page ->
            if (state.jump == null && page + 1 != user.page) {
                user.page = page + 1
                state.selected = null
                state.lit = null
            }
        }
    }
    val marked = user.bookmark(user.page) != null
    val bookmarks = user.bookmarks.mapNotNull { it.ayah }.toSet()
    val light = colors.listening.takeIf { playing != null }
    Box(Modifier.fillMaxSize().drawBehind { light?.let { rise(it) } }) {
        if (marked) Image(painterResource(Res.drawable.ribbon_page), null, Modifier.align(Alignment.TopEnd).padding(end = 76.dp).size(26.dp, 94.dp))
        Column(Modifier.fillMaxSize().topInset(), horizontalAlignment = Alignment.CenterHorizontally) {
            Header(user, onIndex, onSearch)
            HorizontalPager(pager, Modifier.weight(1f).padding(top = Space.s12), beyondViewportPageCount = 1, key = { it }) { index ->
                val page = remember(text, index) { text?.page(index + 1) }
                Column(Modifier.fillMaxSize().wrapContentWidth().widthIn(max = MaxWidth).fillMaxSize().padding(horizontal = Space.s12), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (page != null) {
                        PageView(page, PageMarks(state.selected ?: state.lit, playing, bookmarks, { difference(it) != null }), Modifier.weight(1f).fillMaxWidth(), turned = true, onAyah = { state.lit = null; onAyah(it) }, onWord = onWord)
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    Box(Modifier.heightIn(min = Size.s56), Alignment.Center) { Label((index + 1).arabic(), type.mushafXl, colors.textSecondary) }
                }
            }
            Spacer(Modifier.floating().height(84.dp))
        }
        if (showTools) {
            Row(Modifier.align(Alignment.BottomCenter).floating().padding(bottom = 84.dp).fillMaxWidth(), Arrangement.SpaceBetween) {
                IconButton(
                    if (marked) Res.drawable.icon_bookmark_bold else Res.drawable.icon_bookmark_linear,
                    if (marked) str(Res.string.page_unmark) else str(Res.string.page_mark),
                    { onMark(user.page) }, style = if (marked) IconButtonStyle.Gold else IconButtonStyle.Secondary, size = Size.s56, iconSize = 26.dp,
                )
                IconButton(Res.drawable.icon_headphones_round_linear, str(Res.string.listen), onListen, style = IconButtonStyle.Secondary, size = Size.s56, iconSize = 26.dp)
            }
        }
    }
}

/** The oval of Figma: its middle is under the screen, and it is wider than the screen. */
private fun DrawScope.rise(light: Rise) {
    light.under?.let { drawRect(it) }
    val center = Offset(size.width / 2, size.height * 1.08f)
    val radius = size.width * light.width
    val flat = size.height * 0.46f / radius
    scale(1f, flat, center) {
        drawRect(Brush.radialGradient(*light.stops.toTypedArray(), center = center, radius = radius), Offset(0f, center.y - radius), GeometrySize(size.width, radius))
    }
}

/** The surah is named here only when the page opens in the middle of it. Otherwise its name is on the page. */
@Composable
private fun Header(user: UserData, onIndex: () -> Unit, onSearch: () -> Unit) {
    val named = Surahs.none { it.page == user.page && it.startsPage }
    val line = str(Res.string.riwayah_page, user.riwayah.short, user.page.arabic())
    Row(Modifier.fillMaxWidth().padding(horizontal = Space.s16).heightIn(min = Size.s52), Arrangement.spacedBy(Space.s8), Alignment.CenterVertically) {
        IconButton(Res.drawable.icon_list_linear, str(Res.string.index), onIndex)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            if (named) SurahName(Surahs.last { it.page < user.page }.number, 24.sp)
            Label(line, if (named) type.mushafXxs else type.mushafL, colors.textSecondary, maxLines = 1)
        }
        IconButton(Res.drawable.icon_magnifier_linear, str(Res.string.search), onSearch)
    }
}
