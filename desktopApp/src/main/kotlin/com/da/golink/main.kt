package com.da.golink

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/** 桌面窗口固定使用左侧导航。 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "友连",
        state = rememberWindowState(width = 800.dp, height = 600.dp),
    ) {
        App(verticalTabs = true)
    }
}
