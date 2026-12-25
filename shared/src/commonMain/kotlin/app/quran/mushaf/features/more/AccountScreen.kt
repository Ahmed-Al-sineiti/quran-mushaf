package app.quran.mushaf.features.more

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.CardSection
import app.quran.mushaf.design.ConfirmSheet
import app.quran.mushaf.design.InfoRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ListRow
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.account
import app.quran.mushaf.resources.bookmarks
import app.quran.mushaf.resources.count_marks
import app.quran.mushaf.resources.count_plans
import app.quran.mushaf.resources.delete_account
import app.quran.mushaf.resources.delete_account_ask
import app.quran.mushaf.resources.delete_account_do
import app.quran.mushaf.resources.delete_account_note
import app.quran.mushaf.resources.hifz_plans
import app.quran.mushaf.resources.icon_logout_2_linear
import app.quran.mushaf.resources.icon_trash_bin_minimalistic_linear
import app.quran.mushaf.resources.last_save
import app.quran.mushaf.resources.now
import app.quran.mushaf.resources.sign_out
import app.quran.mushaf.resources.sign_out_note
import app.quran.mushaf.resources.signed_with
import app.quran.mushaf.resources.undo

/** A17 */
@Composable
fun AccountScreen(user: UserData, onBack: () -> Unit, onSignOut: () -> Unit) {
    val overlays = overlays
    val account = user.account ?: return
    Screen({ AppHeader(str(Res.string.account), onBack = onBack) }, gap = Space.s14) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(account, 84.dp, type.displayM)
            Label(account.name, type.headingL, modifier = Modifier.padding(top = Space.s12))
            Label(str(Res.string.signed_with, account.provider), type.bodyM, colors.textSecondary)
        }
        CardSection(vertical = Space.s2) {
            InfoRow(str(Res.string.last_save), str(Res.string.now), height = Size.s56)
            InfoRow(str(Res.string.hifz_plans), count(Res.string.count_plans, user.plans.size), height = Size.s56)
            InfoRow(str(Res.string.bookmarks), count(Res.string.count_marks, user.bookmarks.size), last = true, height = Size.s56)
        }
        CardSection(vertical = Space.s2) {
            ListRow(str(Res.string.sign_out), onSignOut, Res.drawable.icon_logout_2_linear, height = Size.s60, chevron = false)
            ListRow(
                str(Res.string.delete_account),
                {
                    overlays.open {
                        ConfirmSheet(
                            str(Res.string.delete_account_ask),
                            str(Res.string.delete_account_note),
                            str(Res.string.delete_account_do), str(Res.string.undo), onSignOut,
                        )
                    }
                },
                Res.drawable.icon_trash_bin_minimalistic_linear, last = true, height = Size.s60, color = colors.textDanger, chevron = false,
            )
        }
        Label(str(Res.string.sign_out_note), type.bodyS, colors.textSecondary, Modifier.padding(horizontal = Space.s8))
    }
}
