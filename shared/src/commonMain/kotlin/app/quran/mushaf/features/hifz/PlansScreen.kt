package app.quran.mushaf.features.hifz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.today
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tag
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.dayAndMonth
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.ends_on
import app.quran.mushaf.resources.icon_add_linear
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_pause_circle_linear
import app.quran.mushaf.resources.memorised_now
import app.quran.mushaf.resources.my_plans
import app.quran.mushaf.resources.new_plan
import app.quran.mushaf.resources.of_pages
import app.quran.mushaf.resources.plan_finished
import app.quran.mushaf.resources.plan_paused_at
import app.quran.mushaf.resources.resume
import app.quran.mushaf.resources.review_it
import app.quran.mushaf.resources.revise_every
import app.quran.mushaf.resources.starts_today
import app.quran.mushaf.resources.today_pages

/** A11 */
@Composable
fun PlansScreen(plans: List<Plan>, today: Day, onBack: () -> Unit, onNew: (Boolean) -> Unit, onOpen: (Plan) -> Unit, onChange: (Plan) -> Unit, onReview: (Plan) -> Unit) {
    val overlays = overlays
    val (resting, active) = plans.partition { it.paused || it.finished }
    Screen({ AppHeader(str(Res.string.my_plans), onBack = onBack) { IconButton(Res.drawable.icon_add_linear, str(Res.string.new_plan), { overlays.open { PlanKindSheet(onNew) } }) } }, gap = Space.s12) {
        Row(Modifier.padding(horizontal = Space.s4), Arrangement.spacedBy(Space.s8), Alignment.CenterVertically) {
            Label(str(Res.string.memorised_now), type.bodyL, colors.textSecondary)
            Label(count(Res.string.count_pages, plans.filter { !it.revision }.sumOf { it.pagesDone }), type.displayM)
        }
        active.forEach { PlanItem(it, today) { onOpen(it) } }
        Column(Modifier.padding(horizontal = Space.s4)) {
            resting.forEachIndexed { i, plan ->
                if (i > 0) Divider()
                RestingRow(plan, onOpen = { onOpen(plan) }) { if (plan.finished) onReview(plan) else onChange(plan.copy(paused = false, settled = today)) }
            }
        }
    }
}

@Composable
private fun PlanItem(plan: Plan, today: Day, onClick: () -> Unit) = Column(Modifier.fillMaxWidth().card().press(CardShape, onClick = onClick).padding(start = Space.s18, end = Space.s18, top = Space.s12, bottom = Space.s14)) {
    Row(Modifier.heightIn(min = Size.s48), verticalAlignment = Alignment.CenterVertically) {
        PlanName(plan, 24.sp, modifier = Modifier.weight(1f))
        Tag(plan.kind(), if (plan.revision) colors.surfaceGoldSoft else colors.surfaceMuted)
    }
    PageBars(plan, today, 14.dp, colors.actionPrimary, colors.actionAccent, colors.surfaceTrack, Modifier.padding(top = Space.s8, bottom = Space.s10))
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        val portion = plan.portionOn(today, today)
        val now = when {
            plan.revision && portion != null -> str(Res.string.today_pages, count(Res.string.count_pages, portion.pages))
            plan.pagesDone > 0 -> str(Res.string.of_pages, plan.pagesDone.arabic(), count(Res.string.count_pages, plan.pages))
            portion != null -> str(Res.string.starts_today)
            else -> count(Res.string.count_pages, plan.pages)
        }
        Label(now, type.titleXs)
        Label(if (plan.revision) str(Res.string.revise_every, plan.cycleText()) else str(Res.string.ends_on, plan.endsOn(today).dayAndMonth()), type.bodyS, colors.textSecondary)
    }
}

/** A bar for every page: finished, for today, and left. */
@Composable
internal fun PageBars(plan: Plan, today: Day, height: Dp, done: Color, now: Color, left: Color, modifier: Modifier = Modifier) {
    val portion = plan.portionOn(today, today)
    val reached = if (plan.revision && portion != null) portion.first - plan.firstPage else plan.pagesDone
    Canvas(modifier.fillMaxWidth().height(height)) {
        val gap = (if (plan.pages > 20) 2.dp else 5.dp).toPx()
        val wide = (size.width - gap * (plan.pages - 1)) / plan.pages
        repeat(plan.pages) { i ->
            val page = plan.firstPage + i
            val color = if (portion != null && page in portion.first..portion.last && today !in plan.done) now else if (i < reached) done else left
            val x = i * (wide + gap)
            drawRoundRect(color, Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - x - wide else x, 0f), GeometrySize(wide, size.height), CornerRadius(2.dp.toPx()))
        }
    }
}

@Composable
private fun RestingRow(plan: Plan, onOpen: () -> Unit, onAction: () -> Unit) = Row(Modifier.fillMaxWidth().press(onClick = onOpen).heightIn(min = 66.dp), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
    Icon(if (plan.finished) Res.drawable.icon_check_circle_bold else Res.drawable.icon_pause_circle_linear, 26.dp, if (plan.finished) colors.actionPrimary else colors.textSecondary)
    Column(Modifier.weight(1f)) {
        PlanName(plan, 18.sp)
        val pages = count(Res.string.count_pages, plan.pages)
        Label(if (plan.finished) str(Res.string.plan_finished, pages) else str(Res.string.plan_paused_at, plan.pagesDone.arabic(), pages), type.captionM, colors.textSecondary)
    }
    Button(if (plan.finished) str(Res.string.review_it) else str(Res.string.resume), onAction, style = ButtonStyle.Secondary, size = ButtonSize.S)
}
