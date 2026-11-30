package com.example.ui

import android.view.View
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Pantalla completa: oculta los botones de navegación del teléfono (◁ atrás, ○ inicio, □ recientes).
 * Si la persona desliza desde el borde inferior, los botones aparecen un momento y se vuelven a ocultar solos.
 * La barra de arriba (hora y batería) se mantiene visible.
 */
fun ocultarBotonesDeNavegacion(window: Window?) {
    if (window == null) return
    try {
        val controlador = WindowCompat.getInsetsController(window, window.decorView)
        controlador.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controlador.hide(WindowInsetsCompat.Type.navigationBars())
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

/**
 * Para ventanas que se abren encima de la app (examen, modo estudio, casos, hoja de cargos):
 * cada una es una ventana aparte, así que también ahí se ocultan los botones de navegación
 * y los íconos de la barra de arriba se ven en tema claro u oscuro.
 */
@Composable
fun OcultarBotonesEnVentana() {
    val vista = LocalView.current
    val oscuro = esTemaOscuro()
    DisposableEffect(vista, oscuro) {
        var v: View? = vista
        var ventana: Window? = null
        while (v != null && ventana == null) {
            ventana = (v as? DialogWindowProvider)?.window
            v = v.parent as? View
        }
        ventana?.let {
            try {
                WindowCompat.getInsetsController(it, it.decorView).isAppearanceLightStatusBars = !oscuro
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        ocultarBotonesDeNavegacion(ventana)
        onDispose { }
    }
}
