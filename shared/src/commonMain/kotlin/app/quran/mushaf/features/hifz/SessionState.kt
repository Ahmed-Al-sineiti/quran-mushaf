package app.quran.mushaf.features.hifz

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.Portion
import app.quran.mushaf.data.Word

enum class SessionPhase { Ready, Listening, Paused, Result }

/**
 * One recitation: which page, and how much of it is uncovered. Until the app can listen, the words
 * uncover by themselves with time, and nothing is recorded.
 */
@Stable
class SessionState(val plan: Plan, val portion: Portion) {
    var page by mutableIntStateOf(portion.first)
        private set
    var phase by mutableStateOf(SessionPhase.Ready)
    /** Without the microphone the user uncovers words by hand. */
    var alone by mutableStateOf(false)
    /** Where to begin, when it is not the first ayah of the page. */
    var from by mutableStateOf<Ayah?>(null)
        private set
    var uncovered by mutableIntStateOf(0)
        private set
    /** Words the user had to be shown. */
    val helped: Int get() = shown.size
    private var shown by mutableStateOf(emptySet<Pair<Ayah, Int>>())
    private var touched by mutableStateOf(emptySet<Pair<Ayah, Int>>())
    private var order = emptyList<Word>()
    private var places = emptyMap<Pair<Ayah, Int>, Int>()

    val isLast: Boolean get() = page == portion.last
    val pagesLeft: Int get() = portion.last - page

    /** Takes the words of the page, from the ayah it begins at. Words of another surah stay visible. */
    fun prepare(content: MushafPage) {
        val words = content.lines.filterIsInstance<PageLine.Words>().flatMap { it.words }.filter { plan.surah == null || it.ayah.surah == plan.surah }
        order = words.dropWhile { from != null && it.ayah != from }
        places = order.withIndex().associate { (i, word) -> (word.ayah to word.index) to i }
        skipTouched()
    }

    fun isHidden(word: Word): Boolean {
        val key = word.ayah to word.index
        return phase != SessionPhase.Result && (places[key] ?: -1) >= uncovered && key !in touched && !isLit(word)
    }

    /** The first words before the start, and the words that were shown at the end. */
    fun isLit(word: Word): Boolean = when (phase) {
        SessionPhase.Result -> !alone && word.ayah to word.index in shown
        SessionPhase.Ready -> order.firstOrNull()?.let { it.ayah == word.ayah && it.index == word.index } == true
        else -> false
    }

    fun startFrom(ayah: Ayah) {
        reset()
        from = ayah
    }

    fun next() {
        uncovered++
        skipTouched()
        if (order.isNotEmpty() && uncovered >= order.size) phase = SessionPhase.Result
    }

    fun showWord() {
        val word = order.getOrNull(uncovered) ?: return
        shown = shown + (word.ayah to word.index)
        next()
    }

    fun showAyah() {
        val ayah = order.getOrNull(uncovered)?.ayah ?: return
        while (order.getOrNull(uncovered)?.ayah == ayah && phase != SessionPhase.Result) showWord()
    }

    fun touch(word: Word) {
        if (!isHidden(word)) return
        touched = touched + (word.ayah to word.index)
        shown = touched
        skipTouched()
        if (uncovered >= order.size) phase = SessionPhase.Result
    }

    fun repeatPage() = reset()

    fun nextPage() {
        page++
        reset()
        if (!alone) phase = SessionPhase.Listening
    }

    private fun skipTouched() { while (order.getOrNull(uncovered)?.let { (it.ayah to it.index) in touched } == true) uncovered++ }

    private fun reset() {
        uncovered = 0
        shown = emptySet()
        touched = emptySet()
        from = null
        phase = SessionPhase.Ready
    }
}
