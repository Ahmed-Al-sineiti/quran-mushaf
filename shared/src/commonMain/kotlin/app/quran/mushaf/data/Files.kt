package app.quran.mushaf.data

import androidx.compose.runtime.Composable

/** The downloaded files, in the app's own storage. Nothing else in the app touches the network. */
interface Files {
    fun has(name: String): Boolean
    /** Also deletes what an unfinished download left. */
    fun delete(name: String)
    /** The names inside a zip file, and the content of one of them. */
    suspend fun entries(name: String): List<String>
    suspend fun read(name: String, entry: String): ByteArray

    /**
     * Continues from where the last try stopped. The file gets its [name] only when it is whole and its [sha256] is right.
     * Throws when it cannot finish.
     */
    suspend fun download(link: String, name: String, bytes: Int, sha256: String, onProgress: (Float) -> Unit)
}

@Composable
expect fun rememberFiles(): Files
