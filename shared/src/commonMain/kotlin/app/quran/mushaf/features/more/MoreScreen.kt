package app.quran.mushaf.features.more

import androidx.compose.runtime.Composable
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.more_title
import org.jetbrains.compose.resources.stringResource

/** A16 */
@Composable
fun MoreScreen() = AppHeader(stringResource(Res.string.more_title))
