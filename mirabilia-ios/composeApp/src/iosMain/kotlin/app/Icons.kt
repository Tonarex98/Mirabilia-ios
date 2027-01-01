package it.vittorio.mirabilaspell

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/* Icone disegnate per la barra in basso; il colore lo decide chi le mostra. */

private fun icon(name: String, path: String) = ImageVector.Builder(
    name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
).addPath(addPathNodes(path), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black)).build()

/** Tomo socchiuso, per i personaggi. */
val BookIcon: ImageVector = icon("Book", "M3,7.5l2,-1.2l3.5,5.2l-1.2,0.3z M7,3.8l2.6,-0.8l0.6,9l-1.2,-0.3z M10.8,3l2.8,1l-2.6,7.8z M12,11.8l4.8,-6.6l2,1.6l-5.3,5.6z M2,8.5l6,4.8l1.5,8.5l-5.5,-5.5z M9,13.2l12,-5l1.5,9.5l-11.5,4.8z")

/** Pergamena con rune, per le spell. */
val ScrollIcon: ImageVector = icon("Scroll", "M4,2.5h16a1.5,1.5 0 0 1 0,3h-16a1.5,1.5 0 0 1 0,-3z M1.2,3.2h1v1.6h-1z M21.8,3.2h1v1.6h-1z M6.3,6h11.4c-0.8,2.5 0.2,4 -0.2,6s-0.6,3.5 0.2,5.5h-11.4c0.8,-2 -0.4,-3.5 0,-5.5s0.8,-3.5 0,-6z M8.5,8l2,0.2l1,-0.6l0.8,0.9l3,-0.4v1.1l-2.8,0.4l-1,-0.7l-1,0.6l-2,-0.3z M8.5,11.2l1.5,-0.5l1.2,0.8l1.6,-0.7l2.7,0.3v1.1l-2.6,-0.2l-1.6,0.8l-1.3,-0.8l-1.5,0.4z M8.7,14.3l2.4,0.1l0.9,-0.7l1,0.8l2.3,-0.2v1.1l-2.6,0.2l-0.8,-0.7l-0.9,0.6l-2.3,-0.1z M4,18.5h16a1.5,1.5 0 0 1 0,3h-16a1.5,1.5 0 0 1 0,-3z M1.2,19.2h1v1.6h-1z M21.8,19.2h1v1.6h-1z")
