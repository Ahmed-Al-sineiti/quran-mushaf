package app.quran.mushaf.features.hifz

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.Portion
import app.quran.mushaf.data.today
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.Chevron
import app.quran.mushaf.design.DarkColors
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Dot
import app.quran.mushaf.design.HeroCard
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.NavBarSpace
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.dayAndMonth
import app.quran.mushaf.design.full
import app.quran.mushaf.design.label
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.amount_daily
import app.quran.mushaf.resources.amount_same
import app.quran.mushaf.resources.back_to_today
import app.quran.mushaf.resources.calendar_open
import app.quran.mushaf.resources.count_days
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.count_works
import app.quran.mushaf.resources.day_done
import app.quran.mushaf.resources.edit
import app.quran.mushaf.resources.ends_in_time
import app.quran.mushaf.resources.ends_juz
import app.quran.mushaf.resources.ends_on
import app.quran.mushaf.resources.ends_surah
import app.quran.mushaf.resources.icon_add_linear
import app.quran.mushaf.resources.icon_alt_arrow_down_linear
import app.quran.mushaf.resources.icon_alt_arrow_left_linear
import app.quran.mushaf.resources.icon_alt_arrow_up_linear
import app.quran.mushaf.resources.icon_calendar_linear
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_list_check_linear
import app.quran.mushaf.resources.icon_microphone_3_linear
import app.quran.mushaf.resources.icon_minus_circle_linear
import app.quran.mushaf.resources.icon_pen_2_linear
import app.quran.mushaf.resources.icon_restart_linear
import app.quran.mushaf.resources.missed_ask
import app.quran.mushaf.resources.my_plans
import app.quran.mushaf.resources.new_plan
import app.quran.mushaf.resources.no_portion
import app.quran.mushaf.resources.not_recited
import app.quran.mushaf.resources.pages_memorised
import app.quran.mushaf.resources.pages_memorised_all
import app.quran.mushaf.resources.pages_reviewed
import app.quran.mushaf.resources.plan_edit
import app.quran.mushaf.resources.plan_new
import app.quran.mushaf.resources.plan_new_note
import app.quran.mushaf.resources.plan_revision
import app.quran.mushaf.resources.plan_revision_note
import app.quran.mushaf.resources.portion_done
import app.quran.mushaf.resources.portion_done_of
import app.quran.mushaf.resources.recite_do
import app.quran.mushaf.resources.rest
import app.quran.mushaf.resources.rest_today
import app.quran.mushaf.resources.review_do
import app.quran.mushaf.resources.reviewed
import app.quran.mushaf.resources.revision
import app.quran.mushaf.resources.start_with
import app.quran.mushaf.resources.start_with_note
import app.quran.mushaf.resources.surah_name
import app.quran.mushaf.resources.tab_hifz
import app.quran.mushaf.resources.today_is
import app.quran.mushaf.resources.undo
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** What the hifz page asks the app to do. */
class HifzActions(
    val onNew: (revision: Boolean) -> Unit,
    val onPlans: () -> Unit,
    val onOpen: (Plan) -> Unit,
    val onEdit: (Plan) -> Unit,
    val onRecite: (Plan, review: Boolean) -> Unit,
    val onChange: (Plan) -> Unit,
)

/** A9. The day's work, with the days before and after it. */
@Composable
fun HifzScreen(plans: List<Plan>, today: Day, actions: HifzActions) {
    val overlays = overlays
    if (plans.isEmpty()) {
        FirstPlan(actions.onNew)
        return
    }
    var chosen by rememberSaveable { mutableStateOf<Int?>(null) }
    val day = chosen?.let(::Day)
    val active = plans.filter { !it.paused && (!it.finished || today in it.done) }
    val first = day?.let { it - it.weekday }
    Box(Modifier.fillMaxSize()) {
        Screen(
            {
                AppHeader(str(Res.string.tab_hifz), subtitle = {
                    Row(
                        Modifier.press(PillShape, str(Res.string.calendar_open)) { overlays.open { CalendarSheet(plans, today, day ?: today) { chosen = if (it == today) null else it.number; overlays.close() } } }.heightIn(min = 28.dp),
                        Arrangement.spacedBy(Space.s6), Alignment.CenterVertically,
                    ) {
                        Icon(Res.drawable.icon_calendar_linear, 18.dp, colors.textSecondary)
                        Label(if (first != null) first.dayAndMonth() + " – " + (first + 6).dayAndMonth() else today.full(), type.bodyM, colors.textSecondary, maxLines = 1)
                        Icon(Res.drawable.icon_alt_arrow_down_linear, 14.dp, colors.textSecondary)
                    }
                }) {
                    IconButton(Res.drawable.icon_list_check_linear, str(Res.string.my_plans), actions.onPlans)
                    IconButton(Res.drawable.icon_add_linear, str(Res.string.new_plan), { overlays.open { PlanKindSheet(actions.onNew) } })
                }
            },
            bottom = NavBarSpace + if (day != null) Size.s60 else 0.dp, side = Space.s20,
        ) {
            Timeline { if (day != null) Week(active, day, today, actions.onOpen) else Days(active, today, actions) }
        }
        if (day != null) Button(str(Res.string.back_to_today), { chosen = null }, Modifier.align(Alignment.BottomCenter).bottomInset().padding(bottom = 106.dp), size = ButtonSize.S)
    }
}

/** The page before there is any plan. */
@Composable
private fun FirstPlan(onNew: (Boolean) -> Unit) = Screen({ AppHeader(str(Res.string.tab_hifz)) }, bottom = NavBarSpace, side = Space.s24) {
    Label(str(Res.string.start_with), type.displayM, modifier = Modifier.padding(top = Space.s40))
    Label(str(Res.string.start_with_note), type.bodyL, colors.textSecondary, Modifier.padding(top = Space.s6, bottom = Space.s24))
    PlanKinds(onNew)
}

@Composable
private fun PlanKinds(onNew: (Boolean) -> Unit) = Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Space.s12)) {
    KindCard(Res.drawable.plan_new, colors.surfaceGoldSoft, str(Res.string.plan_new), str(Res.string.plan_new_note), Modifier.weight(1f)) { onNew(false) }
    KindCard(Res.drawable.plan_revision, colors.surfaceTint, str(Res.string.revision), str(Res.string.plan_revision_note), Modifier.weight(1f)) { onNew(true) }
}

@Composable
private fun KindCard(picture: DrawableResource, fill: Color, title: String, note: String, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.fillMaxHeight().card().press(CardShape, onClick = onClick).border(1.dp, if (colors === DarkColors) Color.Transparent else colors.borderDefault, CardShape).padding(start = Space.s8, end = Space.s8, top = Space.s8, bottom = Space.s18)) {
        Box(Modifier.fillMaxWidth().height(124.dp).background(fill, RoundedCornerShape(Radius.r20)), Alignment.Center) { Image(painterResource(picture), null, Modifier.size(140.dp, 100.dp)) }
        Label(title, type.headingS, modifier = Modifier.padding(start = Space.s10, end = Space.s10, top = Space.s14))
        Label(note, type.bodyS, colors.textSecondary, Modifier.padding(horizontal = Space.s10))
    }
}

/** B15 */
@Composable
internal fun PlanKindSheet(onNew: (Boolean) -> Unit) = Sheet(str(Res.string.new_plan)) { Box(Modifier.padding(top = Space.s10)) { PlanKinds(onNew) } }

/** The line that joins the days. */
@Composable
private fun Timeline(content: @Composable ColumnScope.() -> Unit) {
    val track = colors.surfaceTrack
    Column(Modifier.drawBehind {
        val x = 13.dp.toPx()
        drawRect(track, Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - x - 1.dp.toPx() else x - 1.dp.toPx(), 26.dp.toPx()), GeometrySize(2.dp.toPx(), (size.height - 52.dp.toPx()).coerceAtLeast(0f)))
    }, content = content)
}

private enum class DayMark { Done, Missed, Today, Coming, Chosen }

@Composable
private fun Mark(mark: DayMark) = Box(Modifier.size(26.dp), Alignment.Center) {
    val under = colors.surfacePage
    when (mark) {
        DayMark.Done -> { Dot(24.dp, under); Icon(Res.drawable.icon_check_circle_bold, 26.dp, colors.textBrand, str(Res.string.day_done)) }
        DayMark.Missed -> { Dot(26.dp, under); Icon(Res.drawable.icon_minus_circle_linear, 26.dp, colors.textAccent) }
        DayMark.Today -> { Box(Modifier.wrapContentSize(unbounded = true)) { Dot(38.dp, colors.surfaceGoldSoft) }; Dot(26.dp, colors.actionAccent) }
        DayMark.Coming -> Box(Modifier.size(14.dp).background(under, PillShape).border(2.dp, colors.borderStrong, PillShape))
        DayMark.Chosen -> Box(Modifier.size(26.dp).background(under, PillShape).border(7.dp, colors.borderBrand, PillShape))
    }
}

@Composable
private fun DayRow(mark: DayMark, name: String, note: String, modifier: Modifier = Modifier, strong: Boolean = false, arrow: DrawableResource? = null, noteStyle: TextStyle = type.bodyS) {
    Row(modifier.fillMaxWidth().heightIn(min = Size.s52), Arrangement.spacedBy(Space.s16), Alignment.CenterVertically) {
        Mark(mark)
        Label(name, if (strong) type.titleM else type.labelM, if (strong || mark == DayMark.Done || mark == DayMark.Missed) colors.textPrimary else colors.textSecondary)
        Row(Modifier.weight(1f), Arrangement.spacedBy(Space.s6, Alignment.End), Alignment.CenterVertically) {
            Label(note, noteStyle, colors.textSecondary, Modifier.weight(1f, fill = false), TextAlign.End)
            if (arrow != null) Icon(arrow, 18.dp, colors.textSecondary)
        }
    }
}

/** A day whose content is a card beside the line. */
@Composable
private fun OpenDay(mark: DayMark, name: String, content: @Composable ColumnScope.() -> Unit) {
    Row(Modifier.padding(top = Space.s8, bottom = Space.s12), Arrangement.spacedBy(Space.s16)) {
        Mark(mark)
        Column(Modifier.weight(1f)) {
            Label(name, type.titleM, modifier = Modifier.padding(bottom = if (mark == DayMark.Today) Space.s12 else Space.s10).semantics { heading() })
            Column(verticalArrangement = Arrangement.spacedBy(Space.s10), content = content)
        }
    }
}

private const val PAST_DAYS = 14
private const val COMING_DAYS = 6

@Composable
private fun Days(plans: List<Plan>, today: Day, actions: HifzActions) {
    val waiting = plans.filter { !it.revision && it.missed(today).isNotEmpty() }
    val missed = waiting.flatMap { it.missed(today) }.toSet()
    (PAST_DAYS downTo 1).map { today - it }.filter { day -> day in missed || plans.any { day in it.done } }.takeLast(3).forEach { day ->
        val done = plans.mapNotNull { plan -> plan.done[day]?.let { plan to it } }
        if (done.isEmpty()) DayRow(DayMark.Missed, day.short(), str(Res.string.not_recited)) else WorkRow(DayMark.Done, day, done, plans.size > 1)
    }
    OpenDay(DayMark.Today, str(Res.string.today_is, today.short())) {
        val now = plans.filter { it.portionOn(today, today) != null || it in waiting }
        now.forEach { plan ->
            when {
                today in plan.done -> DoneCard(plan, now.size > 1) { actions.onChange(plan.copy(done = plan.done - today)) }
                plan in waiting -> MissedCard(plan, today, actions.onChange)
                else -> PlanCard(plan, today, actions)
            }
        }
        if (now.isEmpty()) Label(str(Res.string.rest_today), type.bodyL, colors.textSecondary)
    }
    (1..60).asSequence().map { today + it }.map { day -> day to (plans - waiting).mapNotNull { plan -> plan.portionOn(day, today)?.let { plan to it } } }
        .filter { it.second.isNotEmpty() }.take(COMING_DAYS).toList().forEach { (day, work) -> key(day.number) { WorkRow(DayMark.Coming, day, work, plans.size > 1) } }
}

/** One day in a line. With more than one plan it opens in its place. */
@Composable
private fun WorkRow(mark: DayMark, day: Day, work: List<Pair<Plan, Portion>>, named: Boolean) {
    if (work.size == 1) {
        val (plan, portion) = work[0]
        DayRow(mark, day.short(), if (named) plan.shortName() + "، " + portion.label() else portion.label(), noteStyle = type.mushafS)
        return
    }
    var open by rememberSaveable { mutableStateOf(false) }
    val note = count(Res.string.count_works, work.size) + " · " + count(Res.string.count_pages, work.sumOf { it.second.pages })
    DayRow(mark, day.short(), note, Modifier.press { open = !open }, open, if (open) Res.drawable.icon_alt_arrow_up_linear else Res.drawable.icon_alt_arrow_down_linear)
    if (open) Column(Modifier.padding(start = 42.dp, top = Space.s2, bottom = Space.s10).card(RoundedCornerShape(Radius.r20)).padding(horizontal = Space.s16, vertical = Space.s2)) {
        work.forEachIndexed { i, (plan, portion) ->
            if (i > 0) Divider()
            Row(Modifier.heightIn(min = Size.s48), Arrangement.spacedBy(Space.s10), Alignment.CenterVertically) {
                PlanName(plan, 21.sp, modifier = Modifier.weight(1f))
                Label(plan.kind(), type.captionM, colors.textSecondary)
                Label(portion.label(), type.mushafS)
            }
        }
    }
}

@Composable
private fun PlanCard(plan: Plan, today: Day, actions: HifzActions) = HeroCard {
    Column(Modifier.padding(start = Space.s16, end = Space.s16, top = Space.s14)) {
        PlanName(plan, 32.sp, colors.textOnHero, Modifier.fillMaxWidth().press { actions.onOpen(plan) })
        Row(Modifier.padding(top = Space.s4), Arrangement.spacedBy(Space.s8)) {
            val portion = plan.portionOn(today, today)
            val review = plan.review(today)
            if (plan.revision && portion != null) {
                Work(Res.drawable.icon_restart_linear, str(Res.string.review_do), portion, false, Modifier.weight(1f)) { actions.onRecite(plan, false) }
            } else {
                if (review != null) Work(if (plan.reviewed == today) Res.drawable.icon_check_circle_bold else Res.drawable.icon_restart_linear, if (plan.reviewed == today) str(Res.string.reviewed) else str(Res.string.review_do), review, false, Modifier.weight(1f)) { actions.onRecite(plan, true) }
                if (portion != null) Work(Res.drawable.icon_microphone_3_linear, str(Res.string.recite_do), portion, true, Modifier.weight(1f)) { actions.onRecite(plan, false) }
            }
        }
        Divider(Modifier.padding(top = Space.s14), colors.overlayWhite18)
        Row(Modifier.heightIn(min = Size.s52), verticalAlignment = Alignment.CenterVertically) {
            Label(plan.kind() + " · " + str(Res.string.amount_daily, plan.amountText()), type.bodyS, colors.textOnHeroMuted, Modifier.weight(1f))
            Row(Modifier.press(PillShape, str(Res.string.plan_edit)) { actions.onEdit(plan) }.heightIn(min = Size.s44).padding(horizontal = Space.s4), Arrangement.spacedBy(Space.s8), Alignment.CenterVertically) {
                Icon(Res.drawable.icon_pen_2_linear, 20.dp, colors.textOnHero)
                Label(str(Res.string.edit), type.titleS, colors.textOnHero)
            }
        }
    }
}

@Composable
private fun Work(icon: DrawableResource, title: String, portion: Portion, main: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = if (main) colors.textOnGold else colors.textOnHero
    Column(modifier.press(RoundedCornerShape(Radius.r20), onClick = onClick).background(if (main) colors.actionGold else colors.overlayWhite10).heightIn(min = Size.s64).padding(horizontal = Space.s14, vertical = Space.s10)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s6), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, 18.dp, color)
            Label(title, type.titleS, color)
        }
        Label(portion.label(), type.mushafXs, if (main) color else colors.textOnHeroMuted)
    }
}

@Composable
private fun DoneCard(plan: Plan, several: Boolean, onUndo: () -> Unit) = Column(Modifier.fillMaxWidth().background(colors.surfaceMuted, CardShape).padding(start = Space.s20, end = Space.s20, top = Space.s18, bottom = Space.s8)) {
    Label(if (several) str(Res.string.portion_done_of, plan.shortName()) else str(Res.string.portion_done), type.headingM)
    val name = if (plan.surah != null) str(Res.string.surah_name, plan.shortName()) else plan.shortName()
    val note = if (plan.revision) str(Res.string.pages_reviewed, plan.pagesDone.arabic(), count(Res.string.count_pages, plan.pages), name)
    else if (plan.finished) str(Res.string.pages_memorised_all, name)
    else str(Res.string.pages_memorised, plan.pagesDone.arabic(), count(Res.string.count_pages, plan.pages), name)
    Label(note, type.bodyM, colors.textSecondary)
    Box(Modifier.press(PillShape, onClick = onUndo).heightIn(min = Size.s48).padding(end = Space.s16), Alignment.CenterStart) { Label(str(Res.string.undo), type.titleS) }
}

/** F53. The end moves, or the amount grows. */
@Composable
private fun MissedCard(plan: Plan, today: Day, onChange: (Plan) -> Unit) = HeroCard {
    Column(Modifier.padding(Space.s16)) {
        PlanName(plan, 32.sp, colors.textOnHero)
        Label(str(Res.string.missed_ask, count(Res.string.count_days, plan.missed(today).size)), type.headingS, colors.textOnHero, Modifier.padding(top = Space.s8, bottom = Space.s14))
        Column(verticalArrangement = Arrangement.spacedBy(Space.s8)) {
            Choice(str(Res.string.amount_same, plan.amountText()), str(Res.string.ends_on, plan.endsOn(today).full())) { onChange(plan.copy(settled = today)) }
            val more = plan.catchUp(today)
            if (more != null) Choice(str(Res.string.amount_daily, more.amountText()), str(Res.string.ends_in_time, more.endsOn(today).full())) { onChange(more.copy(settled = today)) }
        }
    }
}

@Composable
private fun Choice(title: String, note: String, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().press(RoundedCornerShape(Radius.r20), onClick = onClick).background(colors.overlayWhite10).heightIn(min = Size.s72).padding(horizontal = Space.s16), Arrangement.spacedBy(Space.s10), Alignment.CenterVertically,
) {
    Column(Modifier.weight(1f)) {
        Label(title, type.titleM, colors.textOnHero)
        Label(note, type.bodyS, colors.textOnHeroMuted)
    }
    Icon(Res.drawable.icon_alt_arrow_left_linear, 18.dp, colors.textOnHero)
}

/** F52. The whole week of a day from the calendar, with that day open. */
@Composable
private fun Week(plans: List<Plan>, chosen: Day, today: Day, onOpen: (Plan) -> Unit) {
    val first = chosen - chosen.weekday
    (0..6).map { first + it }.forEach { day ->
        val work = plans.mapNotNull { plan -> plan.portionOn(day, today)?.let { plan to it } }
        val done = plans.any { day in it.done }
        when {
            day == chosen -> OpenDay(if (done) DayMark.Done else DayMark.Chosen, day.short()) {
                if (work.isEmpty()) Label(emptyNote(plans, day), type.bodyL, colors.textSecondary)
                work.forEach { (plan, portion) -> WeekCard(plan, portion, day in plan.done) { onOpen(plan) } }
            }
            work.isEmpty() -> DayRow(DayMark.Coming, day.short(), emptyNote(plans, day))
            work.size == 1 && !work[0].first.revision && day == work[0].first.endsOn(today) -> DayRow(DayMark.Coming, day.short(), if (work[0].first.surah != null) str(Res.string.ends_surah) else str(Res.string.ends_juz))
            else -> key(day.number) { WorkRow(if (done) DayMark.Done else DayMark.Coming, day, work, plans.size > 1) }
        }
    }
}

@Composable
private fun emptyNote(plans: List<Plan>, day: Day) = if (plans.isNotEmpty() && plans.none { day.weekday in it.days }) str(Res.string.rest) else str(Res.string.no_portion)

@Composable
private fun WeekCard(plan: Plan, portion: Portion, done: Boolean, onClick: () -> Unit) = Column(Modifier.fillMaxWidth().card().press(CardShape, onClick = onClick).padding(horizontal = Space.s20, vertical = Space.s16)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PlanName(plan, 28.sp, modifier = Modifier.weight(1f))
        Chevron()
    }
    if (!plan.revision && plan.reviewFirst && !done && portion.first > plan.firstPage) WeekLine(str(Res.string.review_do), Portion(plan.firstPage, portion.first - 1), false)
    WeekLine(if (plan.revision) str(Res.string.review_do) else str(Res.string.recite_do), portion, true)
}

@Composable
private fun WeekLine(name: String, portion: Portion, strong: Boolean) = Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
    Label(name, type.bodyM, colors.textSecondary)
    Label(portion.label(), if (strong) type.mushafM else type.mushafS)
}
