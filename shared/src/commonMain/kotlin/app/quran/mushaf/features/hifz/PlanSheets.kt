package app.quran.mushaf.features.hifz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Plan
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ConfirmSheet
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Wheel
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.done
import app.quran.mushaf.resources.evening
import app.quran.mushaf.resources.icon_pause_linear
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.icon_trash_bin_minimalistic_linear
import app.quran.mushaf.resources.morning
import app.quran.mushaf.resources.plan_delete
import app.quran.mushaf.resources.plan_delete_ask
import app.quran.mushaf.resources.plan_delete_done
import app.quran.mushaf.resources.plan_delete_empty
import app.quran.mushaf.resources.plan_delete_note
import app.quran.mushaf.resources.plan_of
import app.quran.mushaf.resources.plan_pause
import app.quran.mushaf.resources.plan_pause_note
import app.quran.mushaf.resources.plan_resume
import app.quran.mushaf.resources.plan_resume_note
import app.quran.mushaf.resources.remind_note
import app.quran.mushaf.resources.remind_when
import app.quran.mushaf.resources.undo
import org.jetbrains.compose.resources.DrawableResource

/** B16 */
@Composable
internal fun ReminderSheet(minutes: Int, onDone: (Int) -> Unit) {
    var half by remember { mutableIntStateOf(minutes / 720) }
    var hour by remember { mutableIntStateOf((minutes / 60 + 11) % 12) }
    var minute by remember { mutableIntStateOf(minutes % 60 / 5) }
    Sheet(str(Res.string.remind_when), footer = { Button(str(Res.string.done), { onDone(half * 720 + (hour + 1) % 12 * 60 + minute * 5) }, Modifier.fillMaxWidth()) }) {
        Label(str(Res.string.remind_note), type.bodyM, colors.textSecondary, Modifier.padding(bottom = Space.s8))
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxWidth().height(Size.s52).background(colors.surfaceMuted, RoundedCornerShape(Radius.r24)))
            Row {
                Wheel(listOf(str(Res.string.morning), str(Res.string.evening)), half, { half = it }, Modifier.weight(1.2f))
                Wheel((0 until 60 step 5).map { it.toString().padStart(2, '0').arabic() }, minute, { minute = it }, Modifier.weight(1f))
                Wheel((1..12).map { it.arabic() }, hour, { hour = it }, Modifier.weight(1f))
            }
        }
    }
}

/** B17 */
@Composable
internal fun PlanOptionsSheet(plan: Plan, onPause: () -> Unit, onDelete: () -> Unit) = Sheet(str(Res.string.plan_of, plan.shortName())) {
    if (plan.paused) Option(Res.drawable.icon_play_bold, str(Res.string.plan_resume), str(Res.string.plan_resume_note), false, onPause)
    else Option(Res.drawable.icon_pause_linear, str(Res.string.plan_pause), str(Res.string.plan_pause_note), false, onPause)
    Divider()
    Option(Res.drawable.icon_trash_bin_minimalistic_linear, str(Res.string.plan_delete), str(Res.string.plan_delete_note), true, onDelete)
}

@Composable
private fun Option(icon: DrawableResource, title: String, note: String, danger: Boolean, onClick: () -> Unit) {
    val color = if (danger) colors.textDanger else colors.textPrimary
    Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = 80.dp), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
        Box(Modifier.size(Size.s48).background(if (danger) colors.surfaceDangerSoft else colors.surfaceMuted, PillShape), Alignment.Center) { Icon(icon, tint = color) }
        Column {
            Label(title, type.titleM, color)
            Label(note, type.captionM, colors.textSecondary)
        }
    }
}

/** B18 */
@Composable
internal fun DeletePlanSheet(plan: Plan, onDelete: () -> Unit) = ConfirmSheet(
    str(Res.string.plan_delete_ask, plan.shortName()),
    if (plan.revision || plan.pagesDone == 0) str(Res.string.plan_delete_empty)
    else str(Res.string.plan_delete_done, count(Res.string.count_pages, plan.pagesDone), plan.pages.arabic()),
    str(Res.string.plan_delete), str(Res.string.undo), onDelete,
)
