package app.quran.mushaf.data

import androidx.compose.runtime.Composable

/** Small values kept on the phone, and nothing secret. [UserData] is its only reader. */
interface Store {
    fun read(key: String): String?
    fun write(key: String, value: String)
}

@Composable
expect fun rememberStore(): Store
