package app.quran.mushaf.features.hifz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.today
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.InfoRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.full
import app.quran.mushaf.design.str
import app.quran.mushaf.design.timeOf
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.back
import app.quran.mushaf.resources.before_new
import app.quran.mushaf.resources.ends_at
import app.quran.mushaf.resources.every_day
import app.quran.mushaf.resources.hifz_days
import app.quran.mushaf.resources.icon_arrow_right_linear
import app.quran.mushaf.resources.icon_bell_linear
import app.quran.mushaf.resources.icon_calendar_linear
import app.quran.mushaf.resources.icon_menu_dots_bold
import app.quran.mushaf.resources.icon_notebook_linear
import app.quran.mushaf.resources.icon_restart_linear
import app.quran.mushaf.resources.left_n
import app.quran.mushaf.resources.memorised_n
import app.quran.mushaf.resources.no_portion
import app.quran.mushaf.resources.ornament_page
import app.quran.mushaf.resources.plan_complete
import app.quran.mushaf.resources.plan_edit_do
import app.quran.mushaf.resources.plan_options
import app.quran.mushaf.resources.plan_paused
import app.quran.mushaf.resources.plan_state
import app.quran.mushaf.resources.reminder
import app.quran.mushaf.resources.review_word
import app.quran.mushaf.resources.reviewed_n
import app.quran.mushaf.resources.revise_all
import app.quran.mushaf.resources.revision_days
import app.quran.mushaf.resources.today_n

/** A12 */
@Composable
fun PlanScreen(plan: Plan, today: Day, onBack: () -> Unit, onOptions: () -> Unit, onEdit: () -> Unit) {
    Column(Modifier.fillMaxSize().background(colors.background), horizontalAlignment = Alignment.CenterHorizontally) {
        PlanTop(Res.drawable.ornament_page, 372.dp) {
            Row(Modifier.fillMaxWidth().heightIn(min = Size.s52), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                IconButton(Res.drawable.icon_arrow_right_linear, str(Res.string.back), onBack, style = IconButtonStyle.HeroSoft)
                IconButton(Res.drawable.icon_menu_dots_bold, str(Res.string.plan_options), onOptions, style = IconButtonStyle.HeroSoft)
            }
            Column(Modifier.padding(start = Space.s8, end = Space.s8, top = Space.s12, bottom = Space.s24)) {
                PlanName(plan, 44.sp, colors.textOnHero)
                Label(if (plan.finished) str(Res.string.plan_state) else if (plan.revision) str(Res.string.revise_all) else str(Res.string.ends_at), type.bodyM, colors.textOnHeroMuted)
                Label(if (plan.finished) str(Res.string.plan_complete) else if (plan.paused) str(Res.string.plan_paused) else if (plan.revision) plan.cycleText() else plan.endsOn(today).full(), type.displayM, colors.textOnHero)
                PageBars(plan, today, 24.dp, colors.surfaceWhite, colors.actionGold, colors.overlayWhite20, Modifier.padding(top = Space.s24, bottom = Space.s10))
                Progress(plan, today)
            }
        }
        Column(Modifier.weight(1f).widthIn(max = MaxWidth).verticalScroll(rememberScrollState()).padding(horizontal = Space.s24, vertical = Space.s16)) {
            InfoRow(str(Res.string.every_day), plan.amountText(), icon = Res.drawable.icon_notebook_linear, height = Size.s60)
            PlanDays(plan)
            if (!plan.revision) InfoRow(str(Res.string.review_word), if (plan.reviewFirst) str(Res.string.before_new) else str(Res.string.no_portion), icon = Res.drawable.icon_restart_linear, height = Size.s60)
            InfoRow(str(Res.string.reminder), plan.reminder?.let { timeOf(it) } ?: str(Res.string.no_portion), last = true, icon = Res.drawable.icon_bell_linear, height = Size.s60)
        }
        if (!plan.finished) Button(str(Res.string.plan_edit_do), onEdit, Modifier.bottomInset().widthIn(max = MaxWidth).fillMaxWidth().padding(start = Space.s20, end = Space.s20, top = Space.s8, bottom = Space.s20))
    }
}

/** The list of days may need two lines. */
@Composable
private fun PlanDays(plan: Plan) {
    Row(Modifier.fillMaxWidth().heightIn(min = Size.s60), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
        Icon(Res.drawable.icon_calendar_linear)
        Label(if (plan.revision) str(Res.string.revision_days) else str(Res.string.hifz_days), type.bodyM, colors.textSecondary)
        Label(plan.daysText(), type.titleM, modifier = Modifier.weight(1f), align = TextAlign.End)
    }
    Divider()
}

@Composable
private fun Progress(plan: Plan, today: Day) = Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
    val now = if (today in plan.done) 0 else plan.portionOn(today, today)?.pages ?: 0
    val done = plan.pagesDone % (if (plan.revision) plan.pages else plan.pages + 1)
    Label(if (plan.revision) str(Res.string.reviewed_n, done.arabic()) else str(Res.string.memorised_n, done.arabic()), type.bodyS, colors.textOnHero)
    if (now > 0) Label(str(Res.string.today_n, now.arabic()), type.bodyS, colors.textGold)
    if (plan.pages > done + now) Label(str(Res.string.left_n, (plan.pages - done - now).arabic()), type.bodyS, colors.textOnHeroMuted)
}
