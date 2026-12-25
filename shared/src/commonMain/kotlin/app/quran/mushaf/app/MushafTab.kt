package app.quran.mushaf.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.quran.mushaf.audio.Start
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.Verse
import app.quran.mushaf.data.Word
import app.quran.mushaf.data.difference
import app.quran.mushaf.data.reading
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.floating
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.features.ayah.AyahSheet
import app.quran.mushaf.features.ayah.TafsirSheet
import app.quran.mushaf.features.listening.DownloadChoiceSheet
import app.quran.mushaf.features.listening.ListenSheet
import app.quran.mushaf.features.listening.OfflineSheet
import app.quran.mushaf.features.listening.PlayerPanel
import app.quran.mushaf.features.listening.RecitationSettingsSheet
import app.quran.mushaf.features.listening.ReciterSheet
import app.quran.mushaf.features.qiraat.CompareSheet
import app.quran.mushaf.features.reading.AyahPanel
import app.quran.mushaf.features.reading.MushafScreen
import app.quran.mushaf.features.reading.ShareSheet
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.all_bookmarks
import app.quran.mushaf.resources.ayah_copied
import app.quran.mushaf.resources.mark_removed
import app.quran.mushaf.resources.saved

/** The mushaf with what other features lay over it: the ayah's actions, the player and the sheets. */
@Composable
internal fun MushafTab(app: AppState) {
    val reading = app.reading
    val recitation = app.recitation
    val copied = str(Res.string.ayah_copied, "%")
    val saved = str(Res.string.saved)
    val removed = str(Res.string.mark_removed)
    val all = str(Res.string.all_bookmarks)
    fun mark(page: Int, ayah: Ayah?) {
        val added = app.user.toggleBookmark(page, ayah)
        app.overlays.say(if (added) saved else removed, all) { app.openBookmarks() }
    }

    LaunchedEffect(recitation.ayah) {
        val ayah = recitation.ayah ?: return@LaunchedEffect
        app.text?.verse(ayah)?.let { if (it.page != app.user.page) reading.open(it.page) }
    }
    val showTools = reading.selected == null && recitation.ayah == null
    // The message stands on the line of the tools, so it leaves with them.
    LaunchedEffect(showTools) { if (!showTools) app.overlays.hush() }
    MushafScreen(
        reading, app.user, app.text,
        playing = recitation.ayah,
        showTools = showTools,
        onIndex = { app.nav.open(Route.Index()) },
        onSearch = { app.search.show() },
        onListen = { app.overlays.open { ListenSheet(app.user.page, app.text) { ayah, start -> app.listen(ayah, start) } } },
        onMark = { mark(it, null) },
        onAyah = { ayah -> if (recitation.ayah != null) recitation.jump(ayah) else reading.selected = ayah },
        onWord = { word -> app.openAyah(word.ayah, qiraat = true, word) },
    )
    Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
        val ayah = reading.selected
        if (recitation.ayah != null) {
            PlayerPanel(recitation, app.user, Modifier.floating()) { app.openRecitationSettings() }
        } else if (ayah != null) {
            AyahPanel(
                ayah, app.user.bookmark(app.pageOf(ayah), ayah) != null, Modifier.floating(),
                onClose = { reading.selected = null },
                onCopy = {
                    app.text?.let { app.phone.copy(it.verse(ayah).quote()) }
                    reading.selected = null
                    app.overlays.say(copied.replace("%", ayah.number.arabic()))
                },
                onShare = { app.text?.let { text -> app.overlays.open { ShareSheet(text.verse(ayah), app.user.riwayah, app.phone::share) } } },
                onListen = { app.listen(ayah) },
                onTafsir = { app.openAyah(ayah) },
                onQiraat = { app.openAyah(ayah, qiraat = true) },
                onMark = { mark(app.pageOf(ayah), ayah); reading.selected = null },
            )
        }
    }
}

/** The ayah with its place, for another app. */
private fun Verse.quote() = "﴿$text﴾ [${surah(ayah.surah).name}: ${ayah.number.arabic()}]"

internal fun AppState.pageOf(ayah: Ayah): Int = text?.verse(ayah)?.page ?: user.page

internal fun AppState.openBookmarks() {
    nav.open(Route.Index(tab = 2))
}

/** Starts at an ayah, or offers the reciters on the phone when there is no connection. */
internal fun AppState.listen(ayah: Ayah, start: Start = Start.Ayah) {
    overlays.closeAll()
    if (!phone.isOnline() && !downloads.isOnPhone(user.reciter)) {
        overlays.open { OfflineSheet(user, downloads) { user.reciter = it; listen(ayah, start) } }
        return
    }
    reading.selected = null
    recitation.play(ayah, start)
}

internal fun AppState.openRecitationSettings() = overlays.open {
    RecitationSettingsSheet(recitation, user, text, onReciter = {
        overlays.open { ReciterSheet(user, downloads, onDownload = { overlays.open { DownloadChoiceSheet(it, user.page, downloads) } }) }
    })
}

internal fun AppState.openAyah(ayah: Ayah, qiraat: Boolean = false, word: Word? = null) = overlays.open {
    AyahSheet(
        ayah, qiraat, word?.let(::difference), user, text, tafsirs,
        onTafsirs = { overlays.open { TafsirSheet(user, downloads) } },
        onCompare = { chosen -> overlays.open { CompareSheet(user, chosen, listOf(chosen), onAll = { chooseAny { compare(chosen, it) } }) { compare(chosen, it) } } },
    )
}

internal fun AppState.compare(ayah: Ayah, other: Riwayah) {
    overlays.closeAll()
    reading.selected = null
    nav.open(Route.AyahComparison(ayah, user.riwayah, other))
}
