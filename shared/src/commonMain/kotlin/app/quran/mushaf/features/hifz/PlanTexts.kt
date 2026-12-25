package app.quran.mushaf.features.hifz

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.PlanUnit
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.SurahName
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.all_days
import app.quran.mushaf.resources.all_days_but
import app.quran.mushaf.resources.count_ayat
import app.quran.mushaf.resources.count_days_every
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.count_quarters
import app.quran.mushaf.resources.count_weeks_every
import app.quran.mushaf.resources.every
import app.quran.mushaf.resources.every_day
import app.quran.mushaf.resources.juz_number
import app.quran.mushaf.resources.memorising
import app.quran.mushaf.resources.revision
import app.quran.mushaf.resources.weekday_names

/** What the screens of memorising say about a plan, in one place. */
@Composable
internal fun Plan.shortName(): String = if (surah != null) surah(surah).name else str(Res.string.juz_number, juz!!.arabic())

@Composable
internal fun PlanName(plan: Plan, size: TextUnit, color: Color = colors.textPrimary, modifier: Modifier = Modifier) {
    val number = plan.surah
    if (number != null) SurahName(surah(number).name, size, color, modifier)
    else Label(plan.shortName(), type.headingM.copy(fontSize = size, lineHeight = size * 1.5f), color, modifier, maxLines = 1)
}

@Composable
internal fun Plan.kind(): String = if (revision) str(Res.string.revision) else str(Res.string.memorising)

@Composable
internal fun Plan.amountText(): String = when (unit) {
    PlanUnit.Pages -> count(Res.string.count_pages, amount)
    PlanUnit.Ayat -> count(Res.string.count_ayat, amount)
    PlanUnit.Quarters -> count(Res.string.count_quarters, amount)
}

/** How long one reading of the whole takes, for a revision. */
@Composable
internal fun Plan.cycleText(): String {
    val portions = portionsInAll
    val weeks = (portions + days.size - 1) / days.size
    return when {
        portions == 1 -> str(Res.string.every_day)
        portions <= days.size -> str(Res.string.every, count(Res.string.count_days_every, portions))
        else -> str(Res.string.every, count(Res.string.count_weeks_every, weeks))
    }
}

@Composable
internal fun Plan.daysText(): String {
    val names = str(Res.string.weekday_names).split('|')
    val off = (0..6).filter { it !in days }
    return when {
        off.isEmpty() -> str(Res.string.all_days)
        off.size <= 2 -> str(Res.string.all_days_but, off.joinToString("، ") { names[it] })
        else -> days.sorted().joinToString("، ") { names[it] }
    }
}
