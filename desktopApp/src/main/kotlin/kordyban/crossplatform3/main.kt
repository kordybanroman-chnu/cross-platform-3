package kordyban.crossplatform3

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Cross-Platform 3",
    ) {
        App()
    }
}