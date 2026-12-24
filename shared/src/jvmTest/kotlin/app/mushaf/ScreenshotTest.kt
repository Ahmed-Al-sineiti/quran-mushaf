package app.mushaf

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test

/** Draws pages to build/screenshots, to look at them without a phone. */
class ScreenshotTest {
    @Test fun pages() {
        val out = File("build/screenshots").apply { mkdirs() }
        for (dark in listOf(false, true)) for (page in listOf(1, 3, 50, 507, 604)) {
            val scene = ImageComposeScene(786, 1704, Density(2f)) { App(startPage = page, dark = dark) }
            var time = 0L
            repeat(40) { scene.render(time); time += 16_000_000; Thread.sleep(25) }
            val image = scene.render(time).encodeToData(EncodedImageFormat.PNG)!!
            File(out, "page-$page-${if (dark) "dark" else "light"}.png").writeBytes(image.bytes)
            scene.close()
        }
    }
}
