package app.quran.mushaf.app

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import app.quran.mushaf.data.Appearance
import app.quran.mushaf.data.reading
import app.quran.mushaf.data.rememberFiles
import app.quran.mushaf.data.rememberStore
import app.quran.mushaf.design.LocalOverlays
import app.quran.mushaf.design.NavBar
import app.quran.mushaf.design.OverlayHost
import app.quran.mushaf.design.Theme
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.floating
import app.quran.mushaf.design.str
import app.quran.mushaf.features.downloads.DownloadsScreen
import app.quran.mushaf.features.more.AboutScreen
import app.quran.mushaf.features.more.AccountScreen
import app.quran.mushaf.features.more.SignIn
import app.quran.mushaf.features.more.StatisticsScreen
import app.quran.mushaf.features.more.SupportScreen
import app.quran.mushaf.features.qiraat.AyahComparisonScreen
import app.quran.mushaf.features.qiraat.PageComparisonScreen
import app.quran.mushaf.features.reading.IndexScreen
import app.quran.mushaf.features.search.LocalPages
import app.quran.mushaf.features.search.SearchLayer
import app.quran.mushaf.features.start.FirstRiwayahScreen
import app.quran.mushaf.features.start.WelcomeScreen
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.download_failed

/** The only place that knows every feature. A feature never calls another one. */
@Composable
fun App() {
    val store = rememberStore()
    val files = rememberFiles()
    val phone = rememberPhone()
    val scope = rememberCoroutineScope()
    val app = remember { AppState(store, files, scope, phone) }
    LaunchedEffect(app) { app.load() }
    val stopped = str(Res.string.download_failed)
    LaunchedEffect(app.downloads.failures) { if (app.downloads.failures > 0) app.overlays.say(stopped) }

    val dark = when (app.user.appearance) {
        Appearance.Auto -> isSystemInDarkTheme()
        Appearance.Light -> false
        Appearance.Dark -> true
    }
    // The app is in Arabic whatever the phone's language is.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, LocalOverlays provides app.overlays, LocalPages provides app::pageOf) {
        Theme(dark) {
            SystemBars(lightIcons = dark || app.nav.route.hasDarkTop())
            Box(Modifier.fillMaxSize().background(colors.background)) {
                Content(app)
                if (app.search.open) SearchLayer(app.search, app.user, app.text, onOpen = app::read)
                OverlayHost(app.overlays)
            }
            BackHandler(app.canGoBack, app::back)
        }
    }
}

private fun Route?.hasDarkTop() = this == Route.Welcome || this == Route.FirstRiwayah || this is Route.NewPlan || this is Route.EditPlan || this is Route.PlanDetails || this is Route.PlanDone

/** Each screen keeps its place while another one is over it. */
@Composable
private fun Content(app: AppState) {
    val places = rememberSaveableStateHolder()
    val route = app.nav.route
    if (route != null) {
        places.SaveableStateProvider(route.toString()) { RouteContent(app, route) }
        DisposableEffect(route) { onDispose { if (app.nav.route == null) places.removeState(route.toString()) } }
    } else {
        places.SaveableStateProvider(app.nav.tab.name) { TabContent(app) }
    }
}

@Composable
private fun TabContent(app: AppState) {
    Box(Modifier.fillMaxSize()) {
        when (app.nav.tab) {
            Tab.Mushaf -> MushafTab(app)
            Tab.Hifz -> HifzTab(app)
            Tab.Qiraat -> QiraatTab(app)
            Tab.More -> MoreTab(app)
        }
        if (app.nav.tab != Tab.Mushaf || app.reading.selected == null && app.recitation.ayah == null) {
            NavBar(Items, app.nav.tab.ordinal, { app.nav.show(Tab.entries[it]) }, Modifier.align(Alignment.BottomCenter).floating())
        }
    }
}

@Composable
private fun RouteContent(app: AppState, route: Route) = when (route) {
    Route.Welcome -> WelcomeScreen(onStart = { app.nav.open(Route.FirstRiwayah) }, onSignIn = { app.signIn(SignIn.Enter) }, onCreate = { app.signIn(SignIn.Create) })
    Route.FirstRiwayah -> FirstRiwayahScreen(app.user, app.nav::back, onDone = { app.enter() })
    is Route.Index -> IndexScreen(route.tab, app.user, app.text, app.nav::back, onSearch = { app.search.show() }, onOpen = app::read)
    Route.Account -> AccountScreen(app.user, app.nav::back, onSignOut = { app.user.account = null; app.nav.back() })
    is Route.ChoosePlace, is Route.NewPlan, Route.Plans, is Route.PlanDetails, is Route.EditPlan, is Route.Session, is Route.PlanDone -> HifzRoute(app, route)
    Route.Statistics -> StatisticsScreen(app.nav::back)
    Route.Downloads -> DownloadsScreen(app.user, app.downloads, app.nav::back)
    Route.About -> AboutScreen(app.nav::back)
    Route.Support -> SupportScreen(app.nav::back)
    is Route.PageComparison -> PageComparisonScreen(route.page, route.base, route.other, app.text, app.nav::back) { ayah, base, other -> app.nav.open(Route.AyahComparison(ayah, base, other)) }
    is Route.AyahComparison -> AyahComparisonScreen(route.ayah, route.base, route.other, app.text, app.nav::back, app.phone::share)
}

private val Items = Tab.entries.map { it.item }
