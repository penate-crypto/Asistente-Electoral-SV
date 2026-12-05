package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.data.AppFontSize
import com.example.data.LocalAppFontSize
import com.example.data.LocalAppFontScale

// Todos los colores salen de Color.kt. Cada «on…» es el color del texto que va sobre ese fondo.
// También se definen las superficies de Material 3 (diálogos, menús, hojas inferiores y tarjetas por defecto)
// para que no tomen los tonos lilas que Material 3 trae por defecto.
internal val DarkColorScheme = darkColorScheme(
    primary = SvDarkPrimary,                    // #15CFE0 botones principales, enlaces, iconos activos
    onPrimary = SvDarkOnPrimary,                // #071D24 texto oscuro sobre turquesa
    primaryContainer = SvDarkHighlight,         // #05393C fondo destacado
    onPrimaryContainer = SvDarkTextPrimary,
    inversePrimary = SvDarkSecondary,
    secondary = SvDarkAccentCeleste,            // #ABC9FE etiquetas informativas (el #0D8490 como texto daba 3.3 : 1)
    onSecondary = SvDarkOnPrimary,
    secondaryContainer = SvDarkSelectedContainer, // seleccionados
    onSecondaryContainer = SvDarkTextPrimary,
    tertiary = SvDarkAccentCeleste,
    onTertiary = SvDarkOnPrimary,
    tertiaryContainer = SvDarkSelectedContainer,
    onTertiaryContainer = SvDarkTextPrimary,
    background = SvDarkBackground,              // #071D24
    onBackground = SvDarkTextPrimary,           // #BAC3D7
    surface = SvDarkSurface,                    // #0B2D32
    onSurface = SvDarkTextPrimary,
    surfaceVariant = SvDarkSurfaceHigh,         // #0E3439
    onSurfaceVariant = SvDarkTextSecondary,     // #909DB4 descripciones y etiquetas
    surfaceTint = SvDarkPrimary,
    inverseSurface = SvDarkTextPrimary,
    inverseOnSurface = SvDarkBackground,
    outline = SvDarkInactive,                   // #7686A3 bordes de campos e inactivos
    outlineVariant = SvDarkDivider,             // #3A4E6E divisores
    surfaceBright = SvDarkSurfaceHigh,
    surfaceDim = SvDarkBackground,
    surfaceContainerLowest = SvDarkBackground,
    surfaceContainerLow = SvDarkSurface,
    surfaceContainer = SvDarkSurface,
    surfaceContainerHigh = SvDarkSurfaceHigh,
    surfaceContainerHighest = SvDarkSurfaceHigh,
    error = RedError,
    onError = Color.White
)

internal val LightColorScheme = lightColorScheme(
    primary = SvLightPrimary,                   // #0C7A85 botones principales, enlaces, iconos activos
    onPrimary = Color.White,                    // texto blanco sobre turquesa oscuro (5.1 : 1)
    primaryContainer = SvLightPrimaryContainer, // #DAF7FA
    onPrimaryContainer = SvLightTextPrimary,
    inversePrimary = SvLightAccentTurquoise,
    secondary = SvLightSecondary,               // #095E66 botones secundarios y estados destacados
    onSecondary = Color.White,
    secondaryContainer = SvLightSelectedContainer, // #EAF2FF seleccionados (celeste suave)
    onSecondaryContainer = SvLightTextPrimary,
    tertiary = SvLightAccentTurquoise,          // #15CFE0 indicadores y detalles
    onTertiary = SvLightTextPrimary,
    tertiaryContainer = SvLightSelectedContainer,
    onTertiaryContainer = SvLightTextPrimary,
    background = SvLightBackground,             // #F4F7FA
    onBackground = SvLightTextPrimary,          // #14223D
    surface = SvLightSurface,                   // #FFFFFF
    onSurface = SvLightTextPrimary,
    surfaceVariant = SvLightInfoBackground,     // #E8F5F6 fondo informativo
    onSurfaceVariant = SvLightTextSecondary,    // #3A4E6E
    surfaceTint = SvLightPrimary,
    inverseSurface = SvLightTextPrimary,
    inverseOnSurface = SvLightBackground,
    outline = SvLightOutline,                   // #7D8DA6 bordes de campos
    outlineVariant = SvLightDivider,            // #D5DEE8 divisores
    surfaceBright = SvLightSurface,
    surfaceDim = SvLightDivider,
    surfaceContainerLowest = SvLightSurface,
    surfaceContainerLow = SvLightSurface,
    surfaceContainer = SvLightSurface,
    surfaceContainerHigh = SvLightSurface,
    surfaceContainerHighest = SvLightInfoBackground,
    error = RedError,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    appFontSize: AppFontSize = AppFontSize.MEDIANO,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // La tipografía base queda fija en «Mediano» (el diseño de la app). El tamaño elegido en Ajustes
    // se aplica a TODO el texto (también a los Text con fontSize fijo) ajustando la escala de letra:
    // Pequeño = 87 %, Mediano = 100 %, Grande = 113 %. Se multiplica por la escala del sistema del teléfono.
    val typography = createElectoralTypography(AppFontSize.MEDIANO)
    val densidadSistema = LocalDensity.current
    val escalaApp = appFontSize.scaleFactor / AppFontSize.MEDIANO.scaleFactor
    val densidadApp = Density(
        density = densidadSistema.density,
        fontScale = densidadSistema.fontScale * escalaApp
    )

    CompositionLocalProvider(
        LocalAppFontSize provides appFontSize,
        LocalAppFontScale provides appFontSize.scaleFactor,
        LocalDensity provides densidadApp
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
