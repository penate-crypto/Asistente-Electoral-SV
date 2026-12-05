package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// PALETA DE COLORES - ASISTENTE ELECTORAL SV (Prompt 28)
//
// Regla de legibilidad: todo texto debe tener un contraste de al menos 4.5 : 1 con su fondo
// (bordes de campos y botones, al menos 3 : 1). Lo comprueba PaletaDeColoresTest.
// Donde un color de la paleta de referencia no alcanzaba ese mínimo, se usa el tono más cercano
// que sí lo alcanza (se indica «ajustado»). Los tonos «derivados» son mezclas suaves de la misma paleta
// para los roles de Material 3 que la paleta no define (contenedores y superficies elevadas).
// =========================================================================

// --- MODO CLARO ---
val SvLightBackground = Color(0xFFF4F7FA)      // Fondo principal
val SvLightSurface = Color(0xFFFFFFFF)         // Tarjetas, formularios, ventanas y paneles
val SvLightTextPrimary = Color(0xFF14223D)     // Texto principal, títulos y encabezados (azul marino)
val SvLightPrimary = Color(0xFF0C7A85)         // Color primario: turquesa oscuro (ajustado de #0D8490 para llegar a 4.5 : 1)
val SvLightSecondary = Color(0xFF095E66)       // Color secundario: verde petróleo
val SvLightTextSecondary = Color(0xFF3A4E6E)   // Texto secundario
val SvLightAccentTurquoise = Color(0xFF15CFE0) // Acento turquesa: indicadores y detalles
val SvLightAccentCeleste = Color(0xFFABC9FE)   // Acento celeste: selecciones y estados activos
val SvLightDivider = Color(0xFFD5DEE8)         // Bordes y divisores discretos
val SvLightInfoBackground = Color(0xFFE8F5F6)  // Fondo informativo
val SvLightPrimaryContainer = Color(0xFFDAF7FA)   // Derivado: turquesa suave (16 % de #15CFE0)
val SvLightSelectedContainer = Color(0xFFEAF2FF)  // Derivado: celeste suave (25 % de #ABC9FE)
val SvLightOutline = Color(0xFF7D8DA6)            // Derivado: borde de campos de texto (3.4 : 1 sobre blanco)

// --- MODO OSCURO ---
val SvDarkBackground = Color(0xFF071D24)       // Fondo principal: verde azulado muy oscuro (sin negro absoluto)
val SvDarkSurface = Color(0xFF0B2D32)          // Tarjetas, paneles, formularios y superficies elevadas
val SvDarkTextPrimary = Color(0xFFBAC3D7)      // Títulos y textos principales (azul grisáceo claro)
val SvDarkPrimary = Color(0xFF15CFE0)          // Color primario: turquesa brillante
val SvDarkSecondary = Color(0xFF0D8490)        // Color secundario: turquesa oscuro (solo fondos y bordes, no texto)
val SvDarkTextSecondary = Color(0xFF909DB4)    // Texto secundario (ajustado de #7686A3: sobre tarjetas daba 3.4 : 1)
val SvDarkInactive = Color(0xFF7686A3)         // Elementos inactivos y bordes de campos
val SvDarkDivider = Color(0xFF3A4E6E)          // Bordes y divisores (azul pizarra)
val SvDarkAccentCeleste = Color(0xFFABC9FE)    // Acento celeste: estados seleccionados e informativos
val SvDarkHighlight = Color(0xFF05393C)        // Fondo destacado
val SvDarkOnPrimary = Color(0xFF071D24)        // Texto sobre botones turquesa
val SvDarkSurfaceHigh = Color(0xFF0E3439)      // Derivado: superficie un poco más clara (diálogos, variantes)
val SvDarkSelectedContainer = Color(0xFF183942) // Derivado: celeste muy suave sobre la tarjeta (8 % de #ABC9FE)

// --- COLORES FUNCIONALES Y DE ESTADO (sin cambios) ---
val GoldWarning = Color(0xFFD97706)            // Advertencias
val RedError = Color(0xFFEF4444)               // Errores y alertas
val GreenSuccess = Color(0xFF10B981)           // Éxito / Respuestas correctas
