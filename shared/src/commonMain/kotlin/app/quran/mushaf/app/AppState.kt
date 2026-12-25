package app.quran.mushaf.app

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.audio.Passage
import app.quran.mushaf.audio.Recitation
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.Files
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Store
import app.quran.mushaf.data.TafsirReader
import app.quran.mushaf.data.Tafsirs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.Overlays
import app.quran.mushaf.features.reading.ReadingState
import app.quran.mushaf.features.search.SearchState
import kotlinx.coroutines.CoroutineScope

/** Everything that lives as long as the app is open. The features know nothing about each other, only this package does. */
@Stable
class AppState(store: Store, files: Files, scope: CoroutineScope, val phone: Phone) {
    val user = UserData(store)
    val downloads = Downloads(user, files, scope)
    val tafsirs = TafsirReader(files)
    val nav = Navigator(user.welcomed)
    val overlays = Overlays()
    val reading = ReadingState(user)
    val search = SearchState()

    /** Null for the first moments, while the file is read. */
    var text by mutableStateOf<MushafText?>(null)
        private set

    val recitation = Recitation(
        scope, user,
        words = { text?.verse(it)?.wordCount ?: 1 },
        pageOf = ::pageOf,
        passageOf = { page -> text?.ayatOf(page)?.let { (first, last) -> Passage(first, last) } },
    )

    init {
        // The choice comes back with the phone's backup, but the book does not.
        if (!downloads.isOnPhone(user.tafsir)) user.tafsir = Tafsirs.first().id
    }

    suspend fun load() {
        val loaded = MushafText.load()
        text = loaded
        search.text = loaded
    }

    /** Shows a page of the mushaf, with an ayah lit when there is one. */
    fun read(page: Int, ayah: Ayah? = null) {
        search.close()
        overlays.closeAll()
        nav.show(Tab.Mushaf)
        reading.open(page, ayah)
    }

    /** What the phone's back button does. Returns false when it should leave the app. */
    val canGoBack: Boolean get() = overlays.hasSheet || search.open || nav.route.let { it != null && it != Route.Welcome } || nav.tab != Tab.Mushaf || reading.selected != null

    fun back() = when {
        overlays.hasSheet -> overlays.close()
        search.open -> search.close()
        nav.route != null -> nav.back()
        nav.tab != Tab.Mushaf -> nav.show(Tab.Mushaf)
        else -> reading.selected = null
    }
}
