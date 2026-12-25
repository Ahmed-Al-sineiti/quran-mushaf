package app.quran.mushaf.app

import androidx.compose.runtime.Composable
import app.quran.mushaf.data.Account
import app.quran.mushaf.data.SampleAccount
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.features.more.MoreScreen
import app.quran.mushaf.features.more.SignIn
import app.quran.mushaf.features.more.SignInSheet
import app.quran.mushaf.features.start.BackupSheet
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.share_app_text

@Composable
internal fun MoreTab(app: AppState) {
    val shared = str(Res.string.share_app_text)
    MoreScreen(
        app.user,
        onSignIn = { app.signIn(SignIn.Keep) },
        onAccount = { app.nav.open(Route.Account) },
        onStatistics = { app.nav.open(Route.Statistics) },
        onDownloads = { app.nav.open(Route.Downloads) },
        onAbout = { app.nav.open(Route.About) },
        onSupport = { app.nav.open(Route.Support) },
        onShareApp = { app.phone.share(shared) },
    )
}

/** Ends the first opening. */
internal fun AppState.enter() {
    user.welcomed = true
    nav.show(Tab.Mushaf)
}

internal fun AppState.signIn(kind: SignIn) = overlays.open {
    SignInSheet(kind) { provider ->
        overlays.close()
        val account = Account(SampleAccount.name, provider)
        when (kind) {
            SignIn.Keep -> user.account = account
            SignIn.Create -> { user.account = account; nav.open(Route.FirstRiwayah) }
            SignIn.Enter -> overlays.open { BackupSheet { user.account = account; overlays.closeAll(); enter() } }
        }
    }
}
