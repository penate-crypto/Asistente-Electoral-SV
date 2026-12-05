package com.example

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.DarkColorScheme
import com.example.ui.theme.LightColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prompt 28: nueva paleta de colores.
 * Comprueba que se usan los colores de la paleta y que TODO texto se lee bien:
 * contraste de al menos 4.5 : 1 entre cada texto y su fondo (3 : 1 para bordes de campos).
 * Si alguien cambia un color y el texto deja de leerse, esta prueba falla.
 */
class PaletaDeColoresTest {

    private fun contraste(a: Color, b: Color): Double {
        val la = a.luminance() + 0.05
        val lb = b.luminance() + 0.05
        return (maxOf(la, lb) / minOf(la, lb)).toDouble()
    }

    private fun hex(c: Color) = String.format("#%06X", c.toArgb() and 0xFFFFFF)

    private fun revisar(nombre: String, esquema: ColorScheme) {
        val textos = listOf(
            Triple("texto principal / fondo", esquema.onBackground, esquema.background),
            Triple("texto / tarjeta", esquema.onSurface, esquema.surface),
            Triple("texto / diálogo", esquema.onSurface, esquema.surfaceContainerHigh),
            Triple("texto / menú", esquema.onSurface, esquema.surfaceContainer),
            Triple("texto secundario / tarjeta", esquema.onSurfaceVariant, esquema.surface),
            Triple("texto secundario / fondo", esquema.onSurfaceVariant, esquema.background),
            Triple("texto secundario / variante", esquema.onSurfaceVariant, esquema.surfaceVariant),
            Triple("texto secundario / destacado", esquema.onSurfaceVariant, esquema.primaryContainer),
            Triple("texto secundario / seleccionado", esquema.onSurfaceVariant, esquema.secondaryContainer),
            Triple("texto / destacado", esquema.onSurface, esquema.primaryContainer),
            Triple("texto / seleccionado", esquema.onSurface, esquema.secondaryContainer),
            Triple("texto / variante", esquema.onSurface, esquema.surfaceVariant),
            Triple("botón principal", esquema.onPrimary, esquema.primary),
            Triple("botón secundario", esquema.onSecondary, esquema.secondary),
            Triple("botón terciario", esquema.onTertiary, esquema.tertiary),
            Triple("contenedor primario", esquema.onPrimaryContainer, esquema.primaryContainer),
            Triple("contenedor secundario", esquema.onSecondaryContainer, esquema.secondaryContainer),
            Triple("contenedor terciario", esquema.onTertiaryContainer, esquema.tertiaryContainer),
            Triple("enlace / tarjeta", esquema.primary, esquema.surface),
            Triple("enlace / fondo", esquema.primary, esquema.background),
            Triple("enlace / variante", esquema.primary, esquema.surfaceVariant),
            Triple("enlace / destacado", esquema.primary, esquema.primaryContainer),
            Triple("enlace / seleccionado", esquema.primary, esquema.secondaryContainer),
            Triple("etiqueta secundaria / tarjeta", esquema.secondary, esquema.surface),
            Triple("etiqueta secundaria / fondo", esquema.secondary, esquema.background),
            Triple("aviso emergente", esquema.inverseOnSurface, esquema.inverseSurface)
        )
        val fallas = textos.filter { contraste(it.second, it.third) < 4.5 }
            .map { "$nombre ${it.first}: ${hex(it.second)} sobre ${hex(it.third)} = ${"%.2f".format(contraste(it.second, it.third))}" }
        assertTrue("Textos con poco contraste:\n" + fallas.joinToString("\n"), fallas.isEmpty())

        val bordes = listOf(esquema.surface, esquema.background)
            .filter { contraste(esquema.outline, it) < 3.0 }
        assertTrue("$nombre: el borde de los campos casi no se ve", bordes.isEmpty())
    }

    @Test
    fun modoClaroSeLeeBien() = revisar("Claro", LightColorScheme)

    @Test
    fun modoOscuroSeLeeBien() = revisar("Oscuro", DarkColorScheme)

    @Test
    fun modoClaroUsaLaPaleta() {
        assertEquals("#F4F7FA", hex(LightColorScheme.background))
        assertEquals("#FFFFFF", hex(LightColorScheme.surface))
        assertEquals("#14223D", hex(LightColorScheme.onBackground))
        assertEquals("#14223D", hex(LightColorScheme.onSurface))
        assertEquals("#0C7A85", hex(LightColorScheme.primary))
        assertEquals("#095E66", hex(LightColorScheme.secondary))
        assertEquals("#3A4E6E", hex(LightColorScheme.onSurfaceVariant))
        assertEquals("#15CFE0", hex(LightColorScheme.tertiary))
        assertEquals("#D5DEE8", hex(LightColorScheme.outlineVariant))
        assertEquals("#E8F5F6", hex(LightColorScheme.surfaceVariant))
        // Diálogos y menús blancos (no los tonos lilas por defecto de Material 3)
        assertEquals("#FFFFFF", hex(LightColorScheme.surfaceContainerHigh))
        assertEquals("#FFFFFF", hex(LightColorScheme.surfaceContainer))
    }

    @Test
    fun modoOscuroUsaLaPaleta() {
        assertEquals("#071D24", hex(DarkColorScheme.background))
        assertEquals("#0B2D32", hex(DarkColorScheme.surface))
        assertEquals("#BAC3D7", hex(DarkColorScheme.onBackground))
        assertEquals("#BAC3D7", hex(DarkColorScheme.onSurface))
        assertEquals("#15CFE0", hex(DarkColorScheme.primary))
        assertEquals("#071D24", hex(DarkColorScheme.onPrimary))
        assertEquals("#05393C", hex(DarkColorScheme.primaryContainer))
        assertEquals("#ABC9FE", hex(DarkColorScheme.secondary))
        assertEquals("#909DB4", hex(DarkColorScheme.onSurfaceVariant))
        assertEquals("#7686A3", hex(DarkColorScheme.outline))
        assertEquals("#3A4E6E", hex(DarkColorScheme.outlineVariant))
        // Sin negro absoluto en fondos ni superficies
        listOf(DarkColorScheme.background, DarkColorScheme.surface, DarkColorScheme.surfaceContainerLowest)
            .forEach { assertTrue("${hex(it)} es negro", hex(it) != "#000000") }
    }
}
