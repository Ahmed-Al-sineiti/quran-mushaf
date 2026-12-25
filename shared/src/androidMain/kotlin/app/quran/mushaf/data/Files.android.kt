package app.quran.mushaf.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipFile

@Composable
actual fun rememberFiles(): Files {
    val context: Context = LocalContext.current.applicationContext
    // Not in the phone's backup: a book can always be downloaded again.
    return remember(context) { PhoneFiles(File(context.noBackupFilesDir, "downloads")) }
}

internal class PhoneFiles(private val folder: File) : Files {
    private fun file(name: String) = File(folder, name)
    private fun part(name: String) = File(folder, "$name.part")

    override fun has(name: String) = file(name).exists()

    override fun delete(name: String) {
        file(name).delete()
        part(name).delete()
    }

    override suspend fun entries(name: String): List<String> = withContext(Dispatchers.IO) {
        ZipFile(file(name)).use { zip -> zip.entries().asSequence().map { it.name }.toList() }
    }

    override suspend fun read(name: String, entry: String): ByteArray = withContext(Dispatchers.IO) {
        ZipFile(file(name)).use { zip -> zip.getInputStream(zip.getEntry(entry)).use { it.readBytes() } }
    }

    override suspend fun download(link: String, name: String, bytes: Int, sha256: String, onProgress: (Float) -> Unit) = withContext(Dispatchers.IO) {
        folder.mkdirs()
        val part = part(name)
        if (part.length() < bytes) fetch(link, part, bytes) { ensureActive(); onProgress(it) }
        if (part.length() != bytes.toLong() || part.sha256() != sha256) {
            part.delete()
            throw IOException("$name is not the file that was published")
        }
        if (!part.renameTo(file(name))) throw IOException("$name cannot be kept")
    }

    private fun fetch(link: String, part: File, bytes: Int, onProgress: (Float) -> Unit) {
        val connection = URL(link).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (part.length() > 0) connection.setRequestProperty("Range", "bytes=${part.length()}-")
            val continues = connection.responseCode == HttpURLConnection.HTTP_PARTIAL
            if (!continues && connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("The server answered ${connection.responseCode}")
            var done = if (continues) part.length() else 0
            connection.inputStream.use { input ->
                FileOutputStream(part, continues).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        done += count
                        if (done > bytes) break
                        onProgress(done.toFloat() / bytes)
                    }
                }
            }
            if (done < bytes) throw IOException("The connection was lost")
        } finally {
            connection.disconnect()
        }
    }

    private fun File.sha256(): String {
        val hash = MessageDigest.getInstance("SHA-256")
        inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                hash.update(buffer, 0, count)
            }
        }
        return hash.digest().joinToString("") { "%02x".format(it) }
    }
}
