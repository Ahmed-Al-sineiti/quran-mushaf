package app.quran.mushaf.mushaf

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
