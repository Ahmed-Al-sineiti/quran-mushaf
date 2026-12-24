package app.mushaf.ui

/** Where the words of a line go. [x] counts from the right edge, before [scale] is applied. */
class LineFit(val scale: Float, val x: FloatArray)

/**
 * Fills the width of the page the way a printed mushaf does: a short line opens its spaces, a long one is
 * narrowed a little. A line too short to be opened without holes, such as the end of a surah, stays centred.
 */
fun fitLine(widths: FloatArray, space: Float, width: Float, centred: Boolean = false): LineFit {
    val words = widths.sum()
    val gaps = widths.size - 1
    val natural = words + space * gaps
    val scale = if (natural > width) width / natural else 1f
    val opens = !centred && gaps > 0 && natural >= width * SHORTEST_OPENED
    val gap = if (opens && scale == 1f) (width - words) / gaps else space
    var x = if (opens || scale < 1f) 0f else (width - natural) / 2
    return LineFit(scale, FloatArray(widths.size) { i -> x.also { x += widths[i] + gap } })
}

private const val SHORTEST_OPENED = .7f
