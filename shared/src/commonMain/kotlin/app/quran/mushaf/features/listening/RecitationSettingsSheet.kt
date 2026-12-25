package app.quran.mushaf.features.listening

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.audio.Recitation
import app.quran.mushaf.audio.Repeat
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Reciters
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.Chevron
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Wheel
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.range_from
import app.quran.mushaf.resources.range_times
import app.quran.mushaf.resources.range_to
import app.quran.mushaf.resources.recitation_go
import app.quran.mushaf.resources.recitation_settings
import app.quran.mushaf.resources.reciter
import app.quran.mushaf.resources.repeat
import app.quran.mushaf.resources.repeat_ayah
import app.quran.mushaf.resources.repeat_ayah_note
import app.quran.mushaf.resources.repeat_none
import app.quran.mushaf.resources.repeat_none_note
import app.quran.mushaf.resources.repeat_range
import app.quran.mushaf.resources.repeat_surah
import app.quran.mushaf.resources.repeat_surah_note
import app.quran.mushaf.resources.speed
import app.quran.mushaf.resources.speed_normal
import kotlin.math.roundToInt

/** B11 */
@Composable
fun RecitationSettingsSheet(recitation: Recitation, user: UserData, text: MushafText?, onReciter: () -> Unit) {
    val overlays = overlays
    val ayah = recitation.ayah ?: return
    Sheet(str(Res.string.recitation_settings), footer = { Button(str(Res.string.recitation_go), { recitation.applyRepeat(); overlays.close() }, Modifier.fillMaxWidth()) }) {
        Row(Modifier.fillMaxWidth().press(onClick = onReciter).heightIn(min = Size.s60), Arrangement.spacedBy(Space.s10), Alignment.CenterVertically) {
            Label(str(Res.string.reciter), type.bodyL, colors.textSecondary, Modifier.weight(1f))
            Label(Reciters.first { it.id == user.reciter }.name, type.titleM, maxLines = 1)
            Chevron()
        }
        Divider()
        Label(str(Res.string.speed), type.titleM, modifier = Modifier.padding(top = Space.s12))
        SpeedRuler(user.speed) { user.speed = it }
        Label(str(Res.string.repeat), type.titleM, modifier = Modifier.padding(top = Space.s8))
        RepeatChoice(recitation.repeat) { recitation.repeat = it }
        val surahName = surah(ayah.surah).name
        when (recitation.repeat) {
            Repeat.None -> Note(str(Res.string.repeat_none_note))
            Repeat.Ayah -> Note(str(Res.string.repeat_ayah_note, ayah.number.arabic()))
            Repeat.Surah -> Note(str(Res.string.repeat_surah_note, surahName))
            Repeat.Range -> RangeWheels(recitation, ayah.surah, text)
        }
    }
}

@Composable
private fun Note(text: String) = Label(text, type.bodyL, colors.textSecondary, Modifier.padding(vertical = Space.s12))

/** Steps of five hundredths, from half the speed to one and a half. */
private const val FIRST = 0.5f
private const val STEPS = 20

@Composable
private fun SpeedRuler(speed: Float, onChange: (Float) -> Unit) {
    val strong = colors.surfaceToast
    val weak = colors.textDimmed.copy(alpha = 0.45f)
    val pointer = colors.textAccent
    val index = ((speed - FIRST) / 0.05f).roundToInt().coerceIn(0, STEPS)
    val normal = str(Res.string.speed_normal)
    val change by rememberUpdatedState(onChange)
    fun choose(i: Int) = change(((FIRST + i.coerceIn(0, STEPS) * 0.05f) * 100).roundToInt() / 100f)
    Column(Modifier.fillMaxWidth()) {
        Label(if (index == 10) normal else speed.text(), type.displayM, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
        Canvas(
            Modifier.fillMaxWidth().padding(horizontal = Space.s20).height(Size.s52)
                .pointerInput(Unit) { detectTapGestures { choose(((1 - it.x / size.width) * STEPS).roundToInt()) } }
                .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> choose(((1 - change.position.x / size.width) * STEPS).roundToInt()) } },
        ) {
            for (i in 0..STEPS) {
                val x = size.width * (1 - i / STEPS.toFloat())
                val main = i % 5 == 0
                val tall = if (i == index) size.height else (if (main) 30.dp else 14.dp).toPx()
                val wide = (if (i == index) 5.dp else 3.dp).toPx()
                drawRoundRect(if (i == index) pointer else if (main) strong else weak, Offset(x - wide / 2, (size.height - tall) / 2), GeometrySize(wide, tall), CornerRadius(wide / 2))
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            listOf(0, 5, 10, 15, 20).forEach { i ->
                val label = if (i == 10) normal else (FIRST + i * 0.05f).text()
                Label(label, type.bodyS, colors.textSecondary, Modifier.press(PillShape) { choose(i) }.widthIn(min = Size.s44).padding(vertical = Space.s10), TextAlign.Center)
            }
        }
    }
}

private fun Float.text(): String {
    val cents = (this * 100).roundToInt()
    val part = (cents % 100).toString().padStart(2, '0').trimEnd('0')
    return ((cents / 100).toString() + if (part.isEmpty()) "" else "٫$part").arabic()
}

@Composable
private fun RepeatChoice(repeat: Repeat, onChange: (Repeat) -> Unit) {
    val names = listOf(str(Res.string.repeat_none), str(Res.string.repeat_ayah), str(Res.string.repeat_range), str(Res.string.repeat_surah))
    Row(Modifier.fillMaxWidth().height(Size.s60).selectableGroup(), Arrangement.SpaceBetween, Alignment.Bottom) {
        Repeat.entries.forEachIndexed { i, option ->
            val on = option == repeat
            Column(
                Modifier.fillMaxHeight().widthIn(min = Size.s48).selectable(on, role = Role.RadioButton) { onChange(option) },
                Arrangement.Bottom, Alignment.CenterHorizontally,
            ) {
                Label(names[i], if (on) type.displayM else type.bodyL, if (on) colors.textPrimary else colors.textSecondary)
                Box(Modifier.padding(top = Space.s4).size(Size.s48, 3.dp).background(if (on) colors.textAccent else Color.Transparent))
            }
        }
    }
    Divider(color = colors.surfaceTrack)
}

@Composable
private fun RangeWheels(recitation: Recitation, surah: Int, text: MushafText?) {
    val all = surah(surah).ayat
    val ayat = remember(surah) { (1..all).map { it.arabic() } }
    val rounds = remember { (1..20).map { it.arabic() } }
    fun words(number: Int) = text?.verse(Ayah(surah, number.coerceIn(1, all)))?.opening(2).orEmpty().removeSuffix(" …")
    Row(Modifier.fillMaxWidth().padding(top = Space.s8)) {
        Turn(str(Res.string.range_from), ayat, recitation.from, words(recitation.from), Modifier.weight(1f)) { recitation.from = it; if (recitation.to < it) recitation.to = it }
        Turn(str(Res.string.range_to), ayat, recitation.to, words(recitation.to), Modifier.weight(1f)) { recitation.to = maxOf(it, recitation.from) }
        Turn(str(Res.string.range_times), rounds, recitation.times, "", Modifier.weight(1f)) { recitation.times = it }
    }
}

@Composable
private fun Turn(title: String, values: List<String>, value: Int, note: String, modifier: Modifier, onChange: (Int) -> Unit) = Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Label(title, type.bodyS, colors.textSecondary)
    Wheel(values, value - 1, { onChange(it + 1) })
    QuranText(note, 16.sp, colors.textSecondary, maxLines = 1)
}
