package app.quran.mushaf.data

import app.quran.mushaf.resources.Res

/** A book of tafsir. [bytes] and [sha256] are those of its file, which `tools/build_tafsirs.mjs` prints. The book inside the app has no [sha256]. */
class Tafsir(val id: String, val name: String, val author: String, val bytes: Int, val sha256: String? = null) {
    val inApp: Boolean get() = sha256 == null
    val file: String get() = "$id.zip"
    val link: String get() = "https://github.com/Ahmed-Al-sineiti/quran-mushaf/releases/download/tafsirs-1/$file"
}

/** The first is the one that opens until another is chosen. */
val Tafsirs = listOf(
    Tafsir("muyassar", "التفسير الميسّر", "من مجمع الملك فهد", 688_562),
    Tafsir("mukhtasar", "المختصر في التفسير", "جماعة من علماء التفسير", 622_534, "0b1469c524d618f20c21f9e28116e00f0315cfb562af25cda0be60722ac0a71e"),
    Tafsir("saadi", "تفسير السعدي", "عبد الرحمن بن ناصر السعدي", 1_739_682, "f24c5350bd0200a72e5e9d85694b6f5a81dd06ba0a6354273c5d653d2f0fa76c"),
    Tafsir("baghawi", "تفسير البغوي", "الحسين بن مسعود البغوي", 3_379_244, "53dd48790943d6ef690061038911ea97aa7bc30db83f591a8d8e3f8ae39fb261"),
    Tafsir("ibn-kathir", "تفسير ابن كثير", "إسماعيل بن عمر بن كثير", 5_455_804, "80c5cf02cfae4fc739568afaa47e56baf9100de5251b6890c2a8bb9d7da15647"),
    Tafsir("tabari", "تفسير الطبري", "محمد بن جرير الطبري", 8_424_470, "f2821464af312078656e4927cc237d2247dcc9dea9cd86c631cd0cdcf2ba28e7"),
)

/** What a book says about the ayat from [first] to [last] of a surah, exactly as it was published. */
class TafsirPassage(val first: Int, val last: Int, val text: String)

/** Reads the books that are on the phone. It keeps only the last part it read, because the next ayah is nearly always in it. */
class TafsirReader(private val files: Files) {
    private var place = ""
    private var part = emptyList<TafsirPassage>()

    suspend fun read(tafsir: Tafsir, ayah: Ayah): TafsirPassage? {
        if (!place.startsWith("${tafsir.id}/${ayah.surah}/") || ayah.number !in part.first().first..part.last().last) {
            val (name, bytes) = if (tafsir.inApp) "all" to Res.readBytes("files/tafsir/${tafsir.id}/${ayah.surah}.txt") else fromFile(tafsir, ayah)
            part = readPassages(bytes.decodeToString())
            place = "${tafsir.id}/${ayah.surah}/$name"
        }
        return part.find { ayah.number in it.first..it.last }
    }

    /** A surah is in parts, and each is named after its first ayah. */
    private suspend fun fromFile(tafsir: Tafsir, ayah: Ayah): Pair<String, ByteArray> {
        val folder = "${ayah.surah}/"
        val first = files.entries(tafsir.file).filter { it.startsWith(folder) }.map { it.removePrefix(folder).removeSuffix(".txt").toInt() }.filter { it <= ayah.number }.max()
        return "$first" to files.read(tafsir.file, "$folder$first.txt")
    }
}

fun readPassages(text: String): List<TafsirPassage> = text.split('\u001E').map { passage ->
    val (first, last) = passage.substringBefore('\n').split(' ')
    TafsirPassage(first.toInt(), last.toInt(), passage.substringAfter('\n'))
}

/** A note of the editors, [at] its place in the words of the paragraph. */
class TafsirNote(val number: Int, val at: Int, val text: String)

/** Without words it is the line of stars that some books put between two subjects. */
class TafsirParagraph(val text: String, val notes: List<TafsirNote>)

/** A passage as it is shown: what al-Muyassar says of the surah, when it is its first ayah, then the tafsir. */
class TafsirLayout(val about: List<TafsirParagraph>, val tafsir: List<TafsirParagraph>)

const val ABOUT_NAME = "تسمية السورة"
const val ABOUT_AIMS = "من مقاصد السورة"
private val SentenceEnds = setOf('.', '؟', '!')
private const val TAFSIR_MARK = "[التفسير]"

/** Only separates and numbers. No letter of the book is changed or left out, except the mark that says where the tafsir starts. */
fun TafsirPassage.layout(): TafsirLayout {
    val all = paragraphs(text)
    val mark = all.indexOfFirst { it.text == TAFSIR_MARK }
    // In al-Maidah the mark is missing, and a stray one stands in its ayah 60. The part about the surah is a list, so the tafsir starts after its last point.
    val start = when {
        all.first().text != ABOUT_NAME -> 0
        mark >= 0 -> mark
        else -> all.indexOfLast { it.text.startsWith('•') } + 1
    }
    return TafsirLayout(all.take(start), all.drop(start).filter { it.text != TAFSIR_MARK })
}

/** Takes the notes, written between [[ and ]], out of the words. A few have another inside them, which stays a part of the first. */
private fun paragraphs(text: String): List<TafsirParagraph> {
    val found = ArrayList<TafsirParagraph>()
    val words = StringBuilder()
    val notes = ArrayList<TafsirNote>()
    var number = 0
    fun end() {
        val line = words.toString().trimEnd()
        val stars = line.isNotEmpty() && line.all { it in "*⁕ \n" }
        if (line.isNotBlank() || notes.isNotEmpty()) found += TafsirParagraph(if (stars) "" else line, notes.map { TafsirNote(it.number, minOf(it.at, line.length), it.text) })
        words.clear()
        notes.clear()
    }
    var i = 0
    while (i < text.length) {
        if (text.startsWith("[[", i)) {
            val close = noteEnd(text, i)
            notes += TafsirNote(++number, words.length, text.substring(i + 2, close))
            i = close + 2
        } else if (text.startsWith("\n\n", i)) {
            end()
            i += 2
        } else {
            // Al-Saadi's file breaks lines where the printed book did, in the middle of a sentence.
            words.append(if (text[i] == '\n' && words.lastOrNull { !it.isWhitespace() } !in SentenceEnds) ' ' else text[i])
            i++
        }
    }
    end()
    return found
}

private fun noteEnd(text: String, start: Int): Int {
    var depth = 1
    var i = start + 2
    while (true) {
        when {
            text.startsWith("[[", i) -> { depth++; i += 2 }
            text.startsWith("]]", i) -> { if (--depth == 0) return i; i += 2 }
            else -> i++
        }
    }
}
