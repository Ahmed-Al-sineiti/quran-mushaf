package app.quran.mushaf.mushaf

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import ws.quran.qvp.QvpPage

/** The engine only reads the file. The page is drawn by the app, so its native memory is given back at once. */
actual fun readPageFile(bytes: ByteArray): PageFile = QvpPage(bytes).use { page ->
    PageFile(
        page.ops, page.pts, page.table,
        page.words.map { PageShape(PageShape.WORD, it.surah, it.ayah, it.lineIndex, it.x0, it.y0, it.x1, it.y1, it.firstPath, it.nPaths) },
        page.decorations.map { PageShape(it.decoration, it.surah, it.ayah, it.line, it.x0, it.y0, it.x1, it.y1, it.firstPath, it.nPaths) },
        page.lineSpacing, page.lines.map { it.centre },
    )
}

/** Android 7 has no such pictures, so there it is an ordinary one that is moved when it is first drawn. */
actual fun ImageBitmap.toGraphics(): ImageBitmap {
    val config = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Bitmap.Config.HARDWARE else Bitmap.Config.ARGB_8888
    val drawn = asAndroidBitmap()
    return (drawn.copy(config, false) ?: drawn.copy(Bitmap.Config.ARGB_8888, false)).asImageBitmap()
}

actual fun ImageBitmap.release() = asAndroidBitmap().recycle()
