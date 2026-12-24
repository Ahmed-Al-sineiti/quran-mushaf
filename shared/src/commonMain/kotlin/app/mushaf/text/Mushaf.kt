package app.mushaf.text

/** A word as printed, or the ornament that closes an ayah when [endsAyah] is true. */
class Word(val text: String, val surah: Int, val ayah: Int, val endsAyah: Boolean)

sealed interface Line {
    class SurahName(val surah: Int) : Line
    class Basmala(val words: List<String>) : Line
    class Words(val words: List<Word>) : Line
}

class Page(val number: Int, val juz: Int, val lines: List<Line>) {
    /** The surah that opens on this page, or null when the page only continues one. */
    val opens: Int? = lines.firstNotNullOfOrNull { (it as? Line.SurahName)?.surah }
    val surah: Int = opens ?: lines.firstNotNullOf { it as? Line.Words }.words.first().surah
}

/**
 * One riwayah, from the file that tools/build_mushaf.py writes.
 *
 * Only the start of each page is found at opening. A page is decoded when it is asked for, so the whole
 * Quran costs its file size in memory and nothing more.
 */
class Mushaf(private val file: ByteArray) {
    private val starts: IntArray = buildList {
        var lineStart = 0
        for (i in file.indices) {
            if (file[i] != NEW_LINE) continue
            if (file[lineStart] == PAGE) add(lineStart)
            lineStart = i + 1
        }
        add(file.size)
    }.toIntArray()

    val pageCount: Int get() = starts.size - 1

    /** The basmala is the first line of words in every riwayah, so it is read from there and typed nowhere. */
    private val basmala: Line.Basmala by lazy {
        val opening = rows(1).first { it[0] == 'T' }
        Line.Basmala(opening.split(' ').drop(3).filter { it[0] != AYAH_END })
    }

    fun page(number: Int): Page {
        require(number in 1..pageCount) { "page $number" }
        val rows = rows(number)
        val head = rows.first().split(' ')
        return Page(number, juz = head[2].toInt(), lines = rows.drop(1).map(::line))
    }

    private fun rows(number: Int) = file.decodeToString(starts[number - 1], starts[number]).trimEnd().split('\n')

    private fun line(row: String): Line = when (row[0]) {
        'S' -> Line.SurahName(row.substring(2).toInt())
        'B' -> basmala
        else -> {
            val parts = row.split(' ')
            val surah = parts[1].toInt()
            var ayah = parts[2].toInt()
            Line.Words(parts.drop(3).map { text ->
                val ends = text[0] == AYAH_END
                Word(text, surah, ayah, ends).also { if (ends) ayah++ }
            })
        }
    }

    private companion object {
        const val NEW_LINE = '\n'.code.toByte()
        const val PAGE = 'P'.code.toByte()
        const val AYAH_END = '\u06DD'
    }
}
