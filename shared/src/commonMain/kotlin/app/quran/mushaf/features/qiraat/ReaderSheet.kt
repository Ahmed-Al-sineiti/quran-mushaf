package app.quran.mushaf.features.qiraat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Downloads
import app.quran.mushaf.data.Reader
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.megabytes
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.ButtonSize
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ProgressRing
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.download_it
import app.quran.mushaf.resources.download_stop
import app.quran.mushaf.resources.icon_check_circle_bold
import app.quran.mushaf.resources.icon_pause_bold
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.megabytes
import app.quran.mushaf.resources.qiraah_of
import app.quran.mushaf.resources.read_with
import app.quran.mushaf.resources.reader_about
import app.quran.mushaf.resources.reader_about_download
import app.quran.mushaf.resources.riwayah_downloading
import app.quran.mushaf.resources.riwayah_now
import app.quran.mushaf.resources.sample_first
import app.quran.mushaf.resources.sample_offline
import app.quran.mushaf.resources.sample_play
import app.quran.mushaf.resources.sample_stop
import kotlinx.coroutines.delay

private const val SAMPLE_SECONDS = 8f

/** B8. A sample plays before the riwayah is chosen. One plays at a time. */
@Composable
fun ReaderSheet(reader: Reader, user: UserData, downloads: Downloads, isOnline: () -> Boolean, onRead: (Riwayah) -> Unit) {
    val overlays = overlays
    val offline = str(Res.string.sample_offline)
    var playing by remember { mutableStateOf<Riwayah?>(null) }
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        seconds = 0f
        while (playing != null && seconds < SAMPLE_SECONDS) {
            delay(100)
            seconds += 0.1f
        }
        playing = null
    }
    Sheet(str(Res.string.qiraah_of, reader.name)) {
        val all = reader.riwayat.all { downloads.isOnPhone(it.name) }
        val note = if (all) str(Res.string.reader_about, reader.city)
        else str(Res.string.reader_about_download, reader.city)
        Label(note, type.bodyM, colors.textSecondary, Modifier.padding(bottom = Space.s16))
        Column(verticalArrangement = Arrangement.spacedBy(Space.s12)) {
            // The riwayah being read comes first.
            reader.riwayat.sortedByDescending { it == user.riwayah }.forEach { riwayah ->
                RiwayahCard(riwayah, riwayah == user.riwayah, downloads, if (playing == riwayah) seconds / SAMPLE_SECONDS else null, onRead) {
                    if (playing == riwayah) playing = null else if (isOnline()) playing = riwayah else overlays.say(offline)
                }
            }
        }
    }
}

@Composable
private fun RiwayahCard(riwayah: Riwayah, current: Boolean, downloads: Downloads, sample: Float?, onRead: (Riwayah) -> Unit, onSample: () -> Unit) {
    val progress = downloads.progress(riwayah.name)
    val here = downloads.isOnPhone(riwayah.name)
    Row(
        Modifier.fillMaxWidth().background(if (current) colors.surfaceMuted else colors.surfaceSoft, CardShape).padding(Space.s16),
        Arrangement.spacedBy(Space.s14), Alignment.CenterVertically,
    ) {
        SampleButton(riwayah, sample, current, onSample)
        Column(Modifier.weight(1f)) {
            Label(riwayah.fullName, type.headingS)
            val note = when {
                current -> str(Res.string.riwayah_now)
                progress != null -> str(Res.string.riwayah_downloading, (progress * 100).toInt().arabic())
                here -> str(Res.string.sample_first)
                else -> str(Res.string.megabytes, riwayah.megabytes().arabic())
            }
            Label(note, type.bodyS, colors.textSecondary)
        }
        when {
            current -> Icon(Res.drawable.icon_check_circle_bold, 28.dp, colors.actionPrimary)
            progress != null -> ProgressRing(progress, str(Res.string.download_stop)) { downloads.stop(riwayah.name) }
            here -> Button(str(Res.string.read_with), { onRead(riwayah) }, size = ButtonSize.M)
            else -> Button(str(Res.string.download_it), { downloads.start(riwayah.name) }, size = ButtonSize.M)
        }
    }
}

@Composable
private fun SampleButton(riwayah: Riwayah, sample: Float?, current: Boolean, onClick: () -> Unit) {
    if (sample == null) {
        IconButton(Res.drawable.icon_play_bold, str(Res.string.sample_play, riwayah.fullName), onClick, style = if (current) IconButtonStyle.Primary else IconButtonStyle.Track, size = Size.s52, iconSize = 22.dp)
        return
    }
    val track = colors.surfaceTrack
    val fill = colors.actionAccent
    Box(Modifier.size(Size.s52).drawBehind {
        val stroke = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
        val edge = 1.5.dp.toPx()
        val area = GeometrySize(size.width - 2 * edge, size.height - 2 * edge)
        drawArc(track, 0f, 360f, false, Offset(edge, edge), area, style = stroke)
        drawArc(fill, -90f, 360f * sample, false, Offset(edge, edge), area, style = stroke)
    }, Alignment.Center) {
        IconButton(Res.drawable.icon_pause_bold, str(Res.string.sample_stop, riwayah.fullName), onClick, style = IconButtonStyle.Primary, size = 42.dp, iconSize = 20.dp)
    }
}
