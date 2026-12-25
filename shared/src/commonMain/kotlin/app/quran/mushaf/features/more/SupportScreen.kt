package app.quran.mushaf.features.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.TextField
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.finished
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_gallery_plus_linear
import app.quran.mushaf.resources.message_sent
import app.quran.mushaf.resources.message_sent_note
import app.quran.mushaf.resources.message_trial
import app.quran.mushaf.resources.send
import app.quran.mushaf.resources.support
import app.quran.mushaf.resources.support_about
import app.quran.mushaf.resources.support_bad_email
import app.quran.mushaf.resources.support_email
import app.quran.mushaf.resources.support_hint
import app.quran.mushaf.resources.support_image
import app.quran.mushaf.resources.support_image_later
import app.quran.mushaf.resources.support_no_message
import app.quran.mushaf.resources.support_what
import app.quran.mushaf.resources.topic_idea
import app.quran.mushaf.resources.topic_problem
import app.quran.mushaf.resources.topic_text

/** A20. Nothing leaves the phone yet: where the message goes is an open question. */
@Composable
fun SupportScreen(onBack: () -> Unit) {
    val overlays = overlays
    val imageLater = str(Res.string.support_image_later)
    val topics = listOf(str(Res.string.topic_problem), str(Res.string.topic_text), str(Res.string.topic_idea))
    var topic by rememberSaveable { mutableIntStateOf(0) }
    var message by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf(false) }
    val noMessage = message.isBlank()
    val badEmail = !Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+").matches(email.trim())
    Screen({ AppHeader(str(Res.string.support), onBack = onBack) }, footer = {
        Button(str(Res.string.send), {
            tried = true
            if (!noMessage && !badEmail) overlays.open { MessageSentSheet { overlays.close(); onBack() } }
        }, Modifier.fillMaxWidth())
    }, side = Space.s20) {
        Question(str(Res.string.support_about))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s8), verticalArrangement = Arrangement.spacedBy(Space.s8)) {
            topics.forEachIndexed { i, name ->
                val on = i == topic
                Box(
                    Modifier.clip(PillShape).background(if (on) colors.actionPrimary else colors.surfaceMuted).selectable(on, role = Role.RadioButton) { topic = i }.heightIn(min = Size.s44).padding(horizontal = Space.s16), Alignment.Center,
                ) { Label(name, if (on) type.titleS else type.titleS, if (on) colors.textOnPrimary else colors.textPrimary) }
            }
        }
        Question(str(Res.string.support_what))
        TextField(message, { message = it }, str(Res.string.support_hint), lines = 6, error = tried && noMessage)
        if (tried && noMessage) Problem(str(Res.string.support_no_message))
        Row(Modifier.press(PillShape) { overlays.say(imageLater) }.heightIn(min = Size.s48).padding(end = Space.s16), Arrangement.spacedBy(Space.s10), Alignment.CenterVertically) {
            Icon(Res.drawable.icon_gallery_plus_linear)
            Label(str(Res.string.support_image), type.titleS)
        }
        Question(str(Res.string.support_email))
        TextField(email, { email = it }, "name@example.com", keyboard = KeyboardType.Email, error = tried && badEmail)
        if (tried && badEmail) Problem(str(Res.string.support_bad_email))
    }
}

@Composable
private fun Question(text: String) = Label(text, type.titleM, modifier = Modifier.padding(top = Space.s20, bottom = Space.s10))

@Composable
private fun Problem(text: String) = Label(text, type.captionM, colors.textDanger, Modifier.padding(horizontal = Space.s18, vertical = Space.s6))

/** B23 */
@Composable
private fun MessageSentSheet(onDone: () -> Unit) = Sheet(str(Res.string.message_sent), onClose = onDone, footer = { Button(str(Res.string.finished), onDone, Modifier.fillMaxWidth()) }) {
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.s12), Alignment.CenterHorizontally) {
        Icon(Res.drawable.icon_check_circle_bold, 56.dp, colors.textSuccess)
        Label(str(Res.string.message_sent_note), type.bodyL, colors.textSecondary)
        Label(str(Res.string.message_trial), type.captionM, colors.textSecondary)
    }
}
