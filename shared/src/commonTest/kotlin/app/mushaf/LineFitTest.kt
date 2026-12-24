package app.mushaf

import app.mushaf.ui.fitLine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LineFitTest {
    private fun end(widths: FloatArray, x: FloatArray, scale: Float) = (x.last() + widths.last()) * scale

    @Test fun aLineAlmostFullOpensItsSpaces() {
        val widths = floatArrayOf(30f, 30f, 30f)
        val fit = fitLine(widths, space = 2f, width = 100f)
        assertEquals(1f, fit.scale)
        assertEquals(100f, end(widths, fit.x, fit.scale), .01f)
    }

    @Test fun aLineTooWideIsNarrowedToTheWidth() {
        val widths = floatArrayOf(60f, 60f)
        val fit = fitLine(widths, space = 5f, width = 100f)
        assertTrue(fit.scale < 1f)
        assertEquals(100f, end(widths, fit.x, fit.scale), .01f)
    }

    @Test fun aShortLineStaysCentred() {
        val fit = fitLine(floatArrayOf(20f, 20f), space = 2f, width = 100f)
        assertEquals(29f, fit.x.first(), .01f)
    }
}
