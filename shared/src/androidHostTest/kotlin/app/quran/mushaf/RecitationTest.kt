package app.quran.mushaf

import app.quran.mushaf.audio.Passage
import app.quran.mushaf.audio.Recitation
import app.quran.mushaf.audio.Repeat
import app.quran.mushaf.audio.Start
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Store
import app.quran.mushaf.data.UserData
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

/** The time line covers what the reader chose, and the two arrows always move by one ayah. */
class RecitationTest {
    private val text = MushafText.parse(File("src/commonMain/composeResources/files/mushaf/hafs.txt").readText())
    private val store = object : Store {
        override fun read(key: String): String? = null
        override fun write(key: String, value: String) = Unit
    }

    /** Time stands still, because nothing runs in a cancelled scope. */
    private val recitation = Recitation(
        CoroutineScope(Job().apply { cancel() }), UserData(store),
        words = { text.verse(it).wordCount }, pageOf = { text.verse(it).page },
        passageOf = { page -> text.ayatOf(page).let { (first, last) -> Passage(first, last) } },
    )

    private fun time(vararg ayat: Ayah) = ayat.sumOf { text.verse(it).wordCount } * 1.1f
    private fun surah(number: Int, ayat: IntRange) = ayat.map { Ayah(number, it) }.toTypedArray()
    private fun check(ayah: Ayah, elapsed: Float, total: Float) {
        assertEquals(ayah, recitation.ayah)
        assertEquals(elapsed, recitation.elapsed, 0.1f)
        assertEquals(total, recitation.total, 0.1f)
    }

    @Test fun aSurahIsOneTimeLine() {
        recitation.play(Ayah(1, 1), Start.Surah)
        check(Ayah(1, 1), 0f, time(*surah(1, 1..7)))
        repeat(2) { recitation.next() }
        check(Ayah(1, 3), time(*surah(1, 1..2)), time(*surah(1, 1..7)))
        recitation.previous()
        check(Ayah(1, 2), time(Ayah(1, 1)), time(*surah(1, 1..7)))
    }

    @Test fun aPageIsOneTimeLineThenTheNextPage() {
        recitation.play(Ayah(2, 6), Start.Page)
        val page = time(*surah(2, 6..16))
        check(Ayah(2, 6), 0f, page)
        repeat(10) { recitation.next() }
        check(Ayah(2, 16), page - time(Ayah(2, 16)), page)
        recitation.next()
        check(Ayah(2, 17), 0f, time(*surah(2, 17..24)))
        recitation.previous()
        check(Ayah(2, 16), page - time(Ayah(2, 16)), page)
    }

    @Test fun aPageOfSeveralSurahsIsReadToItsEnd() {
        recitation.play(Ayah(109, 1), Start.Page)
        val page = time(*surah(109, 1..6), *surah(110, 1..3), *surah(111, 1..5))
        repeat(6) { recitation.next() }
        check(Ayah(110, 1), time(*surah(109, 1..6)), page)
        recitation.previous()
        check(Ayah(109, 6), time(*surah(109, 1..5)), page)
    }

    @Test fun anAyahGoesOnToTheEndOfItsSurah() {
        recitation.play(Ayah(1, 5))
        check(Ayah(1, 5), 0f, time(*surah(1, 5..7)))
        recitation.next()
        check(Ayah(1, 6), time(Ayah(1, 5)), time(*surah(1, 5..7)))
        repeat(2) { recitation.previous() }
        check(Ayah(1, 4), 0f, time(*surah(1, 4..7)))
    }

    @Test fun touchingAnAyahKeepsTheTimeLine() {
        recitation.play(Ayah(1, 1), Start.Surah)
        recitation.jump(Ayah(1, 4))
        check(Ayah(1, 4), time(*surah(1, 1..3)), time(*surah(1, 1..7)))
    }

    @Test fun aRepeatedPartIsTheTimeLine() {
        recitation.play(Ayah(2, 6), Start.Surah)
        recitation.repeat = Repeat.Ayah
        check(Ayah(2, 6), 0f, time(Ayah(2, 6)))
        recitation.next()
        check(Ayah(2, 7), 0f, time(Ayah(2, 7)))
        recitation.from = 7
        recitation.to = 8
        recitation.repeat = Repeat.Range
        recitation.next()
        check(Ayah(2, 8), time(Ayah(2, 7)), time(*surah(2, 7..8)))
        recitation.next()
        check(Ayah(2, 8), time(Ayah(2, 7)), time(*surah(2, 7..8)))
    }
}
