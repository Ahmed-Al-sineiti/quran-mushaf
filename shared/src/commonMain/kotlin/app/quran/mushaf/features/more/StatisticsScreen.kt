package app.quran.mushaf.features.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.MUSHAF_PAGES
import app.quran.mushaf.data.SampleHifz
import app.quran.mushaf.data.SampleReading
import app.quran.mushaf.data.Statistics
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.CardSection
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.InfoRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_days
import app.quran.mushaf.resources.count_hours
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.count_surahs
import app.quran.mushaf.resources.count_works
import app.quran.mushaf.resources.days_kept
import app.quran.mushaf.resources.days_read
import app.quran.mushaf.resources.icon_book_2_linear
import app.quran.mushaf.resources.icon_calendar_linear
import app.quran.mushaf.resources.icon_check_circle_linear
import app.quran.mushaf.resources.icon_flag_linear
import app.quran.mushaf.resources.icon_headphones_round_linear
import app.quran.mushaf.resources.icon_list_check_linear
import app.quran.mushaf.resources.icon_restart_linear
import app.quran.mushaf.resources.left_to_finish
import app.quran.mushaf.resources.of_mushaf
import app.quran.mushaf.resources.pages_gone_over
import app.quran.mushaf.resources.pages_kept
import app.quran.mushaf.resources.pages_read
import app.quran.mushaf.resources.reading_tab
import app.quran.mushaf.resources.sample_numbers
import app.quran.mushaf.resources.statistics
import app.quran.mushaf.resources.surahs_finished
import app.quran.mushaf.resources.tab_hifz
import app.quran.mushaf.resources.thirty_juzs
import app.quran.mushaf.resources.time_listening
import app.quran.mushaf.resources.time_reading
import app.quran.mushaf.resources.works_finished
import org.jetbrains.compose.resources.DrawableResource

/** A17 */
@Composable
fun StatisticsScreen(onBack: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Screen({ AppHeader(str(Res.string.statistics), onBack = onBack) }, gap = Space.s14) {
        Tabs(listOf(str(Res.string.reading_tab), str(Res.string.tab_hifz)), tab, { tab = it })
        val shown = if (tab == 0) SampleReading else SampleHifz
        Pages(shown, if (tab == 0) str(Res.string.pages_read) else str(Res.string.pages_kept))
        CardSection {
            if (tab == 0) {
                Figure(str(Res.string.time_reading), count(Res.string.count_hours, 26), Res.drawable.icon_book_2_linear)
                Figure(str(Res.string.time_listening), count(Res.string.count_hours, 18), Res.drawable.icon_headphones_round_linear)
                Figure(str(Res.string.days_read), count(Res.string.count_days, 84), Res.drawable.icon_calendar_linear)
                Figure(str(Res.string.left_to_finish), count(Res.string.count_pages, MUSHAF_PAGES - shown.pages), Res.drawable.icon_flag_linear, last = true)
            } else {
                Figure(str(Res.string.surahs_finished), count(Res.string.count_surahs, 2), Res.drawable.icon_check_circle_linear)
                Figure(str(Res.string.pages_gone_over), count(Res.string.count_pages, 64), Res.drawable.icon_restart_linear)
                Figure(str(Res.string.days_kept), count(Res.string.count_days, 12), Res.drawable.icon_calendar_linear)
                Figure(str(Res.string.works_finished), count(Res.string.count_works, 20), Res.drawable.icon_list_check_linear, last = true)
            }
        }
        Label(str(Res.string.sample_numbers), type.captionM, colors.textSecondary, Modifier.fillMaxWidth(), TextAlign.Center)
    }
}

@Composable
private fun Figure(label: String, value: String, icon: DrawableResource, last: Boolean = false) = InfoRow(label, value, last, icon, strong = true)

@Composable
private fun Pages(shown: Statistics, noun: String) = Column(Modifier.fillMaxWidth().card(CardShape, colors.surfaceHero).padding(Space.s18)) {
    Row(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(Space.s10), Alignment.Bottom) {
        Label(shown.pages.arabic(), type.displayL, colors.textOnHero)
        Label(noun, type.headingS.copy(fontWeight = FontWeight.Medium), colors.textOnHero, Modifier.padding(bottom = Space.s10))
    }
    Label(str(Res.string.of_mushaf, count(Res.string.count_pages, MUSHAF_PAGES)), type.bodyS, colors.textOnHeroMuted)
    Label(str(Res.string.thirty_juzs), type.captionM, colors.textOnHeroMuted, Modifier.padding(top = Space.s16, bottom = Space.s8))
    Column(verticalArrangement = Arrangement.spacedBy(Space.s6)) {
        shown.juzs.withIndex().chunked(6).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s6)) { row.forEach { (i, part) -> JuzCell(i + 1, part, Modifier.weight(1f)) } }
        }
    }
}

@Composable
private fun JuzCell(number: Int, part: Float, modifier: Modifier) {
    val gold = colors.actionGold.copy(alpha = if (part == 1f) 1f else 0.55f)
    Box(
        modifier.heightIn(min = 34.dp).clip(RoundedCornerShape(Radius.r12)).background(colors.overlayWhite13)
            .drawBehind { drawRect(gold, Offset(0f, size.height * (1 - part)), GeometrySize(size.width, size.height * part)) },
        Alignment.Center,
    ) { Label(number.arabic(), if (part > 0f) type.titleXs else type.captionM, if (part == 1f) colors.textOnGold else if (part > 0f) colors.textOnHero else colors.textOnHeroMuted) }
}
