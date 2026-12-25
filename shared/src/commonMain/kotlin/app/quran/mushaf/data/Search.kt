package app.quran.mushaf.data

/** The letters of a word without vowels and signs, with the shapes of alef and hamza made one. */
fun letters(text: String, longVowels: Boolean = false): String = buildString {
    text.forEach { c ->
        when (c) {
            '\u0671', '\u0623', '\u0625', '\u0622' -> append('ا')
            '\u0670' -> if (longVowels) append('ا')
            '\u0649', '\u0626' -> append('ي')
            '\u0624' -> append('و')
            '\u0629' -> append('ه')
            '\u0621', '\u0640' -> {}
            else -> if (c in '\u0628'..'\u064A' || c == 'ا' || c == ' ') append(c)
        }
    }
}

/** An ayah where the words from [first] to [last] match. */
class Hit(val verse: Verse, val first: Int, val last: Int) {
    val words: List<String> = verse.text.split(' ')
}

/** A simple search over the Hafs text. Ticket 306 puts the prepared index behind [find]. */
class SearchIndex(private val text: MushafText) {
    private class Entry(val verse: Verse, val plain: String, val long: String)

    private val entries by lazy { text.ayat.map { Entry(it, letters(it.text), letters(it.text, longVowels = true)) } }

    fun find(query: String): List<Hit> {
        val wanted = letters(query).trim()
        if (wanted.length < 2) return emptyList()
        return entries.mapNotNull { entry ->
            val line = if (entry.plain.contains(wanted)) entry.plain else if (entry.long.contains(wanted)) entry.long else return@mapNotNull null
            val at = line.indexOf(wanted)
            val first = line.substring(0, at).count { it == ' ' }
            Hit(entry.verse, first, first + wanted.count { it == ' ' })
        }
    }

    fun surahs(query: String): List<Surah> {
        val wanted = letters(query).trim().removePrefix("سوره ").trim()
        if (wanted.length < 2) return emptyList()
        return Surahs.filter { letters(it.name).contains(wanted) }
    }
}

/** Arabic and Latin digits both give a number. */
fun numberIn(query: String): Int? = query.trim().map { if (it in '٠'..'٩') '0' + (it - '٠') else it }.joinToString("").toIntOrNull()
