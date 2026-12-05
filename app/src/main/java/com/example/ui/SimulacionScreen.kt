package com.example.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ElectoralLibraryData
import com.example.data.ElectoralSimulationRepository
import com.example.data.ExamBankData
import com.example.data.ExamQuestion
import com.example.data.PdfDocument
import com.example.data.QuestionType
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import com.example.data.search.model.ElectoralSituation
import com.example.ui.components.BallotVisualizerView
import com.example.viewmodel.ElectoralViewModel

// =====================================================================================
// PESTAÑA TEST
// • Botón grande y aparte «Examen Electoral»: se abre en pantalla limpia (sin menú, sin pestañas
//   y sin la burbuja de Urnita), una pregunta a la vez, solo con la X y «Siguiente».
// • «Modo estudio»: las 125 preguntas del banco con su respuesta, en pantalla completa.
// • «Casos y soluciones»: ventana emergente con 30 situaciones frecuentes del banco de conocimiento.
// Todo funciona sin internet.
// =====================================================================================

/** Las 30 situaciones más comunes de la mesa (ids del banco de conocimiento JSON), en este orden. */
val CASOS_FRECUENTES_IDS = listOf(
    "INST-002", "INST-005", "INST-007", "INST-012", "INST-014",
    "DUI-001", "DUI-002", "DUI-003", "DUI-007",
    "VOT-002", "VOT-004", "VOT-005", "VOT-006", "VOT-007", "VOT-008", "VOT-010", "VOT-014", "VOT-016", "VOT-019", "VOT-033", "VOT-036",
    "SEG-001", "ARM-001", "SEG-009",
    "VIG-007", "VIG-009",
    "ESC-005", "ESC-007", "ESC-013", "ESC-027"
)

/** Temas del Modo estudio: los cinco grupos de 20 preguntas y «Generales» para el resto. */
private val TEMAS_ESTUDIO = listOf(
    "Generales" to null,
    "Miembros de la JRV" to "Miembros de la JRV",
    "Código Electoral" to "Código Electoral",
    "Procesos electorales" to "Procesos Electorales",
    "Situaciones en el centro" to "Situaciones en Centro de Voto",
    "Ley seca y reglamentos" to "Ley Seca y Reglamentos"
)
private val CATEGORIAS_DE_GRUPO = TEMAS_ESTUDIO.mapNotNull { it.second }.toSet()

private fun temaDe(q: ExamQuestion): String =
    TEMAS_ESTUDIO.firstOrNull { it.second == q.category }?.first ?: "Generales"

private const val PREFS_TEST = "test_electoral"

private fun normalizarTexto(s: String): String =
    java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/** Documento de la Biblioteca para una pregunta (por su sourceDocumentId). */
private fun documentoDe(q: ExamQuestion): PdfDocument =
    ElectoralLibraryData.documents.firstOrNull { it.id == q.sourceDocumentId } ?: ElectoralLibraryData.documents.first()

private data class FuenteAbierta(val doc: PdfDocument, val indicePagina: Int)

@Composable
private fun colorOk(): Color = if (esTemaOscuro()) Color(0xFF9EF0C4) else Color(0xFF14532D)
@Composable
private fun fondoOk(): Color = if (esTemaOscuro()) Color(0xFF0F3B2E) else Color(0xFFE3F6EA)
@Composable
private fun bordeOk(): Color = if (esTemaOscuro()) Color(0xFF2E7D5B) else Color(0xFF43A047)
@Composable
private fun colorMal(): Color = if (esTemaOscuro()) Color(0xFFFFC9D2) else Color(0xFF7A1325)
@Composable
private fun fondoMal(): Color = if (esTemaOscuro()) Color(0xFF3D1620) else Color(0xFFFDE7EA)

@Composable
fun SimulacionScreen(
    viewModel: ElectoralViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var verExamen by rememberSaveable { mutableStateOf(false) }
    var verEstudio by rememberSaveable { mutableStateOf(false) }
    var verCasos by rememberSaveable { mutableStateOf(false) }
    var ultimoResultado by remember {
        mutableStateOf(context.getSharedPreferences(PREFS_TEST, Context.MODE_PRIVATE).getInt("ultimo_aciertos", -1))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp)
            .testTag("test_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Test", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            Text(
                "Ponga a prueba lo que sabe antes de la elección.",
                fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TarjetaExamen(onComenzar = { verExamen = true })

        if (ultimoResultado >= 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShowChart, contentDescription = null, tint = colorAcento(), modifier = Modifier.size(20.dp))
                }
                Column {
                    Text("Su último examen", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "$ultimoResultado de 25 correctas · ${ultimoResultado * 4} %",
                        fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Text(
            "Otras formas de practicar",
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 6.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            TarjetaPractica(
                icono = Icons.AutoMirrored.Filled.MenuBook,
                titulo = "Modo estudio",
                texto = "Las ${ExamBankData.all125Questions.size} preguntas con su respuesta.",
                etiqueta = "test_boton_estudio",
                onClick = { verEstudio = true },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            TarjetaPractica(
                icono = Icons.Default.Lightbulb,
                titulo = "Casos y soluciones",
                texto = "Las ${CASOS_FRECUENTES_IDS.size} situaciones más comunes.",
                etiqueta = "test_boton_casos",
                onClick = { verCasos = true },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }

    if (verExamen) {
        ExamenPantallaLimpia(
            viewModel = viewModel,
            onCerrar = { verExamen = false },
            onTerminado = { aciertos ->
                ultimoResultado = aciertos
                context.getSharedPreferences(PREFS_TEST, Context.MODE_PRIVATE).edit().putInt("ultimo_aciertos", aciertos).apply()
            }
        )
    }
    if (verEstudio) {
        ModoEstudioPantalla(viewModel = viewModel, onCerrar = { verEstudio = false })
    }
    if (verCasos) {
        CasosYSolucionesVentana(viewModel = viewModel, onCerrar = { verCasos = false })
    }
}

@Composable
private fun TarjetaExamen(onComenzar: () -> Unit) {
    val oscuro = esTemaOscuro()
    val fondo = if (oscuro) Color(0xFF05393C) else Color(0xFF14223D)
    Surface(
        onClick = onComenzar,
        shape = RoundedCornerShape(22.dp),
        color = fondo,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth().testTag("test_boton_examen")
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (oscuro) Color(0xFF071D24) else Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Assignment, contentDescription = null, tint = if (oscuro) Color(0xFF15CFE0) else Color.White, modifier = Modifier.size(30.dp))
                }
                Column {
                    Text("EXAMEN ELECTORAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Color(0xFF15CFE0))
                    Text("25 preguntas", fontSize = 21.sp, lineHeight = 25.sp, fontWeight = FontWeight.Black)
                }
            }
            Text("Se abre en pantalla completa: una pregunta a la vez y su nota al final.", fontSize = 14.5.sp, lineHeight = 21.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Una a la vez", "Nota al final", "Con su fuente").forEach {
                    Text(
                        it,
                        fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.primary),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Comenzar examen", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun TarjetaPractica(icono: ImageVector, titulo: String, texto: String, etiqueta: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 132.dp).testTag(etiqueta)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = colorAcento(), modifier = Modifier.size(22.dp))
            }
            Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(texto, fontSize = 12.5.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Ventana a pantalla completa (tapa el menú, las pestañas y la burbuja de Urnita). */
@Composable
private fun PantallaCompleta(onAtras: () -> Unit, etiqueta: String, contenido: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onAtras,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            // false: la ventana recibe el tamaño real de las barras del teléfono, así systemBarsPadding()
            // deja el botón «Siguiente» siempre por encima de los botones de navegación.
            decorFitsSystemWindows = false
        )
    ) {
        OcultarBotonesEnVentana()
        Surface(
            modifier = Modifier.fillMaxSize().testTag(etiqueta),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            contenido()
        }
    }
}

/** El PDF de la fuente, encima de la pantalla actual; al cerrarlo se vuelve a donde estaba la persona. */
@Composable
private fun VisorFuente(fuente: FuenteAbierta, viewModel: ElectoralViewModel, onCerrar: () -> Unit) {
    PantallaCompleta(onAtras = onCerrar, etiqueta = "test_visor_fuente") {
        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            PdfReaderScreen(
                document = fuente.doc,
                initialPageIndex = fuente.indicePagina,
                onClose = onCerrar,
                viewModel = viewModel
            )
        }
    }
}

// ------------------------------------------------------------------------------------
// EXAMEN ELECTORAL (pantalla limpia)
// ------------------------------------------------------------------------------------

@Composable
private fun ExamenPantallaLimpia(viewModel: ElectoralViewModel, onCerrar: () -> Unit, onTerminado: (Int) -> Unit) {
    var preguntas by remember { mutableStateOf(ElectoralSimulationRepository.getRandom25ExamQuestions()) }
    var indice by rememberSaveable { mutableIntStateOf(0) }
    val respuestas = remember { mutableStateMapOf<Int, Int>() }
    var terminado by rememberSaveable { mutableStateOf(false) }
    var pedirSalir by remember { mutableStateOf(false) }
    var verErrores by remember { mutableStateOf(false) }
    var fuente by remember { mutableStateOf<FuenteAbierta?>(null) }

    PantallaCompleta(
        onAtras = { if (terminado) onCerrar() else pedirSalir = true },
        etiqueta = "examen_pantalla_limpia"
    ) {
        if (!terminado) {
            val q = preguntas[indice]
            val elegida = respuestas[indice]
            val ultima = indice == preguntas.lastIndex
            Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                CabeceraExamen(
                    titulo = "Examen Electoral",
                    subtitulo = "Pregunta ${indice + 1} de ${preguntas.size}",
                    avance = (indice + 1f) / preguntas.size,
                    descripcionX = "Salir del examen",
                    onX = { pedirSalir = true }
                )
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        q.category,
                        fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                    Text(q.questionText, fontSize = 21.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    if (q.type == QuestionType.BALLOT_VALIDITY && q.ballotMarkType != null) {
                        BallotVisualizerView(markType = q.ballotMarkType, modifier = Modifier.fillMaxWidth())
                    }
                    q.situationContext?.let { ctx ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)).padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = colorAcento(), modifier = Modifier.size(18.dp))
                            Text(ctx, fontSize = 13.5.sp, lineHeight = 19.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        q.options.forEachIndexed { j, texto ->
                            OpcionRespuesta(
                                letra = "ABCD".getOrElse(j) { 'E' + j - 4 }.toString(),
                                texto = texto,
                                elegida = elegida == j,
                                onElegir = { respuestas[indice] = j },
                                etiqueta = "examen_opcion_$j"
                            )
                        }
                    }
                }
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                    Button(
                        onClick = {
                            if (elegida == null) return@Button
                            if (ultima) {
                                terminado = true
                                onTerminado(preguntas.indices.count { respuestas[it] == preguntas[it].correctOptionIndex })
                            } else {
                                indice += 1
                            }
                        },
                        enabled = elegida != null,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp).height(56.dp)
                            .testTag("examen_siguiente")
                    ) {
                        Text(if (ultima) "Terminar examen" else "Siguiente", fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        } else if (!verErrores) {
            ResultadoExamen(
                aciertos = preguntas.indices.count { respuestas[it] == preguntas[it].correctOptionIndex },
                total = preguntas.size,
                onCerrar = onCerrar,
                onRepasar = { verErrores = true },
                onOtraVez = {
                    preguntas = ElectoralSimulationRepository.getRandom25ExamQuestions()
                    respuestas.clear()
                    indice = 0
                    terminado = false
                }
            )
        } else {
            val errores = preguntas.indices.filter { respuestas[it] != preguntas[it].correctOptionIndex }
            Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                CabeceraSimple(
                    titulo = "Mis errores",
                    subtitulo = if (errores.size == 1) "1 pregunta" else "${errores.size} preguntas",
                    iconoVolver = true,
                    onX = { verErrores = false }
                )
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (errores.isEmpty()) {
                        item { Text("¡No tuvo errores!", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    }
                    items(errores) { i ->
                        TarjetaPreguntaConRespuesta(
                            numero = "Pregunta ${i + 1}",
                            q = preguntas[i],
                            mostrarRespuesta = true,
                            respuestaPersona = respuestas[i],
                            onAlternar = null,
                            onFuente = { fuente = FuenteAbierta(documentoDe(preguntas[i]), ((preguntas[i].sourcePage ?: 1) - 1).coerceAtLeast(0)) }
                        )
                    }
                }
            }
        }
    }

    if (pedirSalir) {
        AlertDialog(
            onDismissRequest = { pedirSalir = false },
            icon = { Icon(Icons.Default.WarningAmber, contentDescription = null) },
            title = { Text("¿Salir del examen?", fontWeight = FontWeight.Black) },
            text = { Text("Si sale ahora, se pierden las respuestas de este intento y vuelve a la pantalla principal.") },
            confirmButton = {
                Button(onClick = { pedirSalir = false }, modifier = Modifier.testTag("examen_seguir")) { Text("Seguir respondiendo") }
            },
            dismissButton = {
                TextButton(onClick = { pedirSalir = false; onCerrar() }, modifier = Modifier.testTag("examen_salir")) { Text("Salir") }
            }
        )
    }
    fuente?.let { f -> VisorFuente(f, viewModel) { fuente = null } }
}

@Composable
private fun CabeceraExamen(titulo: String, subtitulo: String, avance: Float, descripcionX: String, onX: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onX, modifier = Modifier.testTag("examen_x")) {
                    Icon(Icons.Default.Close, contentDescription = descripcionX, modifier = Modifier.size(26.dp))
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(subtitulo, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("examen_contador"))
                }
                Spacer(modifier = Modifier.width(48.dp))
            }
            LinearProgressIndicator(
                progress = { avance },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                drawStopIndicator = {}
            )
        }
    }
}

@Composable
private fun CabeceraSimple(titulo: String, subtitulo: String?, iconoVolver: Boolean, onX: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Row(modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onX, modifier = Modifier.testTag("pantalla_x")) {
                Icon(
                    if (iconoVolver) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Close,
                    contentDescription = if (iconoVolver) "Volver" else "Cerrar",
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                subtitulo?.let { Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Spacer(modifier = Modifier.width(48.dp))
        }
    }
}

@Composable
private fun OpcionRespuesta(letra: String, texto: String, elegida: Boolean, onElegir: () -> Unit, etiqueta: String) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (elegida) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
            .border(if (elegida) 2.5.dp else 1.5.dp, if (elegida) primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .selectable(selected = elegida, role = Role.RadioButton, onClick = onElegir)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(etiqueta),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (elegida) primary else Color.Transparent)
                .border(if (elegida) 0.dp else 2.dp, MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(letra, fontSize = 15.sp, fontWeight = FontWeight.Black, color = if (elegida) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
        }
        Text(
            texto,
            fontSize = 15.5.sp, lineHeight = 21.sp,
            fontWeight = if (elegida) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ResultadoExamen(aciertos: Int, total: Int, onCerrar: () -> Unit, onRepasar: () -> Unit, onOtraVez: () -> Unit) {
    val porcentaje = if (total > 0) aciertos * 100 / total else 0
    val aprobado = porcentaje >= 70
    val errores = total - aciertos
    val primary = MaterialTheme.colorScheme.primary
    val pista = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = Modifier.fillMaxSize().systemBarsPadding().testTag("examen_resultado")) {
        CabeceraSimple(titulo = "Resultado del examen", subtitulo = null, iconoVolver = false, onX = onCerrar)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UrnitaMascota(ancho = 112.dp)
            Text(
                if (aprobado) "¡Buen trabajo!" else "¡Siga practicando!",
                fontSize = 26.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground
            )
            Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val grosor = 16.dp.toPx()
                    val lado = size.minDimension - grosor
                    val esquina = Offset(grosor / 2, grosor / 2)
                    drawArc(pista, 0f, 360f, false, esquina, Size(lado, lado), style = Stroke(grosor))
                    drawArc(primary, -90f, 360f * porcentaje / 100f, false, esquina, Size(lado, lado), style = Stroke(grosor, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$porcentaje %", fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
                    Text("$aciertos de $total", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                CuadroResultado("$aciertos", "Correctas", fondoOk(), colorOk(), Modifier.weight(1f))
                CuadroResultado("$errores", "Incorrectas", fondoMal(), colorMal(), Modifier.weight(1f))
            }
            if (errores > 0) {
                Button(
                    onClick = onRepasar,
                    shape = RoundedCornerShape(27.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("examen_repasar_errores")
                ) {
                    Text(if (errores == 1) "Repasar mi error" else "Repasar mis $errores errores", fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }
            OutlinedButton(
                onClick = onOtraVez,
                shape = RoundedCornerShape(27.dp),
                border = BorderStroke(1.5.dp, colorAcento()),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colorAcento()),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("examen_otra_vez")
            ) {
                Text("Hacer otro examen", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CuadroResultado(numero: String, texto: String, fondo: Color, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(fondo).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(numero, fontSize = 26.sp, fontWeight = FontWeight.Black, color = color)
        Text(texto, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// ------------------------------------------------------------------------------------
// MODO ESTUDIO (las 125 preguntas con su respuesta)
// ------------------------------------------------------------------------------------

@Composable
private fun ModoEstudioPantalla(viewModel: ElectoralViewModel, onCerrar: () -> Unit) {
    val todas = remember { ExamBankData.all125Questions }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var tema by rememberSaveable { mutableStateOf<String?>(null) }
    var verTodas by rememberSaveable { mutableStateOf(false) }
    val abiertas = remember { mutableStateMapOf<Int, Boolean>() }
    var fuente by remember { mutableStateOf<FuenteAbierta?>(null) }
    val nb = normalizarTexto(busqueda.trim())
    val lista = remember(nb, tema) {
        todas.withIndex().filter { (_, q) ->
            (tema == null || temaDe(q) == tema) &&
                (nb.isEmpty() || normalizarTexto(q.questionText + " " + q.options.joinToString(" ") + " " + q.explanation + " " + q.normativeReference).contains(nb))
        }
    }

    PantallaCompleta(onAtras = onCerrar, etiqueta = "modo_estudio") {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCerrar, modifier = Modifier.testTag("estudio_x")) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar el modo estudio", modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Modo estudio", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("${todas.size} preguntas con su respuesta", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text("Buscar: DUI, escrutinio, vigilante…") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (busqueda.isNotEmpty()) IconButton(onClick = { busqueda = "" }) { Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda") }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().testTag("estudio_buscar")
                    )
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipTema("Todas", todas.size, tema == null) { tema = null }
                        TEMAS_ESTUDIO.forEach { (nombre, _) ->
                            ChipTema(nombre, todas.count { temaDe(it) == nombre }, tema == nombre) { tema = nombre }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (lista.size == 1) "1 pregunta" else "${lista.size} preguntas",
                    fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f)
                )
                Text("Ver todas las respuestas", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = verTodas, onCheckedChange = { verTodas = it }, modifier = Modifier.testTag("estudio_ver_todas"))
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().testTag("estudio_lista")
            ) {
                if (lista.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No hay preguntas con esa palabra", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Pruebe con otra palabra o elija «Todas».", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                items(lista, key = { it.index }) { (i, q) ->
                    TarjetaPreguntaConRespuesta(
                        numero = "Pregunta ${i + 1}",
                        q = q,
                        mostrarRespuesta = verTodas || abiertas[i] == true,
                        respuestaPersona = null,
                        onAlternar = { abiertas[i] = !(abiertas[i] ?: false) },
                        onFuente = { fuente = FuenteAbierta(documentoDe(q), ((q.sourcePage ?: 1) - 1).coerceAtLeast(0)) }
                    )
                }
            }
        }
    }
    fuente?.let { f -> VisorFuente(f, viewModel) { fuente = null } }
}

@Composable
private fun ChipTema(nombre: String, cantidad: Int, activo: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = activo,
        onClick = onClick,
        label = { Text("$nombre  $cantidad", fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium) },
        modifier = Modifier.heightIn(min = 40.dp)
    )
}

@Composable
private fun TarjetaPreguntaConRespuesta(
    numero: String,
    q: ExamQuestion,
    mostrarRespuesta: Boolean,
    respuestaPersona: Int?,
    onAlternar: (() -> Unit)?,
    onFuente: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    numero,
                    fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.primary).padding(horizontal = 9.dp, vertical = 4.dp)
                )
                Text(q.category, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = colorAcento())
            }
            Text(q.questionText, fontSize = 16.5.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            q.options.forEachIndexed { j, texto ->
                val correcta = mostrarRespuesta && j == q.correctOptionIndex
                val suya = respuestaPersona == j && j != q.correctOptionIndex
                val apagada = mostrarRespuesta && !correcta && !suya
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (correcta) fondoOk() else if (suya) fondoMal() else Color.Transparent)
                        .border(
                            if (correcta || suya) 1.5.dp else 1.dp,
                            if (correcta) bordeOk() else if (suya) colorMal() else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape)
                            .background(if (correcta) bordeOk() else Color.Transparent)
                            .border(if (correcta) 0.dp else 1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "ABCD".getOrElse(j) { 'E' + j - 4 }.toString(),
                            fontSize = 12.5.sp, fontWeight = FontWeight.Black,
                            color = if (correcta) Color.White else if (apagada) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        texto + if (suya) "  (su respuesta)" else "",
                        fontSize = 14.sp, lineHeight = 20.sp,
                        fontWeight = if (correcta) FontWeight.Bold else FontWeight.Normal,
                        color = if (correcta) colorOk() else if (suya) colorMal() else if (apagada) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (mostrarRespuesta) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.background).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = colorAcento(), modifier = Modifier.size(20.dp))
                    Text(q.explanation, fontSize = 13.5.sp, lineHeight = 19.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                AssistChip(
                    onClick = onFuente,
                    label = { Text("Ver fuente: ${q.normativeReference} · pág. ${q.sourcePage ?: 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = colorAcento(),
                        leadingIconContentColor = colorAcento()
                    ),
                    border = null,
                    modifier = Modifier.heightIn(min = 40.dp)
                )
            }
            onAlternar?.let { alternar ->
                OutlinedButton(
                    onClick = alternar,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, colorAcento()),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (mostrarRespuesta) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = colorAcento()
                    ),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text(if (mostrarRespuesta) "Ocultar respuesta" else "Ver respuesta", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ------------------------------------------------------------------------------------
// CASOS Y SOLUCIONES (ventana emergente, 30 situaciones del banco de conocimiento)
// ------------------------------------------------------------------------------------

private data class EstiloGrupo(val nombre: String, val color: Color, val icono: ImageVector)

private fun grupoDe(s: ElectoralSituation): EstiloGrupo = when {
    s.id.startsWith("INST") -> EstiloGrupo("Instalación", Color(0xFF00707A), Icons.Default.Home)
    s.id.startsWith("DUI") -> EstiloGrupo("DUI", Color(0xFF0D47A1), Icons.Default.Badge)
    s.id.startsWith("VOT") -> EstiloGrupo("Votación", Color(0xFF6A1B9A), Icons.Default.HowToVote)
    s.id.startsWith("SEG") || s.id.startsWith("ARM") -> EstiloGrupo("Seguridad", Color(0xFF991B1B), Icons.Default.Shield)
    s.id.startsWith("VIG") -> EstiloGrupo("Vigilantes", Color(0xFF8A4B00), Icons.Default.Visibility)
    else -> EstiloGrupo("Escrutinio", Color(0xFF2E6B30), Icons.Default.Checklist)
}

private val NOMBRES_GRUPO = listOf("Instalación", "DUI", "Votación", "Seguridad", "Vigilantes", "Escrutinio")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CasosYSolucionesVentana(viewModel: ElectoralViewModel, onCerrar: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_TEST, Context.MODE_PRIVATE) }
    val casos = remember { CASOS_FRECUENTES_IDS.mapNotNull { ElectoralKnowledgeBase.findById(it) } }
    var vistos by remember { mutableStateOf(prefs.getStringSet("casos_repasados", emptySet())?.toSet() ?: emptySet()) }
    var abierto by rememberSaveable { mutableIntStateOf(-1) }
    var grupo by rememberSaveable { mutableStateOf<String?>(null) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var fuente by remember { mutableStateOf<FuenteAbierta?>(null) }

    fun abrir(i: Int) {
        abierto = i
        vistos = vistos + casos[i].id
        prefs.edit().putStringSet("casos_repasados", vistos).apply()
    }

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("casos_ventana")
    ) {
        OcultarBotonesEnVentana()
        if (abierto < 0) {
            val nb = normalizarTexto(busqueda.trim())
            val lista = casos.withIndex().filter { (_, c) ->
                (grupo == null || grupoDe(c).nombre == grupo) &&
                    (nb.isEmpty() || normalizarTexto(c.id + " " + c.titulo + " " + c.descripcionSituacion + " " + c.respuesta.procedimiento.joinToString(" ")).contains(nb))
            }
            val repasados = casos.count { it.id in vistos }
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Lightbulb, contentDescription = null, tint = colorAcento(), modifier = Modifier.size(26.dp)) }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Casos y soluciones", fontSize = 21.sp, fontWeight = FontWeight.Black)
                            Text(
                                "Las ${casos.size} situaciones más comunes en la mesa, para repasar.",
                                fontSize = 13.5.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onCerrar, modifier = Modifier.testTag("casos_x")) { Icon(Icons.Default.Close, contentDescription = "Cerrar") }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Repasados", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$repasados de ${casos.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("casos_repasados"))
                        }
                        LinearProgressIndicator(
                            progress = { if (casos.isEmpty()) 0f else repasados.toFloat() / casos.size },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {}
                        )
                    }
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text("Buscar: DUI, tinta, arma, acta…") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(23.dp),
                        modifier = Modifier.fillMaxWidth().testTag("casos_buscar")
                    )
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipTema("Todos", casos.size, grupo == null) { grupo = null }
                        NOMBRES_GRUPO.forEach { g -> ChipTema(g, casos.count { grupoDe(it).nombre == g }, grupo == g) { grupo = g } }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
                    modifier = Modifier.fillMaxSize().testTag("casos_lista")
                ) {
                    if (lista.isEmpty()) {
                        item { Text("No hay casos con esa palabra.", modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center) }
                    }
                    items(lista, key = { it.value.id }) { (i, c) ->
                        val estilo = grupoDe(c)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { abrir(i) }
                                .padding(10.dp)
                                .testTag("caso_${c.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(estilo.color),
                                contentAlignment = Alignment.Center
                            ) { Icon(estilo.icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${c.id} · ${estilo.nombre}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorAcento())
                                Text(c.titulo, fontSize = 14.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold)
                            }
                            if (c.id in vistos) {
                                Box(Modifier.size(26.dp).clip(CircleShape).background(fondoOk()), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Check, contentDescription = "Repasado", tint = colorOk(), modifier = Modifier.size(16.dp))
                                }
                            } else {
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        } else {
            val c = casos[abierto]
            val estilo = grupoDe(c)
            val r = c.respuesta
            val oscuro = esTemaOscuro()
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f).testTag("caso_detalle")) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { abierto = -1 }, modifier = Modifier.testTag("caso_volver")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Casos", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colorAcento())
                    }
                    Text(
                        "Caso ${abierto + 1} de ${casos.size}",
                        fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onCerrar) { Icon(Icons.Default.Close, contentDescription = "Cerrar") }
                }
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(estilo.color), contentAlignment = Alignment.Center) {
                            Icon(estilo.icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Text("${c.id} · ${estilo.nombre}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorAcento())
                    }
                    Text(c.titulo, fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Black)
                    if (c.descripcionSituacion.isNotBlank()) {
                        Text(c.descripcionSituacion, fontSize = 14.5.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    SeccionCaso(
                        titulo = "Qué hacer", icono = Icons.Default.Check,
                        fondo = if (oscuro) Color(0xFF0F2E26) else Color(0xFFEAF7EF),
                        colorTitulo = if (oscuro) Color(0xFF9EF0C4) else Color(0xFF14532D),
                        textos = r.procedimiento, numerada = true,
                        colorNumero = if (oscuro) Color(0xFF2E7D5B) else Color(0xFF1B7A43)
                    )
                    if (r.noHacer.isNotEmpty()) {
                        SeccionCaso(
                            titulo = "Qué no hacer", icono = Icons.Default.Close,
                            fondo = if (oscuro) Color(0xFF33141C) else Color(0xFFFDEEF0),
                            colorTitulo = if (oscuro) Color(0xFFFFB3C0) else Color(0xFF8A1C30),
                            textos = r.noHacer.map { it.removePrefix("NO ").replaceFirstChar { ch -> ch.uppercase() } }, numerada = false,
                            colorNumero = if (oscuro) Color(0xFFFFB3C0) else Color(0xFF8A1C30)
                        )
                    }
                    r.advertencia?.let { aviso ->
                        val fondo = if (oscuro) Color(0xFF3A2A06) else Color(0xFFFFF4DB)
                        val texto = if (oscuro) Color(0xFFFFE1A6) else Color(0xFF5C3600)
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(fondo)
                                .border(1.5.dp, if (oscuro) Color(0xFFB7791F) else Color(0xFFE0A526), RoundedCornerShape(14.dp)).padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = texto, modifier = Modifier.size(20.dp))
                            Text("Atención: $aviso", fontSize = 14.sp, lineHeight = 20.sp, color = texto)
                        }
                    }
                    if (r.fuentesDocumentales.isNotEmpty()) {
                        Text("Base legal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            r.fuentesDocumentales.forEach { f ->
                                val doc = ElectoralLibraryData.documents.firstOrNull { it.id == f.pdfDocId }
                                AssistChip(
                                    onClick = { doc?.let { fuente = FuenteAbierta(it, ((f.pagina ?: 1) - 1).coerceAtLeast(0)) } },
                                    enabled = doc != null,
                                    label = {
                                        Text(
                                            "${f.documento.replace(" de El Salvador", "").replace(" de la República", "")}${f.seccion?.let { s -> ", $s" } ?: ""}",
                                            fontSize = 13.sp, fontWeight = FontWeight.Bold
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = colorAcento(),
                                        leadingIconContentColor = colorAcento()
                                    ),
                                    border = null,
                                    modifier = Modifier.heightIn(min = 40.dp)
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onCerrar()
                            viewModel.onQueryInputChange(c.titulo)
                            viewModel.submitQuery(c.titulo)
                        },
                        border = BorderStroke(1.5.dp, colorAcento()),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colorAcento()),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Consultar en el asistente", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (abierto > 0) abrir(abierto - 1) },
                        enabled = abierto > 0,
                        modifier = Modifier.weight(1f).height(50.dp).testTag("caso_anterior")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Anterior", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { if (abierto < casos.lastIndex) abrir(abierto + 1) },
                        enabled = abierto < casos.lastIndex,
                        modifier = Modifier.weight(1f).height(50.dp).testTag("caso_siguiente")
                    ) {
                        Text("Siguiente", fontSize = 15.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
    fuente?.let { f -> VisorFuente(f, viewModel) { fuente = null } }
}

@Composable
private fun SeccionCaso(titulo: String, icono: ImageVector, fondo: Color, colorTitulo: Color, textos: List<String>, numerada: Boolean, colorNumero: Color) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(fondo).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icono, contentDescription = null, tint = colorTitulo, modifier = Modifier.size(20.dp))
            Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.Black, color = colorTitulo)
        }
        textos.forEachIndexed { i, t ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (numerada) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(colorNumero), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                } else {
                    Box(Modifier.padding(top = 6.dp, start = 8.dp, end = 8.dp).size(8.dp).clip(CircleShape).background(colorNumero))
                }
                Text(t, fontSize = 14.5.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            }
        }
    }
}
