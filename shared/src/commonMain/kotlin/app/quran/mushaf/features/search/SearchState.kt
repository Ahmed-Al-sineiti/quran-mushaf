package app.quran.mushaf.features.search

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.data.Hit
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.SearchIndex
import app.quran.mushaf.data.Surah
import app.quran.mushaf.data.numberIn

/** The search layer: what is typed and what was found. */
@Stable
class SearchState {
    var open by mutableStateOf(false)
        private set
    var query by mutableStateOf("")
    var text: MushafText? = null
    internal val index by lazy { text?.let(::SearchIndex) }

    fun show() {
        query = ""
        open = true
    }

    fun close() { open = false }
}

/** What the search shows for a query. */
internal sealed interface Results {
    data object Recent : Results
    class Number(val value: Int) : Results
    class Found(val surahs: List<Surah>, val here: List<Hit>, val rest: List<Hit>) : Results
    class Nothing(val instead: List<Pair<String, Int>>) : Results
}

internal fun search(index: SearchIndex, query: String, page: MushafPage): Results {
    if (query.isBlank()) return Results.Recent
    numberIn(query)?.let { return Results.Number(it) }
    val surahs = index.surahs(query)
    val hits = index.find(query)
    if (surahs.isEmpty() && hits.isEmpty()) {
        val words = query.trim().split(' ').filter { it.length > 2 }.distinct()
        return Results.Nothing(if (words.size < 2) emptyList() else words.map { it to index.find(it).size }.filter { it.second > 0 }.take(3))
    }
    val shown = page.lines.filterIsInstance<PageLine.Words>().flatMap { line -> line.words.map { it.ayah } }.toSet()
    val (here, rest) = hits.partition { it.verse.ayah in shown }
    return Results.Found(surahs, here, rest)
}
