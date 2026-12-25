package app.quran.mushaf

import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Differences
import app.quran.mushaf.data.Juzs
import app.quran.mushaf.data.MUSHAF_PAGES
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.SearchIndex
import app.quran.mushaf.data.SoundRules
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.dayOf
import app.quran.mushaf.data.letters
import app.quran.mushaf.data.monthLength
import app.quran.mushaf.data.numberIn
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.data.wordOf
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Checks the tables of the app against the text of Hafs. */
class DataTest {
    private val pages by lazy { (1..MUSHAF_PAGES).map(text::page) }

    @Test fun surahsMatchTheText() {
        assertEquals((1..114).toList(), Surahs.map { it.number })
        val counts = text.ayat.groupingBy { it.ayah.surah }.eachCount()
        assertEquals(Surahs.associate { it.number to it.ayat }, counts)
        val titles = pages.flatMap { page -> page.lines.filterIsInstance<PageLine.Title>().map { it.surah to page.number } }.toMap()
        assertEquals(titles, Surahs.associate { it.number to it.page })
        assertEquals(
            pages.mapNotNull { (it.lines.first() as? PageLine.Title)?.surah },
            Surahs.filter { it.startsPage }.map { it.number },
        )
    }

    @Test fun lastPagesMatchTheText() {
        val last = pages.flatMap { page -> page.lines.filterIsInstance<PageLine.Words>().flatMap { it.words }.map { it.ayah.surah to page.number } }.groupBy({ it.first }, { it.second }).mapValues { it.value.max() }
        assertEquals(last, Surahs.associate { it.number to it.lastPage })
    }

    @Test fun pagesOpenWithTheirSurah() = pages.forEach { page ->
        val first = page.lines.firstNotNullOf { line -> (line as? PageLine.Title)?.surah ?: (line as? PageLine.Words)?.words?.first()?.ayah?.surah }
        assertEquals(first, surahAt(page.number).number, "page ${page.number}")
    }

    @Test fun juzsAreWhereTheirAyahIs() {
        assertEquals(30, Juzs.size)
        Juzs.forEach { assertEquals(it.page, text.verse(Ayah(it.surah, it.ayah)).page, "juz ${it.number}") }
    }

    /** The words of the pages, joined again, are the ayat with nothing lost or moved. */
    @Test fun pagesAndAyatHoldTheSameWords() {
        val words = pages.flatMap { page -> page.lines.filterIsInstance<PageLine.Words>().flatMap { it.words } }
        assertEquals(text.ayat.flatMap { verse -> verse.text.split(' ').mapIndexed { i, word -> Triple(verse.ayah, i, word) } }, words.map { Triple(it.ayah, it.index, it.text) })
        assertEquals(6236, words.count { it.ends })
    }

    @Test fun everyDifferenceIsOneWordOfItsAyah() = (Differences + SoundRules).forEach { difference ->
        val words = text.verse(difference.ayah).text.split(' ')
        assertEquals(1, words.indices.count { difference.isWord(words[it], it) }, "${difference.ayah} ${difference.letters}")
        assertTrue(text.verse(difference.ayah).text.wordOf(difference) in words)
    }

    @Test fun searchFindsWordsWithoutVowels() {
        val index = SearchIndex(text)
        val hit = index.find("الحمد لله رب العالمين").first()
        assertEquals(Ayah(1, 2), hit.verse.ayah)
        assertEquals(0 to 3, hit.first to hit.last)
        assertEquals(listOf(2), index.surahs("سورة البقرة").map { it.number })
        assertTrue(index.find("ا").isEmpty())
        assertEquals(letters("إيمان"), letters("ايمان"))
        assertEquals(255, numberIn("٢٥٥"))
    }

    @Test fun daysFollowTheCalendar() = (-800..60000).forEach { number ->
        val real = LocalDate.ofEpochDay(number.toLong())
        val day = Day(number)
        assertEquals(Triple(real.year, real.monthValue, real.dayOfMonth), Triple(day.date.year, day.date.month, day.date.day))
        assertEquals(day, dayOf(real.year, real.monthValue, real.dayOfMonth))
        assertEquals(real.dayOfWeek.value.let { (it + 1) % 7 }, day.weekday)
        assertEquals(real.lengthOfMonth(), monthLength(real.year, real.monthValue))
    }

    private companion object {
        val text by lazy { MushafText.parse(File("src/commonMain/composeResources/files/mushaf/hafs.txt").readText()) }
    }
}
