package com.example.focusflow.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

object FocusIcons {
    val Play = icon("Play", "M8,5v14l11,-7z")
    val Pause = icon("Pause", "M6,19h4V5H6v14zm8,-14v14h4V5h-4z")
    val Stop = icon("Stop", "M6,6h12v12H6z")
    val Timer = icon("Timer", "M9,1h6v2H9zM12,5a8,8 0,1 0,0 16a8,8 0,1 0,0 -16zm1,3v5l4,2l-1,1.7l-5,-2.7V8z")
    val Chart = icon("Chart", "M5,9h3v10H5zM10.5,5h3v14h-3zM16,12h3v7h-3z")
    val Settings = icon("Settings", "M4,7h9v2H4zM17,7h3v2h-3zM4,15h3v2H4zM11,15h9v2h-9zM14,5h2v6h-2zM8,13h2v6H8z")
    val Add = icon("Add", "M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6z")
    val Check = icon("Check", "M9,16.17L4.83,12l-1.42,1.41L9,19L21,7l-1.41,-1.41z")
    val Notifications = icon(
        "Notifications",
        "M12,22c1.1,0 2,-0.9 2,-2h-4c0,1.1 0.9,2 2,2zM18,16v-5c0,-3.07 -1.63,-5.64 -4.5,-6.32V4c0,-0.83 -0.67,-1.5 -1.5,-1.5S10.5,3.17 10.5,4v0.68C7.64,5.36 6,7.92 6,11v5l-2,2v1h16v-1z"
    )
    val Reset = icon("Reset", "M12,5V1L7,6l5,5V7a5,5 0,1 1,-5 5H5a7,7 0,1 0,7 -7z")
    val Live = icon("Live", "M12,7a5,5 0,1 0,0 10a5,5 0,1 0,0 -10zM12,4a8,8 0,0 1,8 8h2a10,10 0,0 0,-20 0h2a8,8 0,0 1,8 -8z")
    val ArrowUp = icon("ArrowUp", "M7,14l5,-5l5,5z")

    private fun icon(name: String, pathData: String): ImageVector {
        val nodes = PathParser().parsePathString(pathData).toNodes()
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            addPath(
                pathData = nodes,
                fill = SolidColor(Color.Black)
            )
        }.build()
    }
}
