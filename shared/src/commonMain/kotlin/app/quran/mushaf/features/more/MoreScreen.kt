package app.quran.mushaf.features.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Account
import app.quran.mushaf.data.Appearance
import app.quran.mushaf.data.UserData
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.CardSection
import app.quran.mushaf.design.Chevron
import app.quran.mushaf.design.HeroCard
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ListRow
import app.quran.mushaf.design.NavBarSpace
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.about
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.about
import app.quran.mushaf.resources.appearance
import app.quran.mushaf.resources.appearance_auto
import app.quran.mushaf.resources.appearance_dark
import app.quran.mushaf.resources.appearance_light
import app.quran.mushaf.resources.count_marks
import app.quran.mushaf.resources.count_plans
import app.quran.mushaf.resources.downloads
import app.quran.mushaf.resources.icon_chart_2_linear
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_download_minimalistic_linear
import app.quran.mushaf.resources.icon_global_linear
import app.quran.mushaf.resources.icon_info_circle_linear
import app.quran.mushaf.resources.icon_question_circle_linear
import app.quran.mushaf.resources.icon_share_linear
import app.quran.mushaf.resources.icon_text_field_linear
import app.quran.mushaf.resources.keep_progress
import app.quran.mushaf.resources.language
import app.quran.mushaf.resources.more_title
import app.quran.mushaf.resources.only_here
import app.quran.mushaf.resources.only_here_count
import app.quran.mushaf.resources.progress_saved
import app.quran.mushaf.resources.share_app
import app.quran.mushaf.resources.sign_in_now
import app.quran.mushaf.resources.statistics
import app.quran.mushaf.resources.support
import app.quran.mushaf.resources.tafsir_size

/** A16 */
@Composable
fun MoreScreen(
    user: UserData,
    onSignIn: () -> Unit,
    onAccount: () -> Unit,
    onStatistics: () -> Unit,
    onDownloads: () -> Unit,
    onAbout: () -> Unit,
    onSupport: () -> Unit,
    onShareApp: () -> Unit,
) {
    val overlays = overlays
    Screen({ AppHeader(str(Res.string.more_title)) }, bottom = NavBarSpace, gap = Space.s14) {
        val account = user.account
        if (account == null) SignInCard(user, onSignIn) else AccountCard(account, onAccount)
        CardSection(vertical = Space.s8) {
            Label(str(Res.string.appearance), type.titleS, modifier = Modifier.padding(top = Space.s6, bottom = Space.s10))
            Tabs(listOf(str(Res.string.appearance_auto), str(Res.string.appearance_light), str(Res.string.appearance_dark)), user.appearance.ordinal, { user.appearance = Appearance.entries[it] })
            ListRow(str(Res.string.tafsir_size), { overlays.open { TafsirSizeSheet(user) } }, Res.drawable.icon_text_field_linear, user.tafsirSize.label())
            ListRow(str(Res.string.language), { overlays.open { LanguageSheet(user) } }, Res.drawable.icon_global_linear, user.language.label, last = true)
        }
        CardSection(vertical = Space.s2) {
            ListRow(str(Res.string.statistics), onStatistics, Res.drawable.icon_chart_2_linear)
            ListRow(str(Res.string.downloads), onDownloads, Res.drawable.icon_download_minimalistic_linear)
            ListRow(str(Res.string.about), onAbout, Res.drawable.icon_info_circle_linear)
            ListRow(str(Res.string.support), onSupport, Res.drawable.icon_question_circle_linear)
            ListRow(str(Res.string.share_app), onShareApp, Res.drawable.icon_share_linear, last = true)
        }
    }
}

@Composable
private fun SignInCard(user: UserData, onSignIn: () -> Unit) = HeroCard(small = true) {
    Column(Modifier.padding(horizontal = Space.s18, vertical = Space.s16)) {
        Label(str(Res.string.keep_progress), type.headingS, colors.textOnHero)
        val plans = count(Res.string.count_plans, user.plans.size)
        val marks = count(Res.string.count_marks, user.bookmarks.size)
        val note = if (user.plans.isEmpty() && user.bookmarks.isEmpty()) str(Res.string.only_here) else str(Res.string.only_here_count, plans, marks)
        Label(note, type.bodyS, colors.textOnHeroMuted, Modifier.padding(top = Space.s2, bottom = Space.s14))
        Button(str(Res.string.sign_in_now), onSignIn, style = ButtonStyle.Gold, size = ButtonSize.S)
    }
}

@Composable
private fun AccountCard(account: Account, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().card().press(onClick = onClick).padding(horizontal = Space.s18, vertical = Space.s14),
    Arrangement.spacedBy(Space.s14), Alignment.CenterVertically,
) {
    Avatar(account, Size.s52, type.headingL)
    Column(Modifier.weight(1f)) {
        Label(account.name, type.titleM)
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s6), verticalAlignment = Alignment.CenterVertically) {
            Icon(Res.drawable.icon_check_circle_bold, 18.dp, colors.textSuccess)
            Label(str(Res.string.progress_saved), type.bodyS, colors.textSecondary)
        }
    }
    Chevron()
}

@Composable
internal fun Avatar(account: Account, size: Dp, style: TextStyle) = Box(Modifier.size(size).background(colors.surfaceAvatar, PillShape), Alignment.Center) { Label(account.name.take(1), style) }
