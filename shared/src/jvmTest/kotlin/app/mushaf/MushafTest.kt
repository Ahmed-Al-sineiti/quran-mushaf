package app.mushaf

import app.mushaf.resources.Res
import app.mushaf.text.Line
import app.mushaf.text.Mushaf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class MushafTest {
    private val mushaf = runBlocking { Mushaf(Res.readBytes("files/mushaf/hafs.txt")) }
    private val pages = (1..mushaf.pageCount).map(mushaf::page)

    @Test fun everyPageOfTheMadinahMushafIsThere() = assertEquals(604, mushaf.pageCount)

    @Test fun everyPageHasFifteenLines() =
        assertEquals(emptyList(), pages.filter { it.number > 2 && it.lines.size != 15 }.map { it.number })

    @Test fun hafsHasAllItsAyahs() {
        val ends = pages.flatMap { it.lines }.filterIsInstance<Line.Words>().flatMap { it.words }.filter { it.endsAyah }
        assertEquals(6236, ends.size)
        assertEquals(286, ends.last { it.surah == 2 }.ayah)
        assertEquals(6236, ends.distinctBy { it.surah to it.ayah }.size)
    }

    @Test fun theBasmalaIsFourWordsBeforeEverySurahButTwo() {
        val lines = pages.flatMap { it.lines }.filterIsInstance<Line.Basmala>()
        assertEquals(112, lines.size)
        assertEquals(4, lines.first().words.size)
    }

    @Test fun everySurahOpensOnceInOrder() =
        assertEquals((1..114).toList(), pages.flatMap { it.lines }.filterIsInstance<Line.SurahName>().map { it.surah })
}
