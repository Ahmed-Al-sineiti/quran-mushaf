package app.quran.mushaf.mushaf

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import app.quran.mushaf.design.BandColors

/**
 * Surah Title Band in Figma, without the name. The ornaments keep their size at the two ends, and only the plate
 * between them grows on a wider screen. The numbers are those of the design, where the band is 361 by [HEIGHT].
 */
internal class SurahBand {
    private val stems = path("M72 18.96C66 17.46 63 12.96 59 8.46M59 8.46C55 3.96 48 3.46 46.5 7.46C45.39 10.66 48.79 12.36 50.59 10.16M59 8.46C64 6.96 68 4.96 71 0.46M0 18.96C4 17.46 6 12.96 10 8.46M10 8.46C14 3.96 21 3.46 22.5 7.46C23.6 10.66 20.19 12.36 18.39 10.16M10 8.46C7 6.46 5 4.46 4 0.46M53 4.26C48 -0.03 41 -0.83 34.5 0.76C28 -0.83 21 -0.03 16 4.26")
    private val leaves = path("M63.45 14.59C65.53 11.4 70.13 10.4 73.13 11.61C69.71 14.56 66.21 16.29 63.45 14.59ZM60.45 8.19C59.12 5.36 61.67 2.72 65.04 2.13C64.55 5.1 62.92 7.38 60.45 8.19ZM67.45 4.59C68.87 1.55 72.96 -0.27 75.9 0.03C73.21 3.19 70.27 5.38 67.45 4.59ZM5.96 14.19C4.37 16.51 1.59 15.53 0 12.98C2.3 12.09 4.51 12.43 5.96 14.19ZM44.45 1.29C43.91 4.35 40.76 6.42 38.12 6.33C39.77 3.11 41.86 0.81 44.45 1.29ZM23.45 1.29C26.37 0.23 29.15 2.96 29.79 6.33C26.71 5.58 24.33 3.77 23.45 1.29ZM58.45 9.69C58.21 12.28 55.25 12.79 52.55 11.48C54.21 9.78 56.39 9.11 58.45 9.69ZM9.46 9.69C11.81 8.6 14.43 9.7 15.35 11.48C12.42 11.99 9.99 11.77 9.46 9.69Z")
    private val petalsBehind = path("M16.25 13.55C18.55 11.91 21.37 12.69 23.27 16.46C19.26 17.79 16.72 16.34 16.25 13.55ZM13.54 16.26C16.33 16.73 17.78 19.27 16.45 23.28C12.68 21.38 11.9 18.56 13.54 16.26ZM9.72 16.26C11.36 18.56 10.58 21.38 6.81 23.28C5.48 19.27 6.93 16.73 9.72 16.26ZM7.01 13.55C6.54 16.34 4.01 17.79 0 16.46C1.89 12.69 4.71 11.91 7.01 13.55ZM7.01 9.73C4.71 11.37 1.89 10.59 0 6.82C4.01 5.49 6.54 6.94 7.01 9.73ZM9.72 7.02C6.93 6.55 5.48 4.01 6.81 0C10.58 1.89 11.36 4.72 9.72 7.02ZM13.54 7.02C11.9 4.72 12.68 1.89 16.45 0C17.78 4.01 16.33 6.55 13.54 7.02ZM16.25 9.73C16.72 6.94 19.26 5.49 23.27 6.82C21.37 10.59 18.55 11.37 16.25 9.73Z")
    private val petals = path("M13.39 10.8C14.89 7.9 18.39 7.47 21.59 10.8C18.39 14.13 14.89 13.7 13.39 10.8ZM12.63 12.64C15.74 11.65 18.52 13.82 18.43 18.44C13.81 18.53 11.64 15.75 12.63 12.64ZM10.79 13.39C13.69 14.89 14.13 18.4 10.79 21.6C7.45 18.4 7.89 14.89 10.79 13.39ZM8.95 12.64C9.94 15.75 7.77 18.53 3.15 18.44C3.06 13.82 5.84 11.65 8.95 12.64ZM8.2 10.8C6.7 13.7 3.2 14.14 0 10.8C3.2 7.47 6.7 7.9 8.2 10.8ZM8.95 8.96C5.84 9.95 3.06 7.78 3.15 3.16C7.77 3.07 9.94 5.85 8.95 8.96ZM10.79 8.2C7.89 6.7 7.45 3.2 10.79 0C14.13 3.2 13.69 6.7 10.79 8.2ZM12.63 8.96C11.64 5.85 13.81 3.07 18.43 3.16C18.52 7.78 15.74 9.95 12.63 8.96Z")

    /** The left end of the plate, from its top to its bottom. The right one is its mirror. */
    private val plateEnd = path("M28 0C26.24 0.06 24.55 0.7 23.19 1.82C21.84 2.94 20.89 4.48 20.5 6.2C18.6 5.86 16.64 6.22 14.99 7.21C13.33 8.21 12.09 9.76 11.5 11.6C10.05 11.68 8.67 12.25 7.58 13.21C6.49 14.17 5.76 15.47 5.5 16.9C4.34 17.21 3.26 17.75 2.31 18.49C1.37 19.23 0.58 20.15 0 21.2C0.58 22.24 1.37 23.16 2.31 23.9C3.26 24.64 4.34 25.18 5.5 25.5C5.76 26.92 6.49 28.22 7.58 29.18C8.67 30.14 10.05 30.71 11.5 30.8C12.09 32.63 13.33 34.18 14.99 35.18C16.64 36.17 18.6 36.53 20.5 36.2C20.89 37.91 21.84 39.45 23.19 40.57C24.55 41.69 26.24 42.33 28 42.4")

    fun DrawScope.draw(area: Rect, colors: BandColors) {
        val unit = area.height / HEIGHT
        withTransform({
            translate(area.left, area.top)
            scale(unit, unit, Offset.Zero)
        }) {
            val width = area.width / unit
            val line = Stroke(1.2f)
            drawRoundRect(colors.panel, Offset(0.6f, 0.6f), Size(width - 1.2f, HEIGHT - 1.2f), CornerRadius(7f))
            drawRoundRect(colors.line, Offset(0.6f, 0.6f), Size(width - 1.2f, HEIGHT - 1.2f), CornerRadius(7f), line)
            val middle = Offset(width / 2, HEIGHT / 2)
            side(colors)
            scale(-1f, 1f, middle) { side(colors) }
            drawRoundRect(colors.line, Offset(3.2f, 3.2f), Size(width - 6.4f, HEIGHT - 6.4f), CornerRadius(4.8f), Stroke(0.6f), alpha = 0.45f)

            val top = 3.8f
            val bottom = HEIGHT - top
            val from = PLATE + PLATE_END
            // The three parts overlap a little, so no seam shows between them.
            drawRect(colors.plate, Offset(from - 0.5f, top), Size(width - 2 * from + 1f, bottom - top))
            listOf(1f, -1f).forEach { side ->
                scale(side, 1f, middle) {
                    translate(PLATE, top) {
                        drawPath(plateEnd, colors.plate)
                        drawPath(plateEnd, colors.line, style = line)
                    }
                }
            }
            drawLine(colors.line, Offset(from, top), Offset(width - from, top), 1.2f)
            drawLine(colors.line, Offset(from, bottom), Offset(width - from, bottom), 1.2f)
        }
    }

    private fun DrawScope.side(colors: BandColors) {
        branch(colors)
        scale(1f, -1f, Offset(0f, HEIGHT / 2)) { branch(colors) }
        translate(28.86f, 13.36f) { drawPath(petalsBehind, colors.petalsBehind) }
        translate(29.7f, 14.2f) {
            drawPath(petals, colors.petals)
            drawPath(petals, colors.panel, style = Stroke(0.7f))
        }
        drawCircle(colors.dots, 2.4f, Offset(40.5f, HEIGHT / 2))
    }

    private fun DrawScope.branch(colors: BandColors) {
        translate(6f, 6.04f) { drawPath(stems, colors.stems, style = Stroke(1.1f, cap = StrokeCap.Round, join = StrokeJoin.Miter)) }
        translate(6.54f, 4.81f) { drawPath(leaves, colors.leaves) }
        drawCircle(colors.dots, 1.5f, Offset(56f, 14.2f))
        drawCircle(colors.dots, 1.5f, Offset(25f, 14.2f))
    }

    companion object {
        const val HEIGHT = 50f

        /** The size of the name on the band, and where its letters stand. */
        const val NAME = 60.7f
        const val NAME_LINE = 41.3f
        private const val PLATE = 75f
        private const val PLATE_END = 28f
    }
}

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()
