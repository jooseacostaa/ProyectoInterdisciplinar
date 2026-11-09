package es.localpixel.android.ui

import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

internal fun aplicarMargenes(vista: android.view.View) {
    val izquierda = vista.paddingLeft
    val arriba = vista.paddingTop
    val derecha = vista.paddingRight
    val abajo = vista.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(vista) { view, insets ->
        val barras =
            insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
        view.setPadding(
            izquierda + barras.left,
            arriba + barras.top,
            derecha + barras.right,
            abajo + barras.bottom,
        )
        insets
    }
}
