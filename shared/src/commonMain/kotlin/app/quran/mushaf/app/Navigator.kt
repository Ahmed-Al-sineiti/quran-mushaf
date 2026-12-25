package app.quran.mushaf.app

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.data.Account
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.Statistics

/** The full screens that open over a tab. */
sealed interface Route {
    data object Welcome : Route
    data object FirstRiwayah : Route
    /** The surahs, the juzs or the bookmarks. */
    data class Index(val tab: Int = 0) : Route
    data object Account : Route
    data class ChoosePlace(val revision: Boolean) : Route
    data class NewPlan(val plan: Plan) : Route
    data object Plans : Route
    data class PlanDetails(val id: Int) : Route
    data class EditPlan(val id: Int) : Route
    data class Session(val id: Int, val review: Boolean) : Route
    data class PlanDone(val id: Int) : Route
    data object Statistics : Route
    data object Downloads : Route
    data object About : Route
    data object Support : Route
    data class PageComparison(val page: Int, val base: Riwayah, val other: Riwayah) : Route
    data class AyahComparison(val ayah: Ayah, val base: Riwayah, val other: Riwayah) : Route
}

/** Where the user is. Back leads to where they came from, as the map says. */
@Stable
class Navigator(welcomed: Boolean) {
    var tab by mutableStateOf(Tab.Mushaf)
        private set
    private val stack = mutableStateListOf<Route>()
    val route: Route? get() = stack.lastOrNull()

    init { if (!welcomed) stack += Route.Welcome }

    fun open(route: Route) { stack += route }

    /** Opens a screen in the place of the one on top. */
    fun replace(route: Route) {
        stack.removeLastOrNull()
        stack += route
    }

    fun show(tab: Tab) {
        stack.clear()
        this.tab = tab
    }

    fun back() { stack.removeLastOrNull() }

    /** Goes back until this screen, or to its tab when it is not open. */
    fun backTo(route: Route?) {
        while (stack.isNotEmpty() && stack.last() != route) stack.removeLast()
    }
}
