package app.quran.mushaf.features.qiraat

import kotlin.test.Test
import kotlin.test.assertEquals

/** A page of 570 whose card leaves 400 to see. It scrolls 190: what is hidden, the space before the page and 8 after it. */
class PageScrollTest {
    private val page = PageScroll(room = 400f, max = 190f, top = 76f, bottom = 56f, ramp = 56f)

    @Test
    fun fadesLeaveAtTheEnds() {
        assertEquals(0f, page.topFade(0f))
        assertEquals(0.5f, page.topFade(28f))
        assertEquals(1f, page.topFade(56f))
        assertEquals(1f, page.bottomFade(0f))
        assertEquals(0f, page.bottomFade(190f))
    }

    @Test
    fun aWholePageNeitherScrollsNorFades() {
        val whole = PageScroll(room = 600f, max = 0f, top = 76f, bottom = 56f, ramp = 56f)
        assertEquals(0f, whole.topFade(0f))
        assertEquals(0f, whole.bottomFade(0f))
        assertEquals(0f, whole.toShow(540f, 578f, 0f))
    }

    @Test
    fun aClearWordDoesNotMoveThePage() {
        assertEquals(0f, page.toShow(12f, 50f, 0f))
        assertEquals(100f, page.toShow(200f, 238f, 100f))
    }

    @Test
    fun aHiddenWordComesToTheClearPart() {
        assertEquals(86f, page.toShow(392f, 430f, 0f))
        assertEquals(24f, page.toShow(100f, 138f, 150f))
    }

    @Test
    fun theFirstAndLastLinesReachTheEnds() {
        assertEquals(0f, page.toShow(12f, 50f, 190f))
        assertEquals(190f, page.toShow(544f, 582f, 0f))
    }
}
