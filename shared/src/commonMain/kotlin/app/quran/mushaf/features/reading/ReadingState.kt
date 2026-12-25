package app.quran.mushaf.features.reading

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.UserData

/** The open page and the ayah the user touched. */
@Stable
class ReadingState(private val user: UserData) {
    var selected by mutableStateOf<Ayah?>(null)
    internal var jump by mutableStateOf<Int?>(null)

    /** An [ayah] found by searching, or by its mark, is lit until the user touches the page. */
    var lit by mutableStateOf<Ayah?>(null)
        internal set

    fun open(page: Int, ayah: Ayah? = null) {
        user.page = page
        selected = null
        lit = ayah
        jump = page
    }
}
