package app.quran.mushaf.data

/** What the statistics show. [juzs] holds how much of each juz is finished, from 0 to 1. */
class Statistics(val pages: Int, val juzs: List<Float>)

/** The numbers of the design. Ticket 802 counts the real ones. */
val SampleReading = Statistics(312, List(15) { 1f } + 0.4f + List(12) { 0f } + 0.18f + 0f)
val SampleHifz = Statistics(23, List(30) { when (it + 1) { 1 -> 0.57f; 16, 22, 29 -> 0.18f; 23 -> 0.2f; else -> 0f } })
