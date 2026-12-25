package app.quran.mushaf.data

import app.quran.mushaf.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Ayah(val surah: Int, val number: Int)

/** One word of a page line. [ends] is set on the last word of an ayah. */
class Word(val text: String, val ayah: Ayah, val index: Int, val ends: Boolean)

sealed interface PageLine {
    class Title(val surah: Int) : PageLine
    data object Basmalah : PageLine
    class Words(val words: List<Word>) : PageLine
}

class MushafPage(val number: Int, val lines: List<PageLine>)

/** The text of Hafs, read once from the published file and never changed. */
class MushafText private constructor(private val pages: List<List<String>>) {
    /** Pages are cut into words when they are asked for, so opening the app stays light. */
    fun page(number: Int): MushafPage {
        var last: Ayah? = null
        var index = 0
        val lines = pages[number - 1].map { line ->
            when (line[0]) {
                'S' -> PageLine.Title(line.substring(2).trim().toInt())
                'B' -> PageLine.Basmalah
                else -> {
                    val (_, surah, first, text) = line.split(' ', limit = 4)
                    var ayah = Ayah(surah.toInt(), first.toInt())
                    if (ayah != last) index = wordsBefore(number, ayah)
                    val words = mutableListOf<Word>()
                    text.split(' ').forEach { token ->
                        if (token.startsWith(AYAH_END)) {
                            val end = words.removeLastOrNull()
                            if (end != null) words += Word(end.text, end.ayah, end.index, ends = true)
                            ayah = Ayah(ayah.surah, ayah.number + 1)
                            index = 0
                        } else if (token.isNotEmpty()) {
                            words += Word(token, ayah, index++, ends = false)
                        }
                    }
                    last = ayah
                    PageLine.Words(words)
                }
            }
        }
        return MushafPage(number, lines)
    }

    /** The first and the last ayah of a page. */
    fun ayatOf(page: Int): Pair<Ayah, Ayah> {
        val words = page(page).lines.filterIsInstance<PageLine.Words>().flatMap { it.words }
        return words.first().ayah to words.last().ayah
    }

    /** An ayah may begin on the page before. */
    private fun wordsBefore(page: Int, ayah: Ayah): Int {
        if (page == 1) return 0
        var count = 0
        pages[page - 2].filter { it[0] == 'T' }.forEach { line ->
            val (_, surah, first, text) = line.split(' ', limit = 4)
            var number = first.toInt()
            text.split(' ').forEach { token ->
                if (token.startsWith(AYAH_END)) number++
                else if (token.isNotEmpty() && Ayah(surah.toInt(), number) == ayah) count++
            }
        }
        return count
    }

    val ayat: List<Verse> by lazy {
        val verses = ArrayList<Verse>(6236)
        val text = StringBuilder()
        var start = 0
        pages.forEachIndexed { page, lines ->
            lines.forEach { line ->
                if (line[0] == 'T') {
                    val (_, surah, first, words) = line.split(' ', limit = 4)
                    var number = first.toInt()
                    words.split(' ').forEach { token ->
                        if (token.startsWith(AYAH_END)) {
                            verses += Verse(Ayah(surah.toInt(), number++), start + 1, text.toString())
                            text.clear()
                        } else if (token.isNotEmpty()) {
                            if (text.isEmpty()) start = page else text.append(' ')
                            text.append(token)
                        }
                    }
                }
            }
        }
        verses
    }

    fun verse(ayah: Ayah): Verse = ayat[Surahs.take(ayah.surah - 1).sumOf { it.ayat } + ayah.number - 1]

    companion object {
        private const val AYAH_END = '\u06DD'

        fun parse(text: String): MushafText {
            val pages = ArrayList<MutableList<String>>(MUSHAF_PAGES)
            text.lineSequence().forEach { line ->
                if (line.startsWith("P ")) pages += ArrayList<String>(15) else if (line.isNotBlank()) pages.last() += line
            }
            return MushafText(pages)
        }

        suspend fun load(): MushafText = withContext(Dispatchers.Default) { parse(Res.readBytes("files/mushaf/hafs.txt").decodeToString()) }
    }
}

/** A whole ayah and the page it starts on. */
class Verse(val ayah: Ayah, val page: Int, val text: String) {
    /** With the sign that ends the ayah and its number, as the mushaf writes them. */
    val numbered: String get() = text + " ۝" + ayah.number.toString().map { '٠' + (it - '0') }.joinToString("")

    val wordCount: Int get() = text.count { it == ' ' } + 1

    fun opening(words: Int): Opening {
        val all = text.split(' ').filter { it != QUARTER_SIGN }
        return Opening(all.take(words).joinToString(" "), all.size > words)
    }
}

/** The first words of an ayah, as the source writes them, and whether the ayah goes on after them. */
class Opening(val text: String, val goesOn: Boolean) {
    companion object { val None = Opening("", false) }
}

/** Stands before the first word of a quarter of a hizb. */
const val QUARTER_SIGN = "\u06DE"
