package app.quran.mushaf.mushaf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import app.quran.mushaf.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.MissingResourceException

/** A shape of the print, ready to be drawn in any colour. */
class Ink(val area: Rect, val line: Int, val paths: List<Path>)

/** The drawing of one page. Its lines are where the print has them: [line] says where the middle of each one is. */
class PageInk(
    val words: List<Ink>,
    /** The number of each ayah, without the sign around it, which is drawn as in the design. In the order of the page. */
    val ends: List<Ink>,
    val names: List<Ink>,
    val basmalahs: List<Ink>,
    /** Quarter and prostration signs. */
    val signs: List<Ink>,
    /** Where the print has the whole sign of each ayah. */
    val signAreas: List<Rect>,
    val lineSpacing: Float,
    private val firstLine: Float,
) {
    /** The text block, without the margins of the paper. */
    val block: Rect = (words.map { it.area } + signAreas).reduce { a, b -> Rect(minOf(a.left, b.left), minOf(a.top, b.top), maxOf(a.right, b.right), maxOf(a.bottom, b.bottom)) }

    fun line(number: Int): Float = firstLine + number * lineSpacing

    companion object {
        /** Null while it is being read, and [PageDrawing.Missing] when the page is not in the app. */
        suspend fun load(page: Int): PageDrawing = withContext(Dispatchers.Default) {
            val bytes = try {
                Res.readBytes("files/pages/${page.toString().padStart(3, '0')}.qvp")
            } catch (_: MissingResourceException) {
                return@withContext PageDrawing.Missing
            }
            PageDrawing.Ready(of(readPageFile(bytes)))
        }

        fun of(file: PageFile): PageInk {
            fun inks(shapes: List<PageShape>) = shapes.map { Ink(Rect(it.left, it.top, it.right, it.bottom), it.line, file.paths(it)) }
            fun shapes(vararg kinds: Int) = file.decorations.filter { it.kind in kinds }.sortedWith(compareBy({ it.line }, { -it.right }))
            fun decorations(vararg kinds: Int) = inks(shapes(*kinds))
            val ends = shapes(PageShape.AYAH_END)
            // The print is not perfectly even, so the first line is placed by the average of all the lines of text.
            val lines = file.words.map { it.line }.distinct()
            val first = lines.map { file.lineCentres[it] - it * file.lineSpacing }.average().toFloat()
            return PageInk(
                inks(file.words), ends.map { file.number(it) }, decorations(PageShape.SURAH_NAME), decorations(PageShape.BASMALAH),
                decorations(PageShape.QUARTER, PageShape.SAJDAH), ends.map { Rect(it.left, it.top, it.right, it.bottom) }, file.lineSpacing, first,
            )
        }
    }
}

sealed interface PageDrawing {
    data object Missing : PageDrawing
    class Ready(val ink: PageInk) : PageDrawing
}

@Composable
fun pageDrawing(page: Int): State<PageDrawing?> = produceState<PageDrawing?>(null, page) { value = PageInk.load(page) }

/**
 * The outlines of a shape in as few paths as possible. An outline is filled by the even-odd rule, so two of them
 * share a path only when they do not touch. Otherwise the place where they meet would become a hole.
 */
private fun PageFile.paths(shape: PageShape): List<Path> {
    class Group(val path: Path, val areas: MutableList<Rect>)

    val groups = mutableListOf<Group>()
    for (i in shape.firstOutline until shape.firstOutline + shape.outlines) {
        val area = areaOf(i) ?: continue
        val group = groups.firstOrNull { group -> group.areas.none { it.overlaps(area) } }
            ?: Group(Path().apply { fillType = PathFillType.EvenOdd }, mutableListOf()).also { groups += it }
        group.areas += area
        add(i, group.path)
    }
    return groups.map { it.path }
}

private const val NUMBERS = 8

private fun PageFile.number(sign: PageShape): Ink {
    val outline = (sign.firstOutline until sign.firstOutline + sign.outlines).first { outlines[it * NUMBERS + 4] and 0xff == PageShape.NUMBER }
    return Ink(checkNotNull(areaOf(outline)), sign.line, listOf(Path().apply { fillType = PathFillType.EvenOdd }.also { add(outline, it) }))
}

/** The points of a curve surround it, so this is never smaller than the outline. */
private fun PageFile.areaOf(outline: Int): Rect? {
    var left = Float.MAX_VALUE
    var top = Float.MAX_VALUE
    var right = -Float.MAX_VALUE
    var bottom = -Float.MAX_VALUE
    walk(outline) { _, at, count ->
        for (i in at until at + count step 2) {
            left = minOf(left, points[i])
            right = maxOf(right, points[i])
            top = minOf(top, points[i + 1])
            bottom = maxOf(bottom, points[i + 1])
        }
    }
    return if (left > right) null else Rect(left, top, right, bottom)
}

private fun PageFile.add(outline: Int, path: Path) = walk(outline) { command, at, _ ->
    val p = points
    when (command) {
        0 -> path.moveTo(p[at], p[at + 1])
        1 -> path.lineTo(p[at], p[at + 1])
        2 -> path.quadraticTo(p[at], p[at + 1], p[at + 2], p[at + 3])
        3 -> path.cubicTo(p[at], p[at + 1], p[at + 2], p[at + 3], p[at + 4], p[at + 5])
        4 -> path.close()
    }
}

/** Gives each command of an outline, with the place and the count of its numbers. */
private inline fun PageFile.walk(outline: Int, step: (command: Int, at: Int, count: Int) -> Unit) {
    val first = outlines[outline * NUMBERS]
    var at = outlines[outline * NUMBERS + 2]
    for (i in first until first + outlines[outline * NUMBERS + 1]) {
        val command = commands[i].toInt()
        val count = if (command == 4) 0 else maxOf(1, command) * 2
        step(command, at, count)
        at += count
    }
}
