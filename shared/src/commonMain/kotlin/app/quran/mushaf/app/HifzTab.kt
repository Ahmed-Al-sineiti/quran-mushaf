package app.quran.mushaf.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.surah
import app.quran.mushaf.data.today
import app.quran.mushaf.design.overlays
import app.quran.mushaf.features.hifz.ChoosePlaceScreen
import app.quran.mushaf.features.hifz.DeletePlanSheet
import app.quran.mushaf.features.hifz.HifzActions
import app.quran.mushaf.features.hifz.HifzScreen
import app.quran.mushaf.features.hifz.PlanDoneScreen
import app.quran.mushaf.features.hifz.PlanForm
import app.quran.mushaf.features.hifz.PlanOptionsSheet
import app.quran.mushaf.features.hifz.PlanScreen
import app.quran.mushaf.features.hifz.PlansScreen
import app.quran.mushaf.features.hifz.SessionScreen

@Composable
internal fun HifzTab(app: AppState) {
    val today = today()
    HifzScreen(app.user.plans, today, remember(app) {
        HifzActions(
            onNew = { app.overlays.closeAll(); app.nav.open(Route.ChoosePlace(it)) },
            onPlans = { app.nav.open(Route.Plans) },
            onOpen = { app.nav.open(Route.PlanDetails(it.id)) },
            onEdit = { app.nav.open(Route.EditPlan(it.id)) },
            onRecite = { plan, review -> app.nav.open(Route.Session(plan.id, review)) },
            onChange = app::change,
        )
    })
}

/** The screens of memorising that open over the tabs. */
@Composable
internal fun HifzRoute(app: AppState, route: Route) {
    val nav = app.nav
    val today = today()
    when (route) {
        is Route.ChoosePlace -> ChoosePlaceScreen(route.revision, app.text, nav::back, onSurah = { app.startPlan(it, null, route.revision) }, onJuz = { app.startPlan(null, it, route.revision) })
        is Route.NewPlan -> PlanForm(route.plan, null, today, nav::back, onOptions = {}) { app.change(it); nav.show(Tab.Hifz) }
        Route.Plans -> PlansScreen(
            app.user.plans, today, nav::back,
            onNew = { app.overlays.closeAll(); nav.open(Route.ChoosePlace(it)) },
            onOpen = { nav.open(Route.PlanDetails(it.id)) }, onChange = app::change, onReview = { app.startPlan(it.surah, it.juz, true) },
        )
        is Route.PlanDetails -> app.WithPlan(route.id) { plan -> PlanScreen(plan, today, nav::back, { app.planOptions(plan) }) { nav.open(Route.EditPlan(plan.id)) } }
        is Route.EditPlan -> app.WithPlan(route.id) { plan -> PlanForm(plan, plan, today, nav::back, { app.planOptions(plan) }) { app.change(it); nav.back() } }
        is Route.Session -> app.WithPlan(route.id) { plan ->
            val portion = remember { if (route.review) plan.review(today) else plan.portionOn(today, today) }
            if (portion != null) SessionScreen(
                plan, portion, route.review, app.text, app.phone::askForMicrophone, app.phone::openSettings, { app.read(it) }, nav::back,
                onDone = { app.finish(plan, route.review) },
            )
        }
        is Route.PlanDone -> app.WithPlan(route.id) { plan -> PlanDoneScreen(plan, onReview = { nav.show(Tab.Hifz); app.startPlan(plan.surah, plan.juz, true) }, onLater = { nav.show(Tab.Hifz) }) }
        else -> {}
    }
}

@Composable
private fun AppState.WithPlan(id: Int, content: @Composable (Plan) -> Unit) { user.plans.find { it.id == id }?.let { content(it) } }

/** Saves a plan, new or old. */
private fun AppState.change(plan: Plan) {
    val plans = user.plans
    user.plans = if (plans.any { it.id == plan.id }) plans.map { if (it.id == plan.id) plan else it } else plans + plan
}

/** Opens the form of a new plan, or the plan itself when the same one is already there. */
private fun AppState.startPlan(surah: Int?, juz: Int?, revision: Boolean) {
    val same = user.plans.find { it.surah == surah && it.juz == juz && it.revision == revision && !it.finished }
    if (same != null) {
        nav.open(Route.PlanDetails(same.id))
        return
    }
    val today = today()
    val plan = Plan((user.plans.maxOfOrNull { it.id } ?: 0) + 1, surah, juz, revision, start = today, settled = today)
    nav.open(Route.NewPlan(plan.copy(amount = if (revision) minOf(2, plan.total) else 1)))
}

private fun AppState.planOptions(plan: Plan) = overlays.open {
    PlanOptionsSheet(
        plan,
        onPause = { change(plan.copy(paused = !plan.paused, settled = today())); overlays.closeAll() },
        onDelete = {
            overlays.open {
                DeletePlanSheet(plan) {
                    overlays.closeAll()
                    nav.show(Tab.Hifz)
                    user.plans = user.plans.filter { it.id != plan.id }
                }
            }
        },
    )
}

private fun AppState.finish(plan: Plan, review: Boolean) {
    val today = today()
    val after = if (review) plan.copy(reviewed = today) else if (today in plan.done) plan else plan.finish(today)
    change(after)
    if (after.finished && !plan.finished) nav.replace(Route.PlanDone(plan.id)) else nav.back()
}
