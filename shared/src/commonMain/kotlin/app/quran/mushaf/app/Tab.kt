package app.quran.mushaf.app

import app.quran.mushaf.design.NavItem
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.icon_book_check_bold
import app.quran.mushaf.resources.icon_book_check_linear
import app.quran.mushaf.resources.icon_layers_bold
import app.quran.mushaf.resources.icon_layers_linear
import app.quran.mushaf.resources.icon_notebook_2_bold
import app.quran.mushaf.resources.icon_notebook_2_linear
import app.quran.mushaf.resources.icon_widget_2_bold
import app.quran.mushaf.resources.icon_widget_2_linear
import app.quran.mushaf.resources.tab_hifz
import app.quran.mushaf.resources.tab_more
import app.quran.mushaf.resources.tab_mushaf
import app.quran.mushaf.resources.tab_qiraat

/** The four tabs, in the order of the navigation bar from the right. */
enum class Tab(val item: NavItem) {
    Mushaf(NavItem(Res.string.tab_mushaf, Res.drawable.icon_notebook_2_linear, Res.drawable.icon_notebook_2_bold)),
    Hifz(NavItem(Res.string.tab_hifz, Res.drawable.icon_book_check_linear, Res.drawable.icon_book_check_bold)),
    Qiraat(NavItem(Res.string.tab_qiraat, Res.drawable.icon_layers_linear, Res.drawable.icon_layers_bold)),
    More(NavItem(Res.string.tab_more, Res.drawable.icon_widget_2_linear, Res.drawable.icon_widget_2_bold)),
}
