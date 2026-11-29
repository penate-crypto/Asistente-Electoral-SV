# PROMPT 15 para AI Studio — Carrusel: botón «Buscar en el libro» oculto en celulares + Ajustes › Tamaño del texto no funciona

No necesita archivos adjuntos. Aplícalo sobre la versión actual (después del Prompt 13).

---

Corrige estos 2 errores. No cambies nada más.

## Error 1: en la Biblioteca en modo Carrusel no se ve el botón «Buscar en el libro» en celulares (en tablet sí)

Causa: en `TarjetaCarrusel` (archivo `app/src/main/java/com/example/ui/BibliotecaVistas.kt`) la tarjeta se reparte con pesos fijos: la portada ocupa `weight(0.55f)` y la parte de abajo `weight(0.45f)`. En un celular, ese 45 % es más bajo que lo que necesitan el título, la categoría y los 2 botones de 48 dp, y el segundo botón queda recortado. En tablet hay más alto y por eso sí se ve.

Solución: la parte de abajo (título, categoría y botones) toma SIEMPRE su alto completo y la portada de color usa solo el espacio que sobra (y se achica en pantallas bajas). Si la pantalla es muy baja, la tarjeta se puede deslizar hacia arriba.

a) Reemplaza COMPLETA la función `TarjetaCarrusel` por esta:

```kotlin
@Composable
private fun TarjetaCarrusel(doc: PdfDocument, onAbrir: (PdfDocument) -> Unit, onBuscar: (PdfDocument) -> Unit, modifier: Modifier = Modifier) {
    // La parte de abajo (título, categoría y los 2 botones) SIEMPRE se muestra completa.
    // La portada de color usa solo el espacio que sobra y se achica en teléfonos pequeños
    // o con letra grande. Si ni así cabe, la tarjeta se puede deslizar hacia arriba.
    BoxWithConstraints(modifier = modifier.testTag("carrusel_item_${doc.id}")) {
        val espacioBajo = maxHeight < 440.dp
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = if (espacioBajo) Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                           else Modifier.fillMaxSize()
            ) {
                // Portada de color: ocupa lo que sobra (o 150 dp fijos si la pantalla es baja)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (espacioBajo) Modifier.height(150.dp) else Modifier.weight(1f))
                        .background(colorPortada(doc))
                ) {
                    val compacta = maxHeight < 170.dp
                    Column(modifier = Modifier.fillMaxSize().padding(if (compacta) 12.dp else 18.dp)) {
                        textoPaginas(doc)?.let {
                            Text(
                                text = "PDF · $it",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(if (compacta) 40.dp else 72.dp)
                            )
                        }
                        Text(
                            text = nombreCorto(doc),
                            fontSize = if (compacta) 18.sp else 22.sp,
                            lineHeight = if (compacta) 22.sp else 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = if (compacta) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // Datos y botones: con su alto completo, sin recortarse
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = doc.title,
                        fontSize = 16.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    EtiquetaCategoria(doc.category)
                    Spacer(modifier = Modifier.height(4.dp))
                    BotonesDocumento(doc, onAbrir, onBuscar, vertical = true)
                }
            }
        }
    }
}
```

b) En los `import` de ese mismo archivo agrega (si faltan):

```kotlin
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
```

c) En `BibliotecaCarrusel`, el espacio final para la burbuja de Urnita baja de 84 dp a 76 dp:

```diff
         // espacio para la burbuja de Urnita
-        Spacer(modifier = Modifier.height(84.dp))
+        Spacer(modifier = Modifier.height(76.dp))
```

d) En el mapa `paginasPdf`, el instructivo nuevo tiene 61 páginas:

```diff
-    "instructivo_jrv_tse" to 62,
+    "instructivo_jrv_tse" to 61,
```

## Error 2: Ajustes › «Tamaño del texto» (Pequeño / Mediano / Grande) no cambia nada

Causa: la opción solo cambia `MaterialTheme.typography`, pero casi todos los textos de la app (más de 370) tienen un `fontSize = ...sp` fijo, que ignora la tipografía. Por eso al elegir otro tamaño no se nota ningún cambio.

Solución: aplicar el tamaño elegido a TODO el texto de la app en un solo lugar, ajustando la escala de letra (`fontScale`) de `LocalDensity`. Así funciona también con los `fontSize` fijos, sin tocar cada pantalla. La tipografía queda fija en «Mediano» (el diseño actual), y el tamaño elegido se aplica así: Pequeño = 87 %, Mediano = 100 % (igual que ahora), Grande = 113 %. Se multiplica por el tamaño de letra del sistema del teléfono.

En `app/src/main/java/com/example/ui/theme/Theme.kt`, dentro de `MyApplicationTheme`:

a) Reemplaza la línea

```kotlin
    val typography = createElectoralTypography(appFontSize)
```

por

```kotlin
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
```

b) En el `CompositionLocalProvider` de esa función agrega `LocalDensity provides densidadApp`:

```kotlin
    CompositionLocalProvider(
        LocalAppFontSize provides appFontSize,
        LocalAppFontScale provides appFontSize.scaleFactor,
        LocalDensity provides densidadApp
    ) {
```

c) Agrega los imports:

```kotlin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
```

No cambies `AppFontSize`, `AppSettingsManager` ni `ConfiguracionScreen`: la opción ya guarda bien el valor; solo no se estaba aplicando.

## Pruebas

1. En un celular, Biblioteca en modo Carrusel: en cada libro se ven completos «Abrir PDF» y «Buscar en el libro», en tema claro y oscuro. Desliza varios libros (por ejemplo, la Ley Especial de Reestructuración Municipal, con título largo).
2. Pon el celular con letra grande (Ajustes del teléfono › Pantalla › Tamaño de fuente) y repite: los dos botones siguen viéndose; la portada de color se hace más pequeña.
3. En un celular pequeño, si la tarjeta no cabe completa, al deslizar la tarjeta hacia arriba aparece el botón «Buscar en el libro».
4. Ajustes › Tamaño del texto: Pequeño, Mediano y Grande cambian el tamaño de las letras en toda la app (Biblioteca, asistente, Test, Paso a paso, Ajustes). Mediano se ve igual que antes. Cierra y abre la app: el tamaño elegido se mantiene.
5. Con «Grande», revisa que el carrusel siga mostrando los dos botones.
