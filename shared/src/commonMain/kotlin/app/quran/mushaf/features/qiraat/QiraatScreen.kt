package app.quran.mushaf.features.qiraat

import androidx.compose.runtime.Composable
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.qiraat_title
import org.jetbrains.compose.resources.stringResource

/** A6 */
@Composable
fun QiraatScreen() = AppHeader(stringResource(Res.string.qiraat_title))
