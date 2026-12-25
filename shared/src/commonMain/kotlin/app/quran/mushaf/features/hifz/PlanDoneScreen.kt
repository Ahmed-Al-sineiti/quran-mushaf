package app.quran.mushaf.features.hifz

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Plan
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.dayAndMonth
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.done_between
import app.quran.mushaf.resources.done_in_day
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.memorised_all
import app.quran.mushaf.resources.not_now
import app.quran.mushaf.resources.review_daily
import app.quran.mushaf.resources.review_plan_start
import app.quran.mushaf.resources.sky
import org.jetbrains.compose.resources.painterResource

/** F55 */
@Composable
fun PlanDoneScreen(plan: Plan, onReview: () -> Unit, onLater: () -> Unit) = Box(Modifier.fillMaxSize(), Alignment.TopCenter) {
    Image(painterResource(Res.drawable.sky), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    Column(Modifier.widthIn(max = MaxWidth).fillMaxSize().topInset().bottomInset().padding(start = Space.s24, end = Space.s24, bottom = Space.s36), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 120.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Res.drawable.icon_check_circle_bold, 56.dp, colors.textGold)
            Label(str(Res.string.memorised_all), type.headingM, colors.textOnHero, Modifier.padding(top = Space.s24))
            PlanName(plan, 72.sp, colors.textOnHero)
            val days = plan.done.keys.sortedBy { it.number }
            val from = days.firstOrNull() ?: plan.start
            val to = days.lastOrNull() ?: plan.start
            val pages = count(Res.string.count_pages, plan.pages)
            Label(if (from == to) str(Res.string.done_in_day, pages, to.dayAndMonth()) else str(Res.string.done_between, pages, from.dayAndMonth(), to.dayAndMonth()), type.bodyL, colors.textOnHeroMuted, Modifier.padding(top = Space.s14), TextAlign.Center)
        }
        Label(str(Res.string.review_daily), type.bodyL, colors.textOnHero, Modifier.padding(bottom = Space.s18))
        Button(str(Res.string.review_plan_start), onReview, Modifier.fillMaxWidth(), ButtonStyle.Gold)
        Button(str(Res.string.not_now), onLater, Modifier.padding(top = Space.s10).fillMaxWidth(), ButtonStyle.Glass)
    }
}
