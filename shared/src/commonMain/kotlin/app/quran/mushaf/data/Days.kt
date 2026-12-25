package app.quran.mushaf.data

/** A day of the calendar, counted from 1 January 1970. */
data class Day(val number: Int) : Comparable<Day> {
    /** 0 is Saturday, the first day of the week in the design. */
    val weekday: Int get() = (number + 5).mod(7)
    val date: Date by lazy { civil(number) }

    operator fun plus(days: Int) = Day(number + days)
    operator fun minus(days: Int) = Day(number - days)
    override fun compareTo(other: Day) = number.compareTo(other.number)
}

class Date(val year: Int, val month: Int, val day: Int)

expect fun today(): Day

fun dayOf(year: Int, month: Int, day: Int): Day {
    val y = if (month <= 2) year - 1 else year
    val era = y.floorDiv(400)
    val yearOfEra = y - era * 400
    val dayOfYear = (153 * (month + (if (month > 2) -3 else 9)) + 2) / 5 + day - 1
    return Day(era * 146097 + yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear - 719468)
}

fun monthLength(year: Int, month: Int): Int =
    (if (month == 12) dayOf(year + 1, 1, 1) else dayOf(year, month + 1, 1)).number - dayOf(year, month, 1).number

private fun civil(number: Int): Date {
    val z = number + 719468
    val era = z.floorDiv(146097)
    val dayOfEra = z - era * 146097
    val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val m = (5 * dayOfYear + 2) / 153
    val month = if (m < 10) m + 3 else m - 9
    return Date(yearOfEra + era * 400 + (if (month <= 2) 1 else 0), month, dayOfYear - (153 * m + 2) / 5 + 1)
}
