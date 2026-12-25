package app.quran.mushaf

import java.io.File
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Guards the drawings of the pages: all of them are there, exactly as they were published. */
class PageFilesTest {
    private val files = (1..604).map { File("src/commonMain/composeResources/files/pages/${it.toString().padStart(3, '0')}.qvp") }

    @Test fun theDrawingsHaveNotChanged() {
        val hash = MessageDigest.getInstance("SHA-256")
        files.forEach { hash.update(it.readBytes()) }
        assertEquals("74309e4cfa21477b5d61449764142923c4e928b252565b502f781fcf80cccb98", hash.digest().joinToString("") { "%02x".format(it) })
    }
}
