package app.quran.mushaf.features.hifz

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.PlanUnit
import app.quran.mushaf.data.today
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.DarkColors
import app.quran.mushaf.design.Dot
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.LimitedText
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.Ornament
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.form
import app.quran.mushaf.design.full
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.timeOf
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.back
import app.quran.mushaf.resources.ends_at
import app.quran.mushaf.resources.how_much
import app.quran.mushaf.resources.how_much_revise
import app.quran.mushaf.resources.icon_add_linear
import app.quran.mushaf.resources.icon_alt_arrow_down_linear
import app.quran.mushaf.resources.icon_arrow_right_linear
import app.quran.mushaf.resources.icon_bell_linear
import app.quran.mushaf.resources.icon_menu_dots_bold
import app.quran.mushaf.resources.icon_minus_linear
import app.quran.mushaf.resources.instead_of
import app.quran.mushaf.resources.less
import app.quran.mushaf.resources.more_amount
import app.quran.mushaf.resources.new_plan
import app.quran.mushaf.resources.ornament_dial
import app.quran.mushaf.resources.ornament_dial_dark
import app.quran.mushaf.resources.ornament_header
import app.quran.mushaf.resources.plan_edit
import app.quran.mushaf.resources.plan_options
import app.quran.mushaf.resources.plan_revision
import app.quran.mushaf.resources.plan_save
import app.quran.mushaf.resources.plan_start
import app.quran.mushaf.resources.reminder_time
import app.quran.mushaf.resources.revise_all
import app.quran.mushaf.resources.revision_start
import app.quran.mushaf.resources.then_again
import app.quran.mushaf.resources.unit_ayat
import app.quran.mushaf.resources.unit_pages
import app.quran.mushaf.resources.unit_quarters
import app.quran.mushaf.resources.unit_tab_ayat
import app.quran.mushaf.resources.unit_tab_pages
import app.quran.mushaf.resources.unit_tab_quarters
import app.quran.mushaf.resources.weekday_names
import app.quran.mushaf.resources.which_days
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The dark top of the plan screens. */
@Composable
internal fun PlanTop(ornament: DrawableResource, tall: Dp, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(bottomStart = Radius.r32, bottomEnd = Radius.r32)
    Box(Modifier.fillMaxWidth().clip(shape).background(colors.surfaceHero), Alignment.TopCenter) {
        Ornament(ornament, 393.dp, tall)
        Column(Modifier.topInset().widthIn(max = MaxWidth).fillMaxWidth().padding(horizontal = Space.s16), content = content)
    }
}

/** A10 and A14. A new plan, or an old one with its [original]. */
@Composable
fun PlanForm(first: Plan, original: Plan?, today: Day, onBack: () -> Unit, onOptions: () -> Unit, onSave: (Plan) -> Unit) {
    val overlays = overlays
    var plan by remember { mutableStateOf(first) }
    val title = if (original != null) str(Res.string.plan_edit) else if (plan.revision) str(Res.string.plan_revision) else str(Res.string.new_plan)
    Column(Modifier.fillMaxSize().background(colors.background), horizontalAlignment = Alignment.CenterHorizontally) {
        PlanTop(Res.drawable.ornament_header, 264.dp) {
            Row(Modifier.heightIn(min = Size.s52), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
                IconButton(Res.drawable.icon_arrow_right_linear, str(Res.string.back), onBack, style = IconButtonStyle.Glass)
                Label(title, type.headingM, colors.textOnHero, Modifier.weight(1f).semantics { heading() })
                if (original != null) IconButton(Res.drawable.icon_menu_dots_bold, str(Res.string.plan_options), onOptions, style = IconButtonStyle.HeroSoft)
            }
            Column(Modifier.padding(start = Space.s8, end = Space.s8, top = Space.s12, bottom = Space.s24)) {
                PlanName(plan, 38.sp, colors.textOnHero)
                End(plan, original, today)
            }
        }
        Column(Modifier.weight(1f).widthIn(max = MaxWidth).verticalScroll(rememberScrollState()).padding(horizontal = Space.s24, vertical = Space.s18)) {
            Label(if (plan.revision) str(Res.string.how_much_revise) else str(Res.string.how_much), type.titleM, modifier = Modifier.padding(bottom = Space.s10))
            Tabs(listOf(str(Res.string.unit_tab_pages), str(Res.string.unit_tab_ayat), str(Res.string.unit_tab_quarters)), plan.unit.ordinal, { plan = plan.with(PlanUnit.entries[it]) }, raised = true)
            Amount(plan) { plan = plan.copy(amount = it) }
            Label(str(Res.string.which_days), type.titleM, modifier = Modifier.padding(top = Space.s12, bottom = Space.s10))
            WeekDays(plan.days) { plan = plan.copy(days = it) }
            Row(
                Modifier.padding(top = Space.s12).fillMaxWidth().press { overlays.open { ReminderSheet(plan.reminder ?: 300) { plan = plan.copy(reminder = it); overlays.close() } } }.heightIn(min = Size.s56),
                Arrangement.spacedBy(Space.s12), Alignment.CenterVertically,
            ) {
                Icon(Res.drawable.icon_bell_linear)
                Label(str(Res.string.reminder_time), type.titleM, modifier = Modifier.weight(1f))
                Row(Modifier.background(colors.surfaceMuted, PillShape).heightIn(min = Size.s44).padding(start = Space.s16, end = Space.s12), Arrangement.spacedBy(Space.s6), Alignment.CenterVertically) {
                    Label(timeOf(plan.reminder ?: 300), type.labelM)
                    Icon(Res.drawable.icon_alt_arrow_down_linear, 16.dp)
                }
            }
        }
        val save = if (original != null) str(Res.string.plan_save) else if (plan.revision) str(Res.string.revision_start) else str(Res.string.plan_start)
        Button(save, { onSave(plan) }, Modifier.bottomInset().widthIn(max = MaxWidth).fillMaxWidth().padding(start = Space.s20, end = Space.s20, top = Space.s8, bottom = Space.s20))
    }
}

/** Each unit begins from a usual amount, and never from more than the whole. */
private fun Plan.with(unit: PlanUnit): Plan {
    if (unit == this.unit) return this
    val next = copy(unit = unit, amount = 1)
    val usual = when (unit) {
        PlanUnit.Pages -> if (revision) 2 else 1
        PlanUnit.Ayat -> 10
        PlanUnit.Quarters -> 1
    }
    return next.copy(amount = usual.coerceAtMost(next.total))
}

@Composable
private fun End(plan: Plan, original: Plan?, today: Day) {
    val (before, value) = if (plan.revision) str(Res.string.revise_all) to plan.cycleText() else str(Res.string.ends_at) to plan.endsOn(today).full()
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s4)) {
        Label(before, type.bodyL, colors.textOnHero)
        Label(value, type.titleM, colors.textGold)
    }
    val old = original?.endsOn(today)
    if (plan.revision) Label(str(Res.string.then_again), type.bodyS, colors.textOnHeroMuted)
    else if (old != null && old != plan.endsOn(today)) Label(str(Res.string.instead_of, old.full()), type.bodyS, colors.textOnHeroMuted)
}

@Composable
private fun Amount(plan: Plan, onChange: (Int) -> Unit) {
    val noun = form(when (plan.unit) {
        PlanUnit.Pages -> Res.string.unit_pages
        PlanUnit.Ayat -> Res.string.unit_ayat
        PlanUnit.Quarters -> Res.string.unit_quarters
    }, plan.amount)
    Row(Modifier.fillMaxWidth().padding(start = Space.s4, end = Space.s4, top = Space.s12), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Step(Res.drawable.icon_minus_linear, str(Res.string.less), plan.amount > 1) { onChange(plan.amount - 1) }
        Box(Modifier.size(148.dp), Alignment.Center) {
            Dot(102.dp, colors.surfaceCard)
            Image(painterResource(if (colors === DarkColors) Res.drawable.ornament_dial_dark else Res.drawable.ornament_dial), null, Modifier.fillMaxSize())
            LimitedText {
                Column(Modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
                    Label(plan.amount.arabic(), type.displayL.copy(lineHeight = 46.sp))
                    Label(noun, type.bodyS, colors.textSecondary)
                }
            }
        }
        Step(Res.drawable.icon_add_linear, str(Res.string.more_amount), plan.amount < plan.total) { onChange(plan.amount + 1) }
    }
}

@Composable
private fun Step(icon: DrawableResource, name: String, enabled: Boolean, onClick: () -> Unit) = Box(
    Modifier.alpha(if (enabled) 1f else 0.4f).size(Size.s60).card(PillShape, colors.surfaceRaised, floating = true).border(1.dp, if (colors === DarkColors) Color.Transparent else colors.borderStrong, PillShape).press(PillShape, name, enabled, onClick = onClick), Alignment.Center,
) { Icon(icon, 24.dp, description = name) }

@Composable
private fun WeekDays(days: Set<Int>, onChange: (Set<Int>) -> Unit) {
    val names = str(Res.string.weekday_names).split('|')
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        WeekLetters.forEachIndexed { i, letter ->
            val on = i in days
            val shape = RoundedCornerShape(Radius.r20)
            Column(
                Modifier.size(Size.s44, Size.s52).clip(shape).background(if (on) colors.surfaceMuted else Color.Transparent).border(1.dp, if (on) Color.Transparent else colors.borderStrong, shape)
                    // At least one day stays.
                    .toggleable(on, role = Role.Checkbox) { if (it || days.size > 1) onChange(if (it) days + i else days - i) }
                    .clearAndSetSemantics { contentDescription = names[i]; selected = on },
                Arrangement.Center, Alignment.CenterHorizontally,
            ) {
                Label(letter, if (on) type.titleM else type.bodyL, if (on) colors.textPrimary else colors.textSecondary)
                Dot(6.dp, if (on) colors.actionAccent else Color.Transparent)
            }
        }
    }
}
