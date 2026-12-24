package app.mushaf.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.mushaf.App

fun main() = application {
    Window(::exitApplication, rememberWindowState(size = DpSize(393.dp, 852.dp)), title = "المصحف الكريم") {
        App(startPage = 3)
    }
}
