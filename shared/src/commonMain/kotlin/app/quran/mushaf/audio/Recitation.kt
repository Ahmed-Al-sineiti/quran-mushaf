package app.quran.mushaf.audio

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Surah
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Repeat { None, Ayah, Range, Surah }

/**
 * What is being recited. No sound is played yet: time moves as if a reciter were reading,
 * so the player and the lit ayah can be tried. Ticket 601 puts the real player behind the same functions.
 */
@Stable
class Recitation(private val scope: CoroutineScope, private val user: UserData, private val words: (Ayah) -> Int) {
    /** Null when nothing is open. */
    var ayah by mutableStateOf<Ayah?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    var seconds by mutableFloatStateOf(0f)
        private set
    var repeat by mutableStateOf(Repeat.None)
    var from by mutableIntStateOf(1)
    var to by mutableIntStateOf(1)
    var times by mutableIntStateOf(3)
    var round by mutableIntStateOf(1)
        private set
    val length: Float get() = ayah?.let { words(it) * SECONDS_IN_WORD } ?: 1f
    private var job: Job? = null

    fun play(ayah: Ayah) {
        if (this.ayah?.surah != ayah.surah) {
            from = ayah.number
            to = minOf(ayah.number + 3, surah(ayah.surah).ayat)
        }
        this.ayah = ayah
        seconds = 0f
        run()
    }

    fun toggle() { if (playing) pause() else run() }

    fun pause() {
        playing = false
        job?.cancel()
    }

    fun stop() {
        pause()
        ayah = null
        repeat = Repeat.None
        round = 1
    }

    fun next() = move(1)
    fun previous() = move(-1)

    /** Starts the chosen range from its first ayah. */
    fun applyRepeat() {
        val now = ayah ?: return
        round = 1
        if (repeat == Repeat.Range && now.number !in from..to) play(Ayah(now.surah, from)) else run()
    }

    private fun move(by: Int) {
        val now = ayah ?: return
        val number = now.number + by
        if (number in 1..surah(now.surah).ayat) {
            ayah = Ayah(now.surah, number)
            seconds = 0f
        }
    }

    private fun run() {
        job?.cancel()
        playing = true
        job = scope.launch {
            while (true) {
                delay(TICK)
                seconds += TICK / 1000f * user.speed
                if (seconds >= length) finishAyah()
            }
        }
    }

    private fun finishAyah() {
        val now = ayah ?: return
        val last = surah(now.surah).ayat
        val following = when (repeat) {
            Repeat.Ayah -> now.number
            Repeat.Surah -> now.number % last + 1
            Repeat.Range -> if (now.number < to) now.number + 1 else if (round < times) { round++; from } else null
            Repeat.None -> if (now.number < last) now.number + 1 else null
        }
        if (following == null) return stop()
        ayah = Ayah(now.surah, following)
        seconds = 0f
    }

    private companion object {
        const val TICK = 200L
        const val SECONDS_IN_WORD = 1.1f
    }
}
