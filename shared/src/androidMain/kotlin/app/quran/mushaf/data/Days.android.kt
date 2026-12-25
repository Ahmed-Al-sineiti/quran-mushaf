package app.quran.mushaf.data

import java.util.TimeZone

actual fun today(): Day {
    val now = System.currentTimeMillis()
    return Day((now + TimeZone.getDefault().getOffset(now)).floorDiv(86_400_000L).toInt())
}
