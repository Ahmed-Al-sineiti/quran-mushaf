package app.quran.mushaf.mushaf

import androidx.compose.ui.graphics.ImageBitmap

/** One page file of quran-engine, as it is read: outlines, and what each of them belongs to. Lengths are in the units of the print. */
class PageFile(
    val commands: ByteArray,
    val points: FloatArray,
    /** Eight numbers for each outline: first command, commands, first point, points, what it is, and three that are not used here. */
    val outlines: IntArray,
    val words: List<PageShape>,
    val decorations: List<PageShape>,
    val lineSpacing: Float,
    /** The middle of each printed line, from the first. */
    val lineCentres: List<Float>,
)

/** A word, or a decoration of the given [kind]. [line] counts from 0. */
class PageShape(
    val kind: Int, val surah: Int, val ayah: Int, val line: Int,
    val left: Float, val top: Float, val right: Float, val bottom: Float,
    val firstOutline: Int, val outlines: Int,
) {
    companion object {
        const val WORD = -1
        const val AYAH_END = 0
        const val SURAH_NAME = 1
        const val BASMALAH = 2
        const val QUARTER = 3
        const val SAJDAH = 4

        /** What an outline is, in the first byte of its fifth number: the number inside the sign of an ayah. */
        const val NUMBER = 2
    }
}

expect fun readPageFile(bytes: ByteArray): PageFile

/** A copy of a finished picture in the memory of the graphics. It is made away from the main thread. */
expect fun ImageBitmap.toGraphics(): ImageBitmap

/** Gives the memory of a picture back at once, without waiting for the garbage collector. */
expect fun ImageBitmap.release()
