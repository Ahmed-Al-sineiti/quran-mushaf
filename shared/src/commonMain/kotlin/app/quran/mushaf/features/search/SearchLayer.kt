package app.quran.mushaf.features.search

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Hit
import app.quran.mushaf.data.Juzs
import app.quran.mushaf.data.MUSHAF_PAGES
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.surah
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.SearchField
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.SurahName
import app.quran.mushaf.design.about
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_number
import app.quran.mushaf.resources.ayat_with_word
import app.quran.mushaf.resources.count_ayat
import app.quran.mushaf.resources.icon_close_linear
import app.quran.mushaf.resources.in_mushaf
import app.quran.mushaf.resources.in_rest
import app.quran.mushaf.resources.in_this_page
import app.quran.mushaf.resources.juz_number
import app.quran.mushaf.resources.name_page
import app.quran.mushaf.resources.number_nothing
import app.quran.mushaf.resources.page_number
import app.quran.mushaf.resources.place_page
import app.quran.mushaf.resources.search_close
import app.quran.mushaf.resources.search_empty
import app.quran.mushaf.resources.search_hint
import app.quran.mushaf.resources.search_instead
import app.quran.mushaf.resources.search_nothing
import app.quran.mushaf.resources.search_recent
import app.quran.mushaf.resources.surah
import app.quran.mushaf.resources.surah_name
import app.quran.mushaf.resources.surah_number
import app.quran.mushaf.resources.word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext

/** O1. Opens over the mushaf or the index with the keyboard ready. */
@Composable
fun SearchLayer(state: SearchState, user: UserData, text: MushafText?, onOpen: (page: Int, ayah: Ayah?) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val results by produceState<Results>(Results.Recent, state.query, text) {
        val index = state.index
        if (index != null && text != null) {
            if (state.query.isNotBlank()) delay(120)
            value = withContext(Dispatchers.Default) { search(index, state.query, text.page(user.page)) }
        }
    }
    fun go(page: Int, ayah: Ayah? = null, recent: String) {
        user.remember(recent)
        onOpen(page, ayah)
    }
    Box(Modifier.fillMaxSize().background(colors.surfaceScrim).pointerInput(Unit) { detectTapGestures { state.close() } }, Alignment.TopCenter) {
        Column(Modifier.widthIn(max = MaxWidth).topInset().bottomInset().padding(horizontal = Space.s16)) {
            Row(Modifier.padding(top = Space.s2, bottom = Space.s10), Arrangement.spacedBy(Space.s8), Alignment.CenterVertically) {
                SearchField(state.query, { state.query = it }, str(Res.string.search_hint), Modifier.weight(1f), Modifier.focusRequester(focus))
                IconButton(Res.drawable.icon_close_linear, str(Res.string.search_close), state::close)
            }
            LazyColumn(Modifier.fillMaxWidth().padding(bottom = Space.s10).clip(CardShape).background(colors.surfaceSheet).pointerInput(Unit) { detectTapGestures {} }, contentPadding = PaddingValues(horizontal = Space.s18, vertical = Space.s8)) {
                when (val found = results) {
                    Results.Recent -> recent(user, state, ::go)
                    is Results.Number -> number(found.value, user.page, ::go)
                    is Results.Found -> found(found, state.query, ::go)
                    is Results.Nothing -> nothing(found.instead) { state.query = it }
                }
            }
        }
    }
}

private typealias Go = (page: Int, ayah: Ayah?, recent: String) -> Unit

/** A recent search is kept as its kind and its value: w for words, p for a page, s for a surah. */
private fun LazyListScope.recent(user: UserData, state: SearchState, go: Go) {
    item { Heading(if (user.searches.isEmpty()) str(Res.string.search_empty) else str(Res.string.search_recent)) }
    items(user.searches) { saved ->
        val value = saved.drop(2)
        val number = value.toIntOrNull() ?: 1
        when (saved.take(1)) {
            "p" -> Line({ Label(str(Res.string.page_number, value.arabic()), type.mushafL) }, surahAt(number).name) { go(number, null, saved) }
            "s" -> Line({ SurahName(number, 25.sp) }, str(Res.string.page_number, surah(number).page.arabic())) { go(surah(number).page, null, saved) }
            else -> Line({ Label(value, type.titleM) }, str(Res.string.word), type.bodyS) { state.query = value }
        }
    }
}

private fun LazyListScope.number(n: Int, page: Int, go: Go) {
    val here = surahAt(page)
    val some = n in 1..MUSHAF_PAGES
    if (!some) item { Heading(str(Res.string.number_nothing)) }
    if (some) item { Line({ Label(str(Res.string.page_number, n.arabic()), type.mushafL) }, str(Res.string.surah_name, surahAt(n).name)) { go(n, null, "p:$n") } }
    if (n in 1..here.ayat) item { AyahLine(Ayah(here.number, n), go) }
    if (n in 1..30) item { Line({ Label(str(Res.string.juz_number, n.arabic()), type.mushafL) }, str(Res.string.page_number, Juzs[n - 1].page.arabic())) { go(Juzs[n - 1].page, null, "p:${Juzs[n - 1].page}") } }
    if (n in 1..114) item { Line({ SurahName(n, 25.sp) }, str(Res.string.surah_number, n.arabic(), surah(n).page.arabic())) { go(surah(n).page, null, "s:$n") } }
}

@Composable
private fun AyahLine(ayah: Ayah, go: Go) {
    val page = LocalPages.current(ayah)
    Line({ Label(str(Res.string.ayah_number, ayah.number.arabic()), type.mushafL) }, str(Res.string.name_page, surah(ayah.surah).name, page.arabic())) { go(page, ayah, "p:$page") }
}

/** Where an ayah is. Given by the app, which holds the text. */
val LocalPages = staticCompositionLocalOf<(Ayah) -> Int> { { 1 } }

private fun LazyListScope.found(found: Results.Found, query: String, go: Go) {
    if (found.surahs.isNotEmpty()) item { Heading(str(Res.string.surah)) }
    items(found.surahs) { surah ->
        Row(Modifier.fillMaxWidth().press { go(surah.page, null, "s:${surah.number}") }.heightIn(min = 72.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                SurahName(surah.number, 28.sp)
                Label(surah.about(), type.mushafXs, colors.textSecondary)
            }
            Label(str(Res.string.page_number, surah.page.arabic()), type.mushafS, colors.textSecondary)
        }
    }
    val hits: LazyListScope.(List<Hit>) -> Unit = { list ->
        items(list) { hit -> HitRow(hit) { go(hit.verse.page, hit.verse.ayah, "w:${query.trim()}") } }
    }
    if (found.surahs.isNotEmpty()) {
        val all = found.here + found.rest
        if (all.isNotEmpty()) item { Heading(str(Res.string.ayat_with_word), count(Res.string.count_ayat, all.size)) }
        hits(all)
    } else {
        if (found.here.isNotEmpty()) item { Heading(str(Res.string.in_this_page), count(Res.string.count_ayat, found.here.size)) }
        hits(found.here)
        if (found.rest.isNotEmpty()) item { Heading(if (found.here.isEmpty()) str(Res.string.in_mushaf) else str(Res.string.in_rest), count(Res.string.count_ayat, found.rest.size)) }
        hits(found.rest)
    }
}

private fun LazyListScope.nothing(instead: List<Pair<String, Int>>, onTry: (String) -> Unit) {
    item {
        Column(Modifier.padding(top = Space.s14, bottom = Space.s8)) {
            Label(str(Res.string.search_nothing), type.headingS)
            if (instead.isNotEmpty()) Label(str(Res.string.search_instead), type.bodyM, colors.textSecondary)
        }
    }
    items(instead) { (word, count) -> Line({ Label(word, type.titleM) }, count(Res.string.count_ayat, count)) { onTry(word) } }
}

@Composable
private fun Heading(text: String, value: String = "") = Row(Modifier.fillMaxWidth().padding(top = Space.s8, bottom = Space.s2), Arrangement.SpaceBetween) {
    Label(text, type.captionM, colors.textSecondary)
    Label(value, type.captionM, colors.textSecondary)
}

@Composable
private fun Line(title: @Composable () -> Unit, note: String, noteStyle: TextStyle = type.mushafS, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = Size.s60), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        title()
        Label(note, noteStyle, colors.textSecondary)
    }
    Divider()
}

/** The words that match, with a few before and after them. */
@Composable
private fun HitRow(hit: Hit, onClick: () -> Unit) {
    val from = (hit.first - 3).coerceAtLeast(0)
    val to = (hit.last + 3).coerceAtMost(hit.words.lastIndex)
    val lead = if (from > 0) 1 else 0
    val text = (if (from > 0) "… " else "") + hit.words.subList(from, to + 1).joinToString(" ") + if (to < hit.words.lastIndex) " …" else ""
    Column(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = 72.dp), Arrangement.Center) {
        QuranText(text, maxLines = 1, marked = (hit.first - from + lead..hit.last - from + lead).toSet())
        Label(str(Res.string.place_page, surah(hit.verse.ayah.surah).name, hit.verse.ayah.number.arabic(), hit.verse.page.arabic()), type.mushafXs, colors.textSecondary)
    }
    Divider()
}
