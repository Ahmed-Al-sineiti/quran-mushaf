package app.quran.mushaf.features.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.account_offline
import app.quran.mushaf.resources.bookmarks
import app.quran.mushaf.resources.create_account
import app.quran.mushaf.resources.create_note
import app.quran.mushaf.resources.icon_book_check_linear
import app.quran.mushaf.resources.icon_bookmark_linear
import app.quran.mushaf.resources.icon_notebook_2_linear
import app.quran.mushaf.resources.keep_note
import app.quran.mushaf.resources.keep_progress
import app.quran.mushaf.resources.kept_page
import app.quran.mushaf.resources.kept_plans
import app.quran.mushaf.resources.sign_in
import app.quran.mushaf.resources.sign_in_note
import app.quran.mushaf.resources.with_apple
import app.quran.mushaf.resources.with_google
import org.jetbrains.compose.resources.DrawableResource

enum class SignIn { Create, Enter, Keep }

/** B1. No account is opened yet: both buttons lead to the example account. */
@Composable
fun SignInSheet(kind: SignIn, onProvider: (String) -> Unit) {
    val title = when (kind) {
        SignIn.Create -> str(Res.string.create_account)
        SignIn.Enter -> str(Res.string.sign_in)
        SignIn.Keep -> str(Res.string.keep_progress)
    }
    Sheet(title) {
        val note = when (kind) {
            SignIn.Create -> str(Res.string.create_note)
            SignIn.Enter -> str(Res.string.sign_in_note)
            SignIn.Keep -> str(Res.string.keep_note)
        }
        Label(note, type.bodyM, colors.textSecondary, Modifier.padding(bottom = if (kind == SignIn.Keep) Space.s6 else Space.s16))
        if (kind == SignIn.Keep) {
            Kept(Res.drawable.icon_book_check_linear, str(Res.string.kept_plans))
            Kept(Res.drawable.icon_bookmark_linear, str(Res.string.bookmarks))
            Kept(Res.drawable.icon_notebook_2_linear, str(Res.string.kept_page), last = true)
            Spacer(Modifier.height(Space.s14))
        }
        Button(str(Res.string.with_google), { onProvider("Google") }, Modifier.fillMaxWidth())
        Button(str(Res.string.with_apple), { onProvider("Apple") }, Modifier.padding(top = Space.s10).fillMaxWidth(), ButtonStyle.Outline)
        if (kind == SignIn.Keep) Label(str(Res.string.account_offline), type.captionM, colors.textSecondary, Modifier.fillMaxWidth().padding(top = Space.s12), TextAlign.Center)
    }
}

@Composable
private fun Kept(icon: DrawableResource, text: String, last: Boolean = false) {
    Row(Modifier.heightIn(min = 50.dp), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
        Icon(icon)
        Label(text, type.bodyL)
    }
    if (!last) Divider()
}
