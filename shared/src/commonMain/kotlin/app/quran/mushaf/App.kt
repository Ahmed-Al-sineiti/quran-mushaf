package app.quran.mushaf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import app.quran.mushaf.design.Theme
import app.quran.mushaf.features.start.NameScreen

@Composable
fun App() {
    // The app is in Arabic whatever the phone's language is.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Theme { NameScreen() }
    }
}
