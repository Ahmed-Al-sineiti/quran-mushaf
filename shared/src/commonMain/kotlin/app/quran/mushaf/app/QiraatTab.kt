package app.quran.mushaf.app

import androidx.compose.runtime.Composable
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.differences
import app.quran.mushaf.design.RiwayatSheet
import app.quran.mushaf.design.overlays
import app.quran.mushaf.features.qiraat.CompareSheet
import app.quran.mushaf.features.qiraat.QiraatScreen
import app.quran.mushaf.features.qiraat.ReaderSheet

@Composable
internal fun QiraatTab(app: AppState) {
    val user = app.user
    val text = app.text
    QiraatScreen(
        user,
        onCompare = {
            val page = text?.page(user.page) ?: return@QiraatScreen
            app.overlays.open {
                CompareSheet(user, null, differences(page).map { it.ayah }, onAll = { app.chooseAny { app.comparePage(it) } }) { app.comparePage(it) }
            }
        },
        onReader = { reader ->
            app.overlays.open {
                ReaderSheet(reader, user, app.downloads, app.phone::isOnline) { riwayah ->
                    user.riwayah = riwayah
                    app.read(user.page)
                }
            }
        },
    )
}

private fun AppState.comparePage(other: Riwayah) {
    overlays.closeAll()
    nav.open(Route.PageComparison(user.page, user.riwayah, other))
}

/** Lays the full list of riwayat over the short one. */
internal fun AppState.chooseAny(onChoose: (Riwayah) -> Unit) = overlays.open { RiwayatSheet(user.riwayah) { if (it != user.riwayah) onChoose(it) } }
