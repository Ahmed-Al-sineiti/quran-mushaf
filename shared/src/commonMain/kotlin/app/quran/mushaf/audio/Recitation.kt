package app.quran.mushaf.audio

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Repeat { None, Ayah, Range, Surah }

/** What the reader asked to hear: from an ayah, a page from its start, or a surah from its start. */
enum class Start { Ayah, Page, Surah }

/** The ayat that the time line covers, both ends included. */
data class Passage(val first: Ayah, val last: Ayah) {
    operator fun contains(ayah: Ayah) = ayah.place in first.place..last.place

    /** Page passages may hold several surahs. */
    fun ayat(): List<Ayah> = (first.surah..last.surah).flatMap { surah ->
        val from = if (surah == first.surah) first.number else 1
        val to = if (surah == last.surah) last.number else surah(surah).ayat
        (from..to).map { Ayah(surah, it) }
    }

    private val Ayah.place get() = surah * 1000 + number
}

/**
 * What is being recited. No sound is played yet: time moves as if a reciter were reading,
 * so the player and the lit ayah can be tried. Ticket 601 puts the real player behind the same functions.
 */
@Stable
class Recitation(
    private val scope: CoroutineScope,
    private val user: UserData,
    private val words: (Ayah) -> Int,
    private val pageOf: (Ayah) -> Int,
    private val passageOf: (page: Int) -> Passage?,
) {
    /** Null when nothing is open. */
    var ayah by mutableStateOf<Ayah?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    /** Inside the ayah. */
    private var seconds by mutableFloatStateOf(0f)
    private var start by mutableStateOf(Start.Ayah)
    private var begin by mutableStateOf(Ayah(1, 1))
    private var page by mutableIntStateOf(1)
    var repeat by mutableStateOf(Repeat.None)
    var from by mutableIntStateOf(1)
    var to by mutableIntStateOf(1)
    var times by mutableIntStateOf(3)
    var round by mutableIntStateOf(1)
        private set

    /** What is repeated, or else what the reader chose. An ayah goes on to the end of its surah, and a page to the next one. */
    private val passage: Passage? by derivedStateOf {
        val now = ayah ?: return@derivedStateOf null
        val whole = Passage(Ayah(now.surah, 1), Ayah(now.surah, surah(now.surah).ayat))
        when (repeat) {
            Repeat.Ayah -> Passage(now, now)
            Repeat.Range -> Passage(Ayah(now.surah, from), Ayah(now.surah, to))
            Repeat.Surah -> whole
            Repeat.None -> when (start) {
                Start.Ayah -> Passage(begin, whole.last)
                Start.Page -> passageOf(page) ?: whole
                Start.Surah -> whole
            }
        }
    }

    /** When each ayah of the passage begins, and at the end when the last one is over. */
    private val clock: Pair<Map<Ayah, Float>, Float> by derivedStateOf {
        var time = 0f
        val begins = passage?.ayat().orEmpty().associateWith { ayah -> time.also { time += length(ayah) } }
        begins to time
    }
    val elapsed: Float get() = (clock.first[ayah] ?: 0f) + seconds
    val total: Float get() = clock.second.coerceAtLeast(1f)
    private var job: Job? = null

    /** [page] is the one that the reader asked for, when it is a page. */
    fun play(ayah: Ayah, start: Start = Start.Ayah, page: Int = pageOf(ayah)) {
        this.start = start
        this.page = page
        begin = ayah
        enter(ayah)
        run()
    }

    /** Goes on from another ayah. What the reader chose to hear stays. */
    fun jump(ayah: Ayah) {
        enter(ayah)
        run()
    }

    private fun enter(next: Ayah) {
        if (ayah?.surah != next.surah) {
            from = next.number
            to = minOf(next.number + 3, surah(next.surah).ayat)
        }
        if (next.surah != begin.surah || next.number < begin.number) begin = next
        if (start == Start.Page && passageOf(page)?.contains(next) != true) page = pageOf(next)
        ayah = next
        seconds = 0f
    }

    private fun length(ayah: Ayah): Float = words(ayah) * SECONDS_IN_WORD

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
        if (repeat == Repeat.Range && now.number !in from..to) jump(Ayah(now.surah, from)) else run()
    }

    /** Always by one ayah, whatever is being heard. A repeated range is not left. */
    private fun move(by: Int) {
        val next = ayah?.let { neighbour(it, by) } ?: return
        if (repeat != Repeat.Range || passage?.contains(next) == true) enter(next)
    }

    /** Another surah is entered only when it is in the passage, as on the pages that hold several. */
    private fun neighbour(now: Ayah, by: Int): Ayah? {
        val number = now.number + by
        if (number in 1..surah(now.surah).ayat) return Ayah(now.surah, number)
        val surah = Surahs.getOrNull(now.surah - 1 + by) ?: return null
        return Ayah(surah.number, if (by > 0) 1 else surah.ayat).takeIf { passage?.contains(it) == true }
    }

    private fun run() {
        job?.cancel()
        playing = true
        job = scope.launch {
            while (true) {
                delay(TICK)
                seconds += TICK / 1000f * user.speed
                if (seconds >= length(ayah ?: break)) finishAyah()
            }
        }
    }

    private fun finishAyah() {
        val now = ayah ?: return
        val last = surah(now.surah).ayat
        val following = when (repeat) {
            Repeat.Ayah -> now
            Repeat.Surah -> Ayah(now.surah, now.number % last + 1)
            Repeat.Range -> if (now.number < to) Ayah(now.surah, now.number + 1) else if (round < times) { round++; Ayah(now.surah, from) } else null
            Repeat.None -> neighbour(now, 1)
        }
        if (following == null) stop() else enter(following)
    }

    private companion object {
        const val TICK = 200L
        const val SECONDS_IN_WORD = 1.1f
    }
}
