package app.quran.mushaf.app

import androidx.compose.runtime.Composable

/** The phone's own back button or gesture. */
@Composable
expect fun BackHandler(enabled: Boolean, onBack: () -> Unit)
