package app.quran.mushaf

import java.io.File
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Guards the Quran text. If the text is rebuilt from its source on purpose, the hash changes with it. */
class HafsTextTest {
    private val bytes = File("src/commonMain/composeResources/files/mushaf/hafs.txt").readBytes()
    private val lines = bytes.decodeToString().lines()

    @Test fun theTextHasNotChanged() = assertEquals(
        "d6fd57b270d73f3b6ba2767a44d84ede86dcaff104f203f232a2eafac4318cd9",
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) },
    )

    @Test fun everyPageIsThereInOrder() =
        assertEquals((1..604).toList(), lines.filter { it.startsWith("P ") }.map { it.split(" ")[1].toInt() })

    @Test fun everyAyahIsThere() =
        assertEquals(6236, lines.filter { it.startsWith("T ") }.sumOf { line -> line.count { it == END_OF_AYAH } })

    private companion object {
        const val END_OF_AYAH = '\u06DD'
    }
}
