package app.quran.mushaf.data

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.audio.Recitation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class DownloadKind { Recitation, Riwayah, Tafsir }

/** Something that can be kept on the phone. [group] is the heading it stands under. */
class Download(val id: String, val kind: DownloadKind, val name: String, val group: String, val megabytes: Int, val riwayah: Riwayah? = null)

/**
 * What is on the phone and what is on its way. The tafsirs are real. The reciters and the riwayat are not fetched yet:
 * their progress is an example, and tickets 604 and 501 give them files.
 */
@Stable
class Downloads(private val user: UserData, private val files: Files, private val scope: CoroutineScope) {
    private val jobs = mutableMapOf<String, Job>()
    private val running = mutableStateMapOf<String, Float>()
    private val books = mutableStateListOf<String>().apply { addAll(Tafsirs.filter { it.inApp || files.has(it.file) }.map { it.id }) }

    /** Rises each time a download stops because it could not go on. */
    var failures by mutableIntStateOf(0)
        private set

    /** For a tafsir only its file counts, whatever was remembered before the books were real. */
    fun isOnPhone(id: String): Boolean = if (Tafsirs.any { it.id == id }) id in books else id in user.onPhone
    fun progress(id: String): Float? = running[id]

    fun start(id: String, onDone: () -> Unit = {}) {
        if (isOnPhone(id) || id in running) return
        running[id] = 0f
        val before = jobs[id]
        val tafsir = Tafsirs.find { it.id == id }
        jobs[id] = scope.launch {
            before?.join() // two must not write the same file
            if (tafsir == null) pretend(id) else if (!fetch(tafsir)) return@launch
            running.remove(id)
            onDone()
        }
    }

    private suspend fun fetch(tafsir: Tafsir): Boolean {
        var tries = 0
        while (true) {
            try {
                files.download(tafsir.link, tafsir.file, tafsir.bytes, tafsir.sha256!!) { if (tafsir.id in running) running[tafsir.id] = it }
                books += tafsir.id
                return true
            } catch (stopped: CancellationException) {
                throw stopped
            } catch (_: Exception) {
                if (++tries == 3) {
                    running.remove(tafsir.id)
                    failures++
                    return false
                }
                delay(2000)
            }
        }
    }

    private suspend fun pretend(id: String) {
        while (running.getValue(id) < 1f) {
            delay(250)
            running[id] = running.getValue(id) + 0.04f
        }
        user.onPhone = user.onPhone + id
    }

    /** What has come so far is kept, and the next start goes on from it. */
    fun stop(id: String) {
        jobs[id]?.cancel()
        running.remove(id)
    }

    fun delete(id: String) {
        Tafsirs.find { it.id == id }?.let { files.delete(it.file) }
        books -= id
        user.onPhone = user.onPhone - id
    }
}
