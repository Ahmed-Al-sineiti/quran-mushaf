package app.quran.mushaf

import app.quran.mushaf.data.ABOUT_AIMS
import app.quran.mushaf.data.ABOUT_NAME
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.PhoneFiles
import app.quran.mushaf.data.Store
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.TafsirPassage
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.layout
import app.quran.mushaf.data.readPassages
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.file.Files.createTempDirectory
import java.security.MessageDigest
import com.sun.net.httpserver.HttpServer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TafsirTest {
    private val files = (1..114).map { File("src/commonMain/composeResources/files/tafsir/muyassar/$it.txt") }
    private val surahs = files.map { readPassages(it.readText()) }

    @Test fun theBookInTheAppHasNotChanged() {
        val hash = MessageDigest.getInstance("SHA-256")
        files.forEach { hash.update(it.readBytes()) }
        assertEquals("476e93ab1b359d3b5a593b7ce82d9472022a2d6630eafd9e4cedfe1ca4b92d4a", hash.hex())
    }

    @Test fun everyAyahHasItsPassage() = Surahs.forEach { surah ->
        assertEquals((1..surah.ayat).toList(), surahs[surah.number - 1].flatMap { it.first..it.last })
    }

    @Test fun whatIsSaidOfTheSurahComesBeforeItsFirstAyahOnly() = surahs.forEach { passages ->
        val first = passages.first().layout()
        assertEquals(ABOUT_NAME, first.about.first().text)
        assertTrue(first.about.any { it.text == ABOUT_AIMS } && first.tafsir.isNotEmpty() && first.tafsir.none { it.text.startsWith('•') })
        passages.drop(1).forEach { assertTrue(it.layout().about.isEmpty()) }
    }

    /** In al-Maidah the mark is not in the first ayah, and stands in ayah 60 by mistake. */
    @Test fun theMarkOfTheTafsirIsNeverShown() {
        surahs.flatten().forEach { passage -> passage.layout().let { it.about + it.tafsir }.forEach { assertFalse("[التفسير]" in it.text) } }
        assertTrue(surahs[4].first().layout().tafsir.first().text.startsWith("يا أيها الذين صد"))
        val sixty = surahs[4].first { 60 in it.first..it.last }.layout().tafsir
        assertEquals(2, sixty.size)
        assertTrue(sixty[0].text.startsWith("قل -أيها النبي- للمؤمنين") && sixty[1].text.startsWith("إنهم أسلافهم"))
    }

    @Test fun noWordIsLost() = surahs.flatten().forEach { passage ->
        val shown = passage.layout().let { it.about + it.tafsir }.joinToString("") { it.text }
        assertEquals(passage.text.replace("[التفسير]", "").letters(), shown.letters())
    }

    @Test fun notesLeaveTheWordsAndKeepTheirPlace() {
        val page = TafsirPassage(1, 1, "أول [[واحد\n\nتابع]] ثم.\n\n* *\n\nثان [[قبل [[داخل]] بعد]]").layout().tafsir
        assertEquals(listOf("أول  ثم.", "", "ثان"), page.map { it.text })
        assertEquals(listOf("واحد\n\nتابع", "قبل [[داخل]] بعد"), page.flatMap { it.notes }.map { it.text })
        assertEquals(listOf(1 to 4, 2 to 3), page.flatMap { it.notes }.map { it.number to it.at })
    }

    @Test fun aBookWithoutItsFileIsNotOnThePhone() = runBlocking {
        val user = UserData(object : Store {
            override fun read(key: String) = if (key == "onPhone") "saadi\nhusary" else null
            override fun write(key: String, value: String) = Unit
        })
        val downloads = Downloads(user, PhoneFiles(File("no such folder")), this)
        assertEquals(listOf(true, false, true), listOf("muyassar", "saadi", "husary").map(downloads::isOnPhone))
    }

    @Test fun aLineBrokenInsideASentenceIsJoined() {
        assertEquals("ما لم تشتمل عليه.\nوقال", TafsirPassage(1, 1, "ما لم\nتشتمل عليه.\nوقال").layout().tafsir.single().text)
    }

    @Test fun aLostDownloadGoesOnAndAWrongFileIsRefused() {
        val whole = ByteArray(300_000) { (it % 251).toByte() }
        val right = MessageDigest.getInstance("SHA-256").apply { update(whole) }.hex()
        val asked = mutableListOf<String?>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val range = exchange.requestHeaders.getFirst("Range")
            asked += range
            val from = range?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
            exchange.sendResponseHeaders(if (range == null) 200 else 206, 0)
            // The first answer ends too early.
            exchange.responseBody.use { it.write(whole, from, if (range == null) 100_000 else whole.size - from) }
        }
        server.start()
        val folder = createTempDirectory("downloads").toFile()
        try {
            val files = PhoneFiles(folder)
            val link = "http://127.0.0.1:${server.address.port}/"
            assertFailsWith<IOException> { runBlocking { files.download(link, "book", whole.size, right) {} } }
            assertFalse(files.has("book"))
            runBlocking { files.download(link, "book", whole.size, right) {} }
            assertEquals(listOf(null, "bytes=100000-"), asked)
            assertContentEquals(whole, File(folder, "book").readBytes())
            files.delete("book")
            assertFailsWith<IOException> { runBlocking { files.download(link, "book", whole.size, right) {} } }
            assertFailsWith<IOException> { runBlocking { files.download(link, "book", whole.size, "0") {} } }
            assertEquals(0, folder.list()!!.size)
        } finally {
            server.stop(0)
            folder.deleteRecursively()
        }
    }

    private fun MessageDigest.hex() = digest().joinToString("") { "%02x".format(it) }
    private fun String.letters() = filterNot { it.isWhitespace() }
}
