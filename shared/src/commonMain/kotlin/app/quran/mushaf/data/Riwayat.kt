package app.quran.mushaf.data

class Reader(val name: String, val city: String, val riwayat: List<Riwayah>)

/** [short] is the narrator alone. [fullName] adds the reader. */
enum class Riwayah(val short: String, val reader: String) {
    Qalun("قالون", "نافع"), Warsh("ورش", "نافع"),
    Bazzi("البزي", "ابن كثير"), Qunbul("قنبل", "ابن كثير"),
    DuriAmr("الدوري", "أبي عمرو"), Susi("السوسي", "أبي عمرو"),
    Hisham("هشام", "ابن عامر"), IbnDhakwan("ابن ذكوان", "ابن عامر"),
    Shubah("شعبة", "عاصم"), Hafs("حفص", "عاصم"),
    Khalaf("خلف", "حمزة"), Khallad("خلاد", "حمزة"),
    Layth("الليث", "الكسائي"), DuriKisai("الدوري", "الكسائي"),
    IbnWardan("ابن وردان", "أبي جعفر"), IbnJammaz("ابن جماز", "أبي جعفر"),
    Ruways("رويس", "يعقوب"), Rawh("روح", "يعقوب"),
    Ishaq("إسحاق", "خلف العاشر"), Idris("إدريس", "خلف العاشر");

    val fullName: String get() = "$short عن $reader"
}

/** The ten readers, in the order of the design. */
val Readers: List<Reader> = listOf(
    "نافع" to "المدينة", "ابن كثير" to "مكة", "أبو عمرو" to "البصرة", "ابن عامر" to "الشام", "عاصم" to "الكوفة",
    "حمزة" to "الكوفة", "الكسائي" to "الكوفة", "أبو جعفر" to "المدينة", "يعقوب" to "البصرة", "خلف العاشر" to "الكوفة",
).mapIndexed { i, (name, city) -> Reader(name, city, Riwayah.entries.subList(i * 2, i * 2 + 2)) }
