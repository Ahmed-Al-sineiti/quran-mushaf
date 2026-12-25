package app.quran.mushaf.features.hifz

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Opening
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.Portion
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.ButtonStyle
import app.quran.mushaf.design.Chevron
import app.quran.mushaf.design.CutAyah
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.mushaf.PageMarks
import app.quran.mushaf.mushaf.PageView
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_other
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.count_words_in
import app.quran.mushaf.resources.icon_close_linear
import app.quran.mushaf.resources.icon_eye_linear
import app.quran.mushaf.resources.icon_eye_scan_linear
import app.quran.mushaf.resources.icon_list_linear
import app.quran.mushaf.resources.icon_microphone_3_bold
import app.quran.mushaf.resources.icon_notebook_2_linear
import app.quran.mushaf.resources.icon_pause_bold
import app.quran.mushaf.resources.last_page
import app.quran.mushaf.resources.left_n
import app.quran.mushaf.resources.listening_now
import app.quran.mushaf.resources.listening_trial
import app.quran.mushaf.resources.mic_off
import app.quran.mushaf.resources.mic_off_note
import app.quran.mushaf.resources.mushaf_open
import app.quran.mushaf.resources.n_of
import app.quran.mushaf.resources.page_again
import app.quran.mushaf.resources.page_done
import app.quran.mushaf.resources.page_next
import app.quran.mushaf.resources.page_number
import app.quran.mushaf.resources.page_perfect
import app.quran.mushaf.resources.pause
import app.quran.mushaf.resources.phone_settings
import app.quran.mushaf.resources.portion_finish
import app.quran.mushaf.resources.recite_alone
import app.quran.mushaf.resources.reciting
import app.quran.mushaf.resources.revision
import app.quran.mushaf.resources.session_end
import app.quran.mushaf.resources.session_paused
import app.quran.mushaf.resources.session_ready
import app.quran.mushaf.resources.show_ayah
import app.quran.mushaf.resources.show_word
import app.quran.mushaf.resources.start
import app.quran.mushaf.resources.start_ayah
import app.quran.mushaf.resources.stumbled
import app.quran.mushaf.resources.touch_words
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource

private const val WORD_MILLIS = 420L

/** A15. The page is covered, and its words appear while they are recited. */
@Composable
fun SessionScreen(plan: Plan, portion: Portion, review: Boolean, text: MushafText?, askForMicrophone: ((Boolean) -> Unit) -> Unit, openSettings: () -> Unit, onOpenPage: (Int) -> Unit, onClose: () -> Unit, onDone: () -> Unit) {
    val overlays = overlays
    val state = remember { SessionState(plan, portion) }
    val content = remember(text, state.page) { text?.page(state.page) }
    remember(content, state.from) { content?.let(state::prepare) }
    LaunchedEffect(state.phase, state.page) {
        while (state.phase == SessionPhase.Listening) {
            delay(WORD_MILLIS)
            if (state.phase == SessionPhase.Listening) state.next()
        }
    }
    val trial = str(Res.string.listening_trial)
    fun start() = askForMicrophone { allowed ->
        if (allowed) {
            state.alone = false
            state.phase = SessionPhase.Listening
            overlays.say(trial)
        } else {
            overlays.open { MicrophoneSheet(openSettings) { overlays.close(); state.alone = true; state.phase = SessionPhase.Paused } }
        }
    }
    Column(Modifier.fillMaxSize().background(colors.background).topInset(), horizontalAlignment = Alignment.CenterHorizontally) {
        SessionHeader(plan, state.page, review || plan.revision, onClose, onDone)
        Segments(state.page - portion.first + if (state.phase == SessionPhase.Ready) 0 else 1, portion.pages)
        if (content != null) {
            val uncovered = state.uncovered
            PageView(
                content, remember(content, uncovered, state.phase, state.helped, state.from) { PageMarks(lit = state::isLit, hidden = state::isHidden) },
                Modifier.weight(1f).widthIn(max = MaxWidth).fillMaxWidth().padding(horizontal = Space.s16, vertical = Space.s10),
                onAnyWord = { if (state.alone) state.touch(it) },
            )
        } else Spacer(Modifier.weight(1f))
        when (state.phase) {
            SessionPhase.Ready -> ReadyControls(startAyah(state, content), { overlays.open { StartAyahSheet(content, plan, text) { overlays.close(); state.startFrom(it) } } }, ::start) { onOpenPage(state.page) }
            SessionPhase.Result -> ResultPanel(state, onDone)
            else -> LiveControls(state) { if (state.phase == SessionPhase.Listening) state.phase = SessionPhase.Paused else start() }
        }
    }
}

private fun startAyah(state: SessionState, page: MushafPage?): Ayah? = state.from ?: page?.ayat(state.plan)?.firstOrNull()

private fun MushafPage.ayat(plan: Plan): List<Ayah> = lines.filterIsInstance<PageLine.Words>().flatMap { it.words }.map { it.ayah }.filter { plan.surah == null || it.surah == plan.surah }.distinct()

@Composable
private fun SessionHeader(plan: Plan, page: Int, review: Boolean, onClose: () -> Unit, onDone: () -> Unit) = BoxWithConstraints(Modifier.widthIn(max = MaxWidth).fillMaxWidth().heightIn(min = Size.s52).padding(horizontal = Space.s8), Alignment.Center) {
    // On a narrow screen the name leaves the middle, so it does not run under the button.
    val scale = LocalDensity.current.fontScale
    val name = if (maxWidth < 340.dp * scale) Modifier.padding(start = Size.s48, end = 104.dp * scale) else Modifier
    Column(name, horizontalAlignment = Alignment.CenterHorizontally) {
        PlanName(plan, 23.sp)
        val kind = if (review) str(Res.string.revision) else str(Res.string.reciting)
        Label(kind + " · " + str(Res.string.page_number, page.arabic()), type.mushafXxs, colors.textSecondary)
    }
    IconButton(Res.drawable.icon_close_linear, str(Res.string.session_end), onClose, Modifier.align(Alignment.CenterStart), IconButtonStyle.Ghost)
    Button(str(Res.string.portion_finish), onDone, Modifier.align(Alignment.CenterEnd), ButtonStyle.Secondary, ButtonSize.S, textStyle = type.titleXs)
}

@Composable
private fun Segments(done: Int, all: Int) {
    val description = str(Res.string.n_of, done.arabic(), all.arabic())
    Row(Modifier.widthIn(max = MaxWidth).fillMaxWidth().padding(horizontal = Space.s20, vertical = Space.s10).semantics { contentDescription = description }, Arrangement.spacedBy(if (all > 20) Space.s1 else Space.s4)) {
        repeat(all) { Box(Modifier.weight(1f).height(4.dp).background(if (it < done) colors.actionAccent else colors.surfaceTrack, RoundedCornerShape(Radius.r2))) }
    }
}

@Composable
private fun SideButton(icon: DrawableResource, text: String, onClick: () -> Unit) = Column(
    Modifier.widthIn(min = 84.dp).press(RoundedCornerShape(Radius.r20), onClick = onClick).heightIn(min = Size.s64), Arrangement.spacedBy(Space.s4, Alignment.CenterVertically), Alignment.CenterHorizontally,
) {
    Icon(icon)
    Label(text, type.captionM, colors.textSecondary, maxLines = 1)
}

@Composable
private fun Controls(title: String, strong: Boolean, content: @Composable RowScope.() -> Unit) = Column(Modifier.bottomInset().padding(start = Space.s12, end = Space.s12, bottom = Space.s22), Arrangement.spacedBy(Space.s8), Alignment.CenterHorizontally) {
    Label(title, if (strong) type.titleM else type.labelS, align = TextAlign.Center)
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s12), verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
private fun ReadyControls(ayah: Ayah?, onOther: () -> Unit, onStart: () -> Unit, onOpen: () -> Unit) = Controls(str(Res.string.session_ready, ayah?.number?.arabic().orEmpty()), true) {
    SideButton(Res.drawable.icon_list_linear, str(Res.string.ayah_other), onOther)
    IconButton(Res.drawable.icon_microphone_3_bold, str(Res.string.start), onStart, Modifier.border(8.dp, colors.surfaceMuted, PillShape), IconButtonStyle.Primary, Size.s76, iconSize = 32.dp)
    SideButton(Res.drawable.icon_notebook_2_linear, str(Res.string.mushaf_open), onOpen)
}

@Composable
private fun LiveControls(state: SessionState, onToggle: () -> Unit) {
    val live = state.phase == SessionPhase.Listening
    Controls(if (live) str(Res.string.listening_now) else if (state.alone) str(Res.string.touch_words) else str(Res.string.session_paused), false) {
        SideButton(Res.drawable.icon_eye_linear, str(Res.string.show_word), state::showWord)
        Wave(live)
        IconButton(if (live) Res.drawable.icon_pause_bold else Res.drawable.icon_microphone_3_bold, if (live) str(Res.string.pause) else str(Res.string.start), onToggle, Modifier.border(8.dp, colors.surfaceMuted, PillShape), IconButtonStyle.Primary, Size.s76, iconSize = 32.dp)
        Wave(live, Modifier.scale(-1f, 1f))
        SideButton(Res.drawable.icon_eye_scan_linear, str(Res.string.show_ayah), state::showAyah)
    }
}

/** From the button outwards, on the right of it. The wave on the left is its mirror. */
private val WaveHeights = listOf(6, 15, 7, 17, 15, 22)

@Composable
private fun Wave(live: Boolean, modifier: Modifier = Modifier) {
    val color = if (live) colors.actionAccent else colors.surfaceTrack
    val beat = if (live) rememberInfiniteTransition().animateFloat(0.5f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse)) else null
    Canvas(modifier.size(33.dp, 26.dp)) {
        WaveHeights.forEachIndexed { i, height ->
            val scale = beat?.value?.let { if (i % 2 == 0) it else 1.5f - it } ?: 0.4f
            val tall = height.dp.toPx() * scale
            drawRoundRect(color, Offset(i * 6.dp.toPx(), (size.height - tall) / 2), GeometrySize(3.dp.toPx(), tall), CornerRadius(1.5.dp.toPx()))
        }
    }
}

/** F50. How the page went. */
@Composable
private fun ResultPanel(state: SessionState, onDone: () -> Unit) = Column(Modifier.widthIn(max = MaxWidth).fillMaxWidth().card(RoundedCornerShape(topStart = Radius.r32, topEnd = Radius.r32), colors.surfaceSheet, floating = true).bottomInset().padding(start = Space.s20, end = Space.s20, top = Space.s18, bottom = Space.s24)) {
    Row(Modifier.fillMaxWidth().padding(start = Space.s4, end = Space.s4, bottom = Space.s14), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        val title = if (state.alone) str(Res.string.page_done) else if (state.helped == 0) str(Res.string.page_perfect) else str(Res.string.stumbled, count(Res.string.count_words_in, state.helped))
        Label(title, type.headingS)
        Label(if (state.isLast) str(Res.string.last_page) else str(Res.string.left_n, count(Res.string.count_pages, state.pagesLeft)), type.bodyS, colors.textSecondary)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s10)) {
        if (state.isLast) Button(str(Res.string.portion_finish), onDone, Modifier.weight(1.5f)) else Button(str(Res.string.page_next), state::nextPage, Modifier.weight(1.5f))
        Button(str(Res.string.page_again), state::repeatPage, Modifier.weight(1f), ButtonStyle.Secondary)
    }
}

/** F47 */
@Composable
private fun StartAyahSheet(page: MushafPage?, plan: Plan, text: MushafText?, onChoose: (Ayah) -> Unit) = Sheet(str(Res.string.start_ayah)) {
    val ayat = page?.ayat(plan).orEmpty()
    ayat.forEachIndexed { i, ayah ->
        Row(Modifier.fillMaxWidth().press { onChoose(ayah) }.heightIn(min = Size.s72), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
            Label(ayah.number.arabic(), type.titleM, colors.textSecondary, Modifier.width(34.dp))
            val opening = text?.verse(ayah)?.opening(6) ?: Opening.None
            CutAyah(opening.text, false, opening.goesOn, Modifier.weight(1f))
            Chevron()
        }
        if (i < ayat.lastIndex) Divider()
    }
}

/** B20 */
@Composable
private fun MicrophoneSheet(onSettings: () -> Unit, onAlone: () -> Unit) = Sheet(str(Res.string.mic_off), footer = {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s10)) {
        Button(str(Res.string.recite_alone), onAlone, Modifier.weight(1f))
        Button(str(Res.string.phone_settings), onSettings, Modifier.weight(1f), ButtonStyle.Secondary)
    }
}) { Label(str(Res.string.mic_off_note), type.bodyL, colors.textSecondary) }
