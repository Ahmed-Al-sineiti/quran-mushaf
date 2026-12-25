package app.quran.mushaf.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import app.quran.mushaf.design.LocalColors
import app.quran.mushaf.design.NavBar
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Theme
import app.quran.mushaf.features.hifz.HifzScreen
import app.quran.mushaf.features.more.MoreScreen
import app.quran.mushaf.features.qiraat.QiraatScreen
import app.quran.mushaf.features.reading.MushafScreen

/** The only place that knows every feature. A feature never calls another one. */
@Composable
fun App() {
    // The app is in Arabic whatever the phone's language is.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Theme { Tabs() }
    }
}

@Composable
private fun Tabs() {
    var tab by rememberSaveable { mutableStateOf(Tab.Mushaf) }
    val places = rememberSaveableStateHolder()
    // From another tab, back goes to the mushaf. From the mushaf it leaves the app.
    BackHandler(enabled = tab != Tab.Mushaf) { tab = Tab.Mushaf }

    val margins = WindowInsets.safeDrawing.union(WindowInsets(left = Space.s16, right = Space.s16, bottom = Space.s20))
    Box(Modifier.fillMaxSize().background(LocalColors.current.background).windowInsetsPadding(margins)) {
        // Each tab keeps its place while another one is open.
        places.SaveableStateProvider(tab) {
            when (tab) {
                Tab.Mushaf -> MushafScreen()
                Tab.Hifz -> HifzScreen()
                Tab.Qiraat -> QiraatScreen()
                Tab.More -> MoreScreen()
            }
        }
        NavBar(Items, tab.ordinal, { tab = Tab.entries[it] }, Modifier.align(Alignment.BottomCenter))
    }
}

private val Items = Tab.entries.map { it.item }
