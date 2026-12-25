package app.quran.mushaf.design

import androidx.compose.runtime.Composable
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Portion
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.evening
import app.quran.mushaf.resources.month_names
import app.quran.mushaf.resources.morning
import app.quran.mushaf.resources.page_number
import app.quran.mushaf.resources.pages_range
import app.quran.mushaf.resources.weekday_names

@Composable
fun Day.weekdayName(): String = str(Res.string.weekday_names).split('|')[weekday]

@Composable
fun monthName(month: Int): String = str(Res.string.month_names).split('|')[month - 1]

/** Its name and number, as in a list of one week. */
@Composable
fun Day.short(): String = weekdayName() + " " + date.day.arabic()

@Composable
fun Day.dayAndMonth(): String = date.day.arabic() + " " + monthName(date.month)

@Composable
fun Day.full(): String = weekdayName() + " " + dayAndMonth()

/** A time of day from the minutes after midnight. */
@Composable
fun timeOf(minutes: Int): String {
    val hour = (minutes / 60 + 11) % 12 + 1
    val clock = hour.arabic() + ":" + (minutes % 60).toString().padStart(2, '0').arabic()
    return clock + " " + if (minutes < 12 * 60) str(Res.string.morning) else str(Res.string.evening)
}

@Composable
fun Portion.label(): String = if (pages == 1) str(Res.string.page_number, first.arabic()) else str(Res.string.pages_range, first.arabic(), last.arabic())
