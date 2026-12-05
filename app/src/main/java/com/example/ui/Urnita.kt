package com.example.ui

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ElectoralScreen

/** true si el tema actual es oscuro (se deduce del fondo, sirve para el tema propio de la app). */
@Composable
fun esTemaOscuro(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Color de acento para TEXTO e íconos sobre fondo claro u oscuro (el celeste primary no se lee como texto sobre blanco). */
@Composable
fun colorAcento(): Color = if (esTemaOscuro()) com.example.ui.theme.SvDarkPrimary else com.example.ui.theme.SvLightPrimary

/** Color de texto/ícono de las pestañas NO seleccionadas. */
@Composable
fun colorPestanaInactiva(): Color = if (esTemaOscuro()) com.example.ui.theme.SvDarkTextSecondary else com.example.ui.theme.SvLightTextSecondary

private val UrnitaCeleste = Color(0xFF4FD8E6)
private val UrnitaNegro = Color(0xFF000000)
private val UrnitaPapel = Color(0xFFFFFFFF)

/**
 * Urnita: mascota del asistente. Urna electoral en pixel art (cuadrícula de 14 x 12 celdas),
 * celeste con bordes negros y una papeleta entrando por la ranura.
 * Animación: da un saltito suave (ciclo de 1,4 s) y parpadea cada 3,2 s.
 * Si el teléfono tiene las animaciones desactivadas (Opciones de desarrollador / accesibilidad), se queda quieta.
 */
@Composable
fun UrnitaMascota(modifier: Modifier = Modifier, ancho: Dp = 38.dp, animada: Boolean = true) {
    val context = LocalContext.current
    val animacionesApagadas = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val animar = animada && !animacionesApagadas

    val transicion = rememberInfiniteTransition(label = "urnita")
    val salto by transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "urnita_salto"
    )
    val ojos by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                1f at 0
                1f at 2880
                0.15f at 3010
                1f at 3200
            }
        ),
        label = "urnita_parpadeo"
    )

    Canvas(modifier = modifier.size(width = ancho, height = ancho * 12f / 14f)) {
        val u = size.width / 14f                      // tamaño de una celda
        val dy = if (animar) -0.45f * u * salto else 0f // el saltito sube como máximo media celda
        fun celda(x: Float, y: Float, w: Float, h: Float, c: Color) =
            drawRect(color = c, topLeft = Offset(x * u, y * u + dy), size = Size(w * u, h * u))

        celda(1f, 3f, 12f, 7f, UrnitaNegro)    // borde del cuerpo
        celda(0f, 6f, 1f, 2f, UrnitaNegro)     // brazo izquierdo
        celda(13f, 6f, 1f, 2f, UrnitaNegro)    // brazo derecho
        celda(2f, 4f, 10f, 5f, UrnitaCeleste)  // cuerpo celeste
        celda(4f, 4f, 6f, 1f, UrnitaNegro)     // ranura
        celda(5f, 0f, 4f, 5f, UrnitaNegro)     // borde de la papeleta
        celda(6f, 1f, 2f, 3f, UrnitaPapel)     // papeleta blanca
        val escala = if (animar) ojos else 1f   // parpadeo: los ojos se aplastan hacia su centro
        val altoOjo = 2f * escala
        val yOjo = 7f - altoOjo / 2f
        celda(4f, yOjo, 1f, altoOjo, UrnitaNegro)  // ojo izquierdo
        celda(9f, yOjo, 1f, altoOjo, UrnitaNegro)  // ojo derecho
        celda(3f, 10f, 2f, 2f, UrnitaNegro)    // pie izquierdo
        celda(9f, 10f, 2f, 2f, UrnitaNegro)    // pie derecho
    }
}

/** Burbuja flotante del asistente: círculo blanco con borde primary y Urnita dentro. */
@Composable
fun UrnitaBurbuja(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(64.dp)
            .shadow(elevation = 6.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .border(width = 3.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Abrir el asistente" }
            .testTag("fab_asistente_urnita"),
        contentAlignment = Alignment.Center
    ) {
        UrnitaMascota(ancho = 38.dp)
    }
}

/** Avatar pequeño de Urnita para la cabecera del asistente. */
@Composable
fun UrnitaAvatar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        UrnitaMascota(ancho = 28.dp)
    }
}

/** Cabecera de la pantalla del asistente (se abre al tocar la burbuja). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenteTopBar(onLimpiar: () -> Unit, onCerrar: () -> Unit) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UrnitaAvatar()
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Asistente Electoral",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Consulta situaciones de la JRV",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onLimpiar) {
                Icon(Icons.Default.Refresh, contentDescription = "Limpiar consulta", tint = colorAcento())
            }
            IconButton(onClick = onCerrar, modifier = Modifier.testTag("btn_cerrar_asistente")) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar asistente", tint = MaterialTheme.colorScheme.onSurface)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

/** Cabecera de Ajustes: flecha para volver a la pestaña anterior. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesTopBar(onVolver: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Ajustes",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            IconButton(onClick = onVolver, modifier = Modifier.testTag("btn_volver_ajustes")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

private class Pestana(val pantalla: ElectoralScreen, val etiqueta: String, val icono: ImageVector, val tag: String)

private val pestanas = listOf(
    Pestana(ElectoralScreen.BIBLIOTECA, "Biblioteca", Icons.Default.MenuBook, "nav_item_biblioteca"),
    Pestana(ElectoralScreen.SIMULADOR, "Test", Icons.Default.Quiz, "nav_item_simulador"),
    Pestana(ElectoralScreen.PASO_A_PASO, "Paso a paso", Icons.Default.Route, "nav_item_paso_a_paso"),
    Pestana(ElectoralScreen.VIDEOTECA, "Videoteca", Icons.Default.VideoLibrary, "nav_item_videoteca")
)

/**
 * Barra inferior de 4 pestañas. Pestaña activa: píldora primary detrás del ícono,
 * ícono onPrimary y etiqueta en negrita color acento. Inactivas: gris azulado legible en claro y oscuro.
 */
@Composable
fun BarraPestanas(actual: ElectoralScreen, onSeleccionar: (ElectoralScreen) -> Unit) {
    val acento = colorAcento()
    val inactivo = colorPestanaInactiva()
    val colores = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
        selectedTextColor = acento,
        indicatorColor = MaterialTheme.colorScheme.primary,
        unselectedIconColor = inactivo,
        unselectedTextColor = inactivo
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.testTag("electoral_navigation_bar")
    ) {
        pestanas.forEach { p ->
            val seleccionada = actual == p.pantalla
            NavigationBarItem(
                selected = seleccionada,
                onClick = { onSeleccionar(p.pantalla) },
                icon = { Icon(p.icono, contentDescription = p.etiqueta) },
                label = {
                    Text(
                        text = p.etiqueta,
                        fontSize = 12.sp,
                        fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = colores,
                modifier = Modifier.testTag(p.tag)
            )
        }
    }
}
