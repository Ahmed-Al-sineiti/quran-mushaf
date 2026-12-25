package app.quran.mushaf.features.qiraat

/**
 * The scrolling of a page that a card partly covers, in pixels. [room] is what shows between the tabs and the card, and
 * [max] the furthest scroll. The words fade over [top] under the tabs and over [bottom] above the card. A fade grows
 * with the first [ramp] of the scroll and leaves with the last, so the first and last lines are always clear.
 */
internal class PageScroll(private val room: Float, private val max: Float, private val top: Float, private val bottom: Float, private val ramp: Float) {
    fun topFade(scroll: Float): Float = part(scroll)
    fun bottomFade(scroll: Float): Float = part(max - scroll)
    private fun part(way: Float) = (way / ramp).coerceIn(0f, 1f)

    /** The scroll that shows what lies between [from] and [to] in the clear part. It stays at [now] when it is clear already. */
    fun toShow(from: Float, to: Float, now: Float): Float {
        val above = from - now < top * topFade(now)
        val below = to - now > room - bottom * bottomFade(now)
        val start = from - top
        return when {
            above -> start
            below -> minOf(to - room + bottom, start)
            else -> now
        }.coerceIn(0f, max)
    }
}
