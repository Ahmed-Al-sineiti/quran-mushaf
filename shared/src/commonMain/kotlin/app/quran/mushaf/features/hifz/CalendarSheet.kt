package app.quran.mushaf.features.hifz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.dayOf
import app.quran.mushaf.data.monthLength
import app.quran.mushaf.data.today
import app.quran.mushaf.design.Dot
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.dayAndMonth
import app.quran.mushaf.design.monthName
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.day_coming
import app.quran.mushaf.resources.day_done
import app.quran.mushaf.resources.icon_alt_arrow_left_linear
import app.quran.mushaf.resources.icon_alt_arrow_right_linear
import app.quran.mushaf.resources.month_next
import app.quran.mushaf.resources.month_previous
import app.quran.mushaf.resources.today

/** B19 */
@Composable
internal fun CalendarSheet(plans: List<Plan>, today: Day, chosen: Day, onChoose: (Day) -> Unit) {
    var month by remember { mutableIntStateOf(chosen.date.year * 12 + chosen.date.month - 1) }
    val year = month / 12
    val number = month % 12 + 1
    val first = dayOf(year, number, 1)
    val shown = monthName(number) + if (year != today.date.year) " " + year.arabic() else ""
    val active = plans.filter { !it.paused }
    Sheet(shown, header = {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            IconButton(Res.drawable.icon_alt_arrow_right_linear, str(Res.string.month_previous), { month-- }, style = IconButtonStyle.Soft, size = Size.s44, iconSize = 20.dp)
            Label(shown, type.headingM, modifier = Modifier.semantics { heading() })
            IconButton(Res.drawable.icon_alt_arrow_left_linear, str(Res.string.month_next), { month++ }, style = IconButtonStyle.Soft, size = Size.s44, iconSize = 20.dp)
        }
    }) {
        Row { WeekLetters.forEach { Label(it, type.bodyS, colors.textSecondary, Modifier.weight(1f), TextAlign.Center) } }
        val days = List(first.weekday) { null } + (0 until monthLength(year, number)).map { first + it }
        days.chunked(7).forEach { week ->
            Row {
                (week + List(7 - week.size) { null }).forEach { day ->
                    Box(Modifier.weight(1f).heightIn(min = 46.dp), Alignment.Center) { if (day != null) DayCell(day, active, today) { onChoose(day) } }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = Space.s14), Arrangement.spacedBy(Space.s22, Alignment.CenterHorizontally)) {
            Legend(colors.actionBrand, str(Res.string.day_done))
            Legend(colors.surfaceTrack, str(Res.string.day_coming))
            Legend(colors.actionAccent, str(Res.string.today))
        }
    }
}

internal val WeekLetters = listOf("س", "ح", "ن", "ث", "ر", "خ", "ج")

@Composable
private fun DayCell(day: Day, plans: List<Plan>, today: Day, onClick: () -> Unit) {
    val done = plans.any { day in it.done }
    val coming = !done && plans.any { it.portionOn(day, today) != null }
    val now = day == today
    Box(Modifier.size(Size.s40).press(PillShape, day.dayAndMonth(), onClick = onClick).background(if (now) colors.actionAccent else Color.Transparent), Alignment.Center) {
        Label(day.date.day.arabic(), if (done || now) type.titleM else type.bodyL, if (now) colors.textOnGold else if (done || coming) colors.textPrimary else colors.textSecondary)
        if (!now && (done || coming)) Dot(6.dp, if (done) colors.actionBrand else colors.surfaceTrack, Modifier.align(Alignment.BottomCenter).padding(bottom = Space.s2))
    }
}

@Composable
private fun Legend(color: Color, text: String) = Row(horizontalArrangement = Arrangement.spacedBy(Space.s6), verticalAlignment = Alignment.CenterVertically) {
    Dot(8.dp, color)
    Label(text, type.bodyS, colors.textSecondary)
}
