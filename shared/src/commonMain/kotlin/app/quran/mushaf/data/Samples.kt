package app.quran.mushaf.data

import app.quran.mushaf.design.short

/**
 * Example content from the design. Every item here is replaced by real data in a later ticket,
 * and nothing outside this file is an example. It holds no words of the Quran.
 */
class Tafsir(val id: String, val name: String, val author: String, val megabytes: Int)

val Tafsirs = listOf(
    Tafsir("saadi", "تفسير السعدي", "عبد الرحمن بن ناصر السعدي", 6),
    Tafsir("muyassar", "التفسير الميسّر", "من مجمع الملك فهد", 4),
    Tafsir("ibn-kathir", "تفسير ابن كثير", "إسماعيل بن عمر بن كثير", 18),
    Tafsir("tabari", "تفسير الطبري", "محمد بن جرير الطبري", 38),
    Tafsir("baghawi", "تفسير البغوي", "الحسين بن مسعود البغوي", 14),
    Tafsir("mukhtasar", "المختصر في التفسير", "جماعة من علماء التفسير", 5),
)

class Reciter(val id: String, val name: String, val riwayah: Riwayah, val megabytes: Int)

val Reciters = listOf(
    Reciter("husary", "محمود خليل الحصري", Riwayah.Hafs, 850),
    Reciter("minshawi", "محمد صديق المنشاوي", Riwayah.Hafs, 870),
    Reciter("dosari", "ياسر الدوسري", Riwayah.Hafs, 780),
    Reciter("muaiqly", "ماهر المعيقلي", Riwayah.Hafs, 640),
    Reciter("husary-warsh", "محمود خليل الحصري", Riwayah.Warsh, 910),
    Reciter("husary-qalun", "محمود خليل الحصري", Riwayah.Qalun, 880),
)

val BundledDownloads = setOf("husary", "minshawi", "Hafs", "Shubah", "saadi", "muyassar")

fun Riwayah.megabytes(): Int = if (this == Riwayah.Hafs) 23 else if (this == Riwayah.Warsh || reader == "أبي عمرو") 25 else 24

/** The table of differing words, ticket 305. Each word is found in the text by its letters, not written here. */
class Reading(val name: String, val note: String, val readers: List<String>)

/**
 * [index] tells which word of the ayah it is, when another one has the same letters.
 * A difference in sound follows a [rule] and comes a number of [times] in the page.
 */
class Difference(val ayah: Ayah, val letters: String, val inWriting: Boolean, val readings: List<Reading>, val summary: String, val index: Int? = null, val rule: String? = null, val times: Int = 1) {
    fun isWord(text: String, at: Int) = letters(text) == letters && (index == null || index == at)
    fun isWord(word: Word) = word.ayah == ayah && isWord(word.text, word.index)
}

private val Kufans = listOf("عاصم", "حمزة", "الكسائي", "خلف العاشر")

private val IshmamReadings = listOf(
    Reading("كسرة خالصة", "", listOf("عاصم", "نافع", "ابن كثير", "أبو عمرو", "حمزة", "أبو جعفر", "خلف العاشر", "ابن عامر (ابن ذكوان)", "يعقوب (روح)")),
    Reading("بالإشمام", "كسرة القاف يسبقها جزء من ضمة", listOf("الكسائي", "ابن عامر (هشام)", "يعقوب (رويس)")),
)

val Differences = listOf(
    Difference(
        Ayah(1, 4), "ملك", true,
        listOf(
            Reading("بالألف", "على وزن فاعِل", listOf("عاصم", "الكسائي", "يعقوب", "خلف العاشر")),
            Reading("بغير ألف", "على وزن فَعِل", listOf("نافع", "ابن كثير", "أبو عمرو", "ابن عامر", "حمزة", "أبو جعفر")),
        ),
        "قرأها عاصم والكسائي ويعقوب وخلف العاشر بالألف، وباقي العشرة بغير ألف.",
    ),
    Difference(
        Ayah(2, 9), "يخدعون", true,
        listOf(
            Reading("بغير ألف", "من خَدَع", Kufans + listOf("ابن عامر", "أبو جعفر", "يعقوب")),
            Reading("بالألف", "من خادَع", listOf("نافع", "ابن كثير", "أبو عمرو")),
        ),
        "قرأها نافع وابن كثير وأبو عمرو بالألف، وباقي العشرة بغير ألف.",
        index = 5,
    ),
    Difference(
        Ayah(2, 10), "يكذبون", true,
        listOf(
            Reading("بالتخفيف", "من الكذب", Kufans),
            Reading("بالتشديد", "من التكذيب", listOf("نافع", "ابن كثير", "أبو عمرو", "ابن عامر", "أبو جعفر", "يعقوب")),
        ),
        "قرأها الكوفيون بالتخفيف، وباقي العشرة بالتشديد.",
    ),
    Difference(
        Ayah(2, 11), "قيل", false, IshmamReadings,
        "تُكتب كما هي، ويبدأ الكسائي كسرة القاف بجزء من ضمة. استمع إلى الفرق.",
    ),
    Difference(
        Ayah(2, 13), "قيل", false, IshmamReadings,
        "تُكتب كما هي، ويبدأ الكسائي كسرة القاف بجزء من ضمة. استمع إلى الفرق.",
    ),
)

fun difference(word: Word): Difference? = Differences.find { it.isWord(word) }

/** The differing word as this text writes it. */
fun String.wordOf(difference: Difference): String? = split(' ').filterIndexed { i, word -> difference.isWord(word, i) }.firstOrNull()

fun differences(ayah: Ayah): List<Difference> = Differences.filter { it.ayah == ayah }

/** What Warsh reads in his own way on page 3. An example like the rest, with the words of the design. */
val SoundRules = listOf(
    soundRule(Ayah(2, 6), "يومنون", "لا ينطق الهمزة الساكنة", 3),
    soundRule(Ayah(2, 11), "الارض", "ينقل حركة الهمزة إلى ما قبلها", 4),
    soundRule(Ayah(2, 6), "عليهم", "يصل الميم بواو قبل الهمزة", 4),
    soundRule(Ayah(2, 7), "ابصرهم", "يميل الألف قليلًا نحو الياء", 2),
)

private fun soundRule(ayah: Ayah, letters: String, rule: String, times: Int) = Difference(
    ayah, letters, false,
    listOf(
        Reading(rule, "", listOf("نافع (ورش)")),
        Reading("كما هي", "", Kufans + listOf("نافع (قالون)", "ابن كثير", "أبو عمرو", "ابن عامر", "أبو جعفر", "يعقوب")),
    ),
    rule, rule = rule, times = times,
)

/** The number of an ayah in the count of a riwayah, or null when the app does not know it yet. */
fun Ayah.numberIn(riwayah: Riwayah): Int? = when {
    Readers.first { riwayah in it.riwayat }.name in Kufans -> number
    riwayah.reader == "نافع" && surah == 2 && number in 2..11 -> number - 1
    else -> null
}

fun differences(page: MushafPage): List<Difference> {
    val ayat = page.lines.filterIsInstance<PageLine.Words>().flatMap { line -> line.words.map { it.ayah } }.toSet()
    return (Differences + SoundRules).filter { it.ayah in ayat }
}

/** The way this riwayah reads the word. */
fun Difference.reading(riwayah: Riwayah): Reading {
    val reader = Readers.first { riwayah in it.riwayat }.name
    return readings.first { reader in it.readers || "$reader (${riwayah.short})" in it.readers }
}

fun Difference.between(one: Riwayah, other: Riwayah): Boolean = reading(one) != reading(other)

/** A sentence that shows the size of the tafsir font before it is chosen. */
const val TAFSIR_SAMPLE = "أي: إذا نهي هؤلاء المنافقون عن الإفساد في الأرض، وهو العمل بالكفر والمعاصي، ومنه إظهار سرائر المؤمنين لعدوهم وموالاتهم للكافرين"

val SampleAccount = Account("أحمد علي", "Google")
