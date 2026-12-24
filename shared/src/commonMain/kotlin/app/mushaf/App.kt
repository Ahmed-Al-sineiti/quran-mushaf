package app.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mushaf.resources.Res
import app.mushaf.resources.quran_hafs
import app.mushaf.resources.rubik
import app.mushaf.text.Mushaf
import app.mushaf.text.Page
import app.mushaf.text.arabicDigits
import app.mushaf.text.surahName
import app.mushaf.ui.DarkColors
import app.mushaf.ui.LightColors
import app.mushaf.ui.LocalColors
import app.mushaf.ui.MushafPage
import org.jetbrains.compose.resources.Font

@Composable
fun App(startPage: Int = 1, dark: Boolean = isSystemInDarkTheme(), onPage: (Int) -> Unit = {}, onReady: () -> Unit = {}) {
    val colors = if (dark) DarkColors else LightColors
    val mushaf by produceState<Mushaf?>(null) { value = Mushaf(Res.readBytes("files/mushaf/hafs.txt")) }
    CompositionLocalProvider(LocalColors provides colors, LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(Modifier.fillMaxSize().background(colors.background)) {
            mushaf?.let { Reader(it, startPage, onPage, onReady) }
        }
    }
}

@Composable
private fun Reader(mushaf: Mushaf, startPage: Int, onPage: (Int) -> Unit, onReady: () -> Unit) {
    val quran = FontFamily(Font(Res.font.quran_hafs))
    val pager = rememberPagerState(startPage.coerceIn(1, mushaf.pageCount) - 1) { mushaf.pageCount }
    LaunchedEffect(pager) { snapshotFlow { pager.settledPage }.collect { onPage(it + 1) } }
    HorizontalPager(pager, beyondViewportPageCount = 1, key = { it }) { index ->
        val page = remember(index) { mushaf.page(index + 1) }
        ReaderPage(page, quran, if (index == startPage - 1) onReady else ({}))
    }
}

@Composable
private fun ReaderPage(page: Page, quran: FontFamily, onDrawn: () -> Unit) {
    val colors = LocalColors.current
    val label = TextStyle(fontFamily = FontFamily(Font(Res.font.rubik)), fontSize = 13.sp, color = colors.textSecondary)
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp)) {
        Column(Modifier.fillMaxWidth().height(60.dp).padding(bottom = 6.dp), Arrangement.Bottom, Alignment.CenterHorizontally) {
            // the band inside the page already names a surah that opens here
            if (page.opens == null) {
                BasicText("سُورَةُ ${surahName(page.surah)}", style = TextStyle(fontFamily = quran, fontSize = 18.sp, color = colors.textPrimary))
            }
            BasicText("رواية حفص · الجزء ${page.juz.arabicDigits()}", style = label)
        }
        MushafPage(page, quran, Modifier.weight(1f).fillMaxWidth(), onDrawn)
        Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
            BasicText(page.number.arabicDigits(), style = label)
        }
    }
}
