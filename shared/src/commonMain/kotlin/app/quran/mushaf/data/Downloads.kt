package app.quran.mushaf.data

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import app.quran.mushaf.audio.Recitation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class DownloadKind { Recitation, Riwayah, Tafsir }

/** Something that can be kept on the phone. [group] is the heading it stands under. */
class Download(val id: String, val kind: DownloadKind, val name: String, val group: String, val megabytes: Int, val riwayah: Riwayah? = null)

/**
 * What is on the phone and what is on its way. Nothing is fetched yet: the progress is an example,
 * and ticket 401 puts the real downloader behind the same functions.
 */
@Stable
class Downloads(private val user: UserData, private val scope: CoroutineScope) {
    private val jobs = mutableMapOf<String, Job>()
    private val running = mutableStateMapOf<String, Float>()

    fun isOnPhone(id: String): Boolean = id in user.onPhone
    fun progress(id: String): Float? = running[id]

    fun start(id: String, onDone: () -> Unit = {}) {
        if (isOnPhone(id) || id in running) return
        running[id] = 0f
        jobs[id] = scope.launch {
            while (running.getValue(id) < 1f) {
                delay(250)
                running[id] = running.getValue(id) + 0.04f
            }
            running.remove(id)
            user.onPhone = user.onPhone + id
            onDone()
        }
    }

    fun stop(id: String) {
        jobs.remove(id)?.cancel()
        running.remove(id)
    }

    fun delete(id: String) { user.onPhone = user.onPhone - id }
}
