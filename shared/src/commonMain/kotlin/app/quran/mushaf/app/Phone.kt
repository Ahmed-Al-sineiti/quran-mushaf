package app.quran.mushaf.app

import androidx.compose.runtime.Composable

/** What the app asks of the phone itself. */
interface Phone {
    fun copy(text: String)
    fun share(text: String)
    fun isOnline(): Boolean
    /** Asks for the microphone once. The phone itself remembers the answer. */
    fun askForMicrophone(onAnswer: (Boolean) -> Unit)
    fun openSettings()
}

@Composable
expect fun rememberPhone(): Phone

/** Dark or light icons in the phone's own bars. */
@Composable
expect fun SystemBars(lightIcons: Boolean)
