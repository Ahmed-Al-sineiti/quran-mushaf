package app.quran.mushaf.data

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.reflect.KProperty

enum class Appearance { Auto, Light, Dark }

enum class AppLanguage(val label: String) { Arabic("العربية"), English("English"), French("Français") }

enum class TafsirSize(val text: Int, val line: Int) { Small(17, 34), Normal(19, 38), Large(23, 46), Largest(28, 54) }

/** A mark on an ayah, or on a whole page when [ayah] is null. Ayah numbers differ between riwayat, so it keeps its own. */
data class Bookmark(val page: Int, val ayah: Ayah?, val riwayah: Riwayah)

class Account(val name: String, val provider: String)

/**
 * What the app remembers for the user. Features read and change it here and never touch the storage,
 * so the storage can be replaced without changing a screen.
 */
@Stable
class UserData(private val store: Store) {
    var welcomed by saved("welcomed", false, { it == "true" })
    var riwayah by saved("riwayah", Riwayah.Hafs, { name -> Riwayah.entries.find { it.name == name } }, { it.name })
    var page by saved("page", 1, { text -> text.toIntOrNull()?.takeIf { it in 1..MUSHAF_PAGES } })
    var appearance by saved("appearance", Appearance.Auto, { name -> Appearance.entries.find { it.name == name } }, { it.name })
    var language by saved("language", AppLanguage.Arabic, { name -> AppLanguage.entries.find { it.name == name } }, { it.name })
    var tafsirSize by saved("tafsirSize", TafsirSize.Normal, { name -> TafsirSize.entries.find { it.name == name } }, { it.name })
    var tafsir by saved("tafsir", Tafsirs.first().id, { id -> id.takeIf { Tafsirs.any { t -> t.id == id } } })
    var reciter by saved("reciter", Reciters.first().id, { id -> id.takeIf { Reciters.any { r -> r.id == id } } })
    var speed by saved("speed", 1f, { it.toFloatOrNull() })
    var searches by saved("searches", emptyList<String>(), { it.lines().filter(String::isNotBlank) }, { it.joinToString("\n") })
    var plans by saved("plans", emptyList(), ::readPlans, ::writePlans)
    var onPhone by saved("onPhone", BundledDownloads, { it.lines().toSet() }, { it.joinToString("\n") })

    var bookmarks by saved("bookmarks", emptyList(), ::readBookmarks, { list -> list.joinToString("\n") { "${it.riwayah.name},${it.page},${it.ayah?.surah ?: ""},${it.ayah?.number ?: ""}" } })
        private set

    /** The example account of the design, until ticket 804 decides how progress is saved. */
    var account by mutableStateOf<Account?>(null)

    fun bookmark(page: Int, ayah: Ayah? = null) = bookmarks.find { it.page == page && it.ayah == ayah }

    /** Returns true when the mark was added and false when it was removed. */
    fun toggleBookmark(page: Int, ayah: Ayah? = null): Boolean {
        val old = bookmark(page, ayah)
        bookmarks = if (old != null) bookmarks - old else bookmarks + Bookmark(page, ayah, riwayah)
        return old == null
    }

    fun remove(bookmark: Bookmark) { bookmarks = bookmarks - bookmark }

    fun remember(words: String) { searches = (listOf(words) + (searches - words)).take(6) }

    private fun <T> saved(key: String, default: T, read: (String) -> T?, write: (T) -> String = { it.toString() }) = Saved(key, default, read, write)

    private inner class Saved<T>(private val key: String, default: T, read: (String) -> T?, private val write: (T) -> String) {
        private val state = mutableStateOf(store.read(key)?.let(read) ?: default)
        operator fun getValue(owner: Any?, property: KProperty<*>): T = state.value
        operator fun setValue(owner: Any?, property: KProperty<*>, value: T) {
            if (value == state.value) return
            state.value = value
            store.write(key, write(value))
        }
    }
}

private fun readBookmarks(text: String): List<Bookmark> = text.lines().mapNotNull { line ->
    val part = line.split(',')
    val riwayah = Riwayah.entries.find { it.name == part[0] } ?: return@mapNotNull null
    val page = part.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..MUSHAF_PAGES } ?: return@mapNotNull null
    val surah = part.getOrNull(2)?.toIntOrNull()?.takeIf { it in 1..114 }
    val ayah = part.getOrNull(3)?.toIntOrNull()?.takeIf { surah != null && it in 1..surah(surah).ayat }
    Bookmark(page, if (surah != null && ayah != null) Ayah(surah, ayah) else null, riwayah)
}
