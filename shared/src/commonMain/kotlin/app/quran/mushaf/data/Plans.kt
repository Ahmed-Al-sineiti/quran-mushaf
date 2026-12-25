package app.quran.mushaf.data

enum class PlanUnit { Pages, Ayat, Quarters }

/** What a plan covers in one day, as pages of the mushaf. */
data class Portion(val first: Int, val last: Int) {
    val pages: Int get() = last - first + 1
}

/** A plan to memorise or to revise a surah or a juz. [days] holds the weekdays, 0 is Saturday. */
data class Plan(
    val id: Int,
    val surah: Int?,
    val juz: Int?,
    val revision: Boolean,
    val unit: PlanUnit = PlanUnit.Pages,
    val amount: Int = 4,
    val days: Set<Int> = setOf(0, 1, 2, 3, 4, 5),
    val reviewFirst: Boolean = true,
    /** Minutes after midnight, or null when there is no reminder. */
    val reminder: Int? = 5 * 60,
    val start: Day = today(),
    /** What was finished, and on which day. */
    val done: Map<Day, Portion> = emptyMap(),
    /** Missed days before this one are settled with the user. */
    val settled: Day = start,
    val paused: Boolean = false,
    /** The last day the finished pages were gone over again. */
    val reviewed: Day? = null,
) {
    val firstPage: Int get() = if (juz != null) Juzs[juz - 1].page else surah(surah!!).page
    val lastPage: Int get() = if (juz != null) (Juzs.getOrNull(juz)?.page ?: (MUSHAF_PAGES + 1)) - 1 else surah(surah!!).lastPage
    val pages: Int get() = lastPage - firstPage + 1

    /** How many of the chosen unit the whole plan holds. */
    val total: Int get() = when (unit) {
        PlanUnit.Pages -> pages
        PlanUnit.Ayat -> if (surah != null) surah(surah).ayat else pages * AYAT_IN_PAGE
        PlanUnit.Quarters -> if (juz != null) QUARTERS_IN_JUZ else maxOf(1, (pages * 2 + 2) / 5)
    }

    /** Pages in one day. A day in ayat or quarters may be a page and a half. */
    private val step: Double get() = amount.toDouble() * pages / total
    private val lastDone: Portion? get() = done.maxByOrNull { it.key.number }?.value
    private val next: Int get() = lastDone?.let { it.last + 1 } ?: firstPage
    val pagesDone: Int get() = next - firstPage
    val finished: Boolean get() = !revision && next > lastPage

    /** Every page finished before this day, to go over before the new portion. */
    fun review(day: Day): Portion? {
        if (revision || !reviewFirst) return null
        val last = done.filterKeys { it < day }.values.maxOfOrNull { it.last } ?: return null
        return Portion(firstPage, last)
    }

    /** Days between two readings of the whole, for a revision. */
    val portionsInAll: Int get() = kotlin.math.ceil(pages / step - 0.001).toInt()

    /** The smallest daily amount that still ends on the day it would have ended with nothing missed. */
    fun catchUp(today: Day): Plan? {
        val end = endsOn(missed(today).firstOrNull() ?: return null)
        return (amount + 1..total).asSequence().map { copy(amount = it) }.firstOrNull { it.endsOn(today) <= end }
    }

    /** Days of work left until the last page. */
    val portionsLeft: Int get() = if (next > lastPage) 0 else kotlin.math.ceil((lastPage - next + 1) / step - 0.001).toInt()

    /** The portion after [skip] others. A revision starts over when it ends. */
    fun upcoming(skip: Int): Portion? {
        val from = next + (skip * step).toInt()
        if (from > lastPage && !revision) return null
        val first = firstPage + (from - firstPage).mod(pages)
        return Portion(first, (first + ((skip + 1) * step).toInt() - (skip * step).toInt() - 1).coerceIn(first, lastPage))
    }

    fun isOn(day: Day): Boolean = !paused && day >= start && day.weekday in days

    /** The portion of any day: what was finished on it, or what is to come. Null when there is none, or it was missed. */
    fun portionOn(day: Day, today: Day): Portion? {
        done[day]?.let { return it }
        if (!isOn(day) || day < today) return null
        return upcoming((today.number until day.number).count { isOn(Day(it)) && Day(it) !in done })
    }

    fun endsOn(today: Day): Day {
        var left = portionsLeft
        var day = maxOf(today, start)
        if (days.isEmpty()) return day
        while (true) {
            if (day.weekday in days && day !in done && --left <= 0) return day
            day += 1
        }
    }

    /** Days that passed without their portion and were not settled yet. */
    fun missed(today: Day): List<Day> = (maxOf(start, settled).number until today.number).map(::Day).filter { isOn(it) && it !in done }

    fun finish(day: Day): Plan = upcoming(0)?.let { copy(done = done + (day to it), settled = day) } ?: this

    private companion object {
        const val AYAT_IN_PAGE = 10
        const val QUARTERS_IN_JUZ = 8
    }
}

internal fun writePlans(plans: List<Plan>): String = plans.joinToString("\n") {
    listOf(
        it.id, it.surah ?: "", it.juz ?: "", it.revision, it.unit.name, it.amount, it.days.joinToString("+"), it.reviewFirst, it.reminder ?: "",
        it.start.number, it.done.entries.joinToString("+") { (day, portion) -> "${day.number}:${portion.first}:${portion.last}" }, it.settled.number, it.paused, it.reviewed?.number ?: "",
    ).joinToString(",")
}

/** A line that cannot be read is left out, so a damaged value never stops the app. */
internal fun readPlans(text: String): List<Plan> = text.lines().mapNotNull { line ->
    val p = line.split(',')
    if (p.size != 14) return@mapNotNull null
    val surah = p[1].toIntOrNull()?.takeIf { it in 1..114 }
    val juz = p[2].toIntOrNull()?.takeIf { it in 1..30 }
    if (surah == null && juz == null) return@mapNotNull null
    val start = Day(p[9].toIntOrNull() ?: return@mapNotNull null)
    Plan(
        id = p[0].toIntOrNull() ?: return@mapNotNull null,
        surah = surah,
        juz = juz,
        revision = p[3] == "true",
        unit = PlanUnit.entries.find { it.name == p[4] } ?: PlanUnit.Pages,
        amount = p[5].toIntOrNull()?.coerceIn(1, 100) ?: 1,
        days = p[6].split('+').mapNotNull(String::toIntOrNull).filter { it in 0..6 }.toSet(),
        reviewFirst = p[7] == "true",
        reminder = p[8].toIntOrNull()?.takeIf { it in 0 until 24 * 60 },
        start = start,
        done = p[10].split('+').mapNotNull(::readDone).toMap(),
        settled = Day(p[11].toIntOrNull() ?: start.number),
        paused = p[12] == "true",
        reviewed = p[13].toIntOrNull()?.let(::Day),
    )
}

private fun readDone(text: String): Pair<Day, Portion>? {
    val (day, first, last) = text.split(':').map { it.toIntOrNull() ?: return null }.takeIf { it.size == 3 } ?: return null
    return if (first in 1..last && last <= MUSHAF_PAGES) Day(day) to Portion(first, last) else null
}
