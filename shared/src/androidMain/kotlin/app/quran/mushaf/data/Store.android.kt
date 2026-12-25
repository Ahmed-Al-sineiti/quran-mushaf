package app.quran.mushaf.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberStore(): Store {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        val file = context.getSharedPreferences("user", Context.MODE_PRIVATE)
        object : Store {
            override fun read(key: String) = file.getString(key, null)
            override fun write(key: String, value: String) = file.edit().putString(key, value).apply()
        }
    }
}
