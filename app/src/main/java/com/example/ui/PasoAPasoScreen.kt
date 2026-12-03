package com.example.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.search.codigo.ElectoralCodeBank
import com.example.viewmodel.ElectoralViewModel

enum class PasoPasoMode {
    POR_INTEGRANTE,
    JORNADA_GENERAL
}

enum class JrvMemberRole(val title: String, val shortName: String, val icon: ImageVector, val badgeColor: Color) {
    PRESIDENTE("Presidente de JRV", "Presidente", Icons.Default.Gavel, Color(0xFF0D47A1)),
    SECRETARIO("Secretario de JRV", "Secretario", Icons.Default.EditNote, Color(0xFF00695C)),
    VOCAL_1("Primer Vocal", "Vocal 1", Icons.Default.HowToVote, Color(0xFFE65100)),
    VOCAL_2("Segundo Vocal", "Vocal 2", Icons.Default.FactCheck, Color(0xFF6A1B9A)),
    VOCAL_3("Tercer Vocal", "Vocal 3", Icons.Default.Groups, Color(0xFF2E7D32)),
    VIGILANTE("Vigilante de Partido", "Vigilante", Icons.Default.Visibility, Color(0xFFD97706)),
    SUPERVISOR("Supervisor de Centro", "Supervisor", Icons.Default.SupervisorAccount, Color(0xFF4338CA)),
    JEFE_DE_CENTRO("Jefe de Centro de Votación", "Jefe Centro", Icons.Default.Badge, Color(0xFF991B1B))
}

data class ChronoStage(
    val id: String,
    val stageName: String,
    val timeLabel: String,
    val overview: String,
    val items: List<ChronoItem>,
    val legalRef: String,
    val prohibitedOrWarning: String? = null
)

data class ChronoItem(
    val title: String,
    val detail: String,
    val icon: ImageVector = Icons.Default.CheckCircle
)

// =====================================================================================
// PASO A PASO — «Línea del día»
// Tarjeta del cargo con avance, selector «Mi cargo / Toda la jornada» y una línea vertical
// con las etapas: cada etapa se abre para marcar sus tareas, ver el aviso y la base legal.
// Las tareas marcadas se guardan en el teléfono (sirven el día de la elección sin internet).
// =====================================================================================

/** Color de la tarjeta de cada cargo (con contraste suficiente para texto blanco). */
private fun colorCargo(role: JrvMemberRole): Color = when (role) {
    JrvMemberRole.PRESIDENTE -> Color(0xFF0D47A1)
    JrvMemberRole.SECRETARIO -> Color(0xFF00695C)
    JrvMemberRole.VOCAL_1 -> Color(0xFFA33A00)
    JrvMemberRole.VOCAL_2 -> Color(0xFF6A1B9A)
    JrvMemberRole.VOCAL_3 -> Color(0xFF2E6B30)
    JrvMemberRole.VIGILANTE -> Color(0xFF8A4B00)
    JrvMemberRole.SUPERVISOR -> Color(0xFF4338CA)
    JrvMemberRole.JEFE_DE_CENTRO -> Color(0xFF991B1B)
}

/** Frase corta de lo que hace cada cargo (para la lista de cargos). */
private fun fraseCargo(role: JrvMemberRole): String = when (role) {
    JrvMemberRole.PRESIDENTE -> "Dirige la Junta y cuida el orden"
    JrvMemberRole.SECRETARIO -> "Papeletas, sellos y actas"
    JrvMemberRole.VOCAL_1 -> "Padrón de firma y DUI"
    JrvMemberRole.VOCAL_2 -> "Tinta indeleble y control de asistencia"
    JrvMemberRole.VOCAL_3 -> "Anaqueles, depósitos y trato preferente"
    JrvMemberRole.VIGILANTE -> "Fiscaliza por su partido"
    JrvMemberRole.SUPERVISOR -> "Asesora a los vigilantes"
    JrvMemberRole.JEFE_DE_CENTRO -> "Representa al partido en el centro"
}

/** Nombre de la etapa sin el número inicial ni la hora entre paréntesis. */
private fun nombreLimpio(stageName: String): String =
    stageName.replace(Regex("^(Etapa\\s*)?\\d+[.:]\\s*"), "").replace(Regex("\\s*\\([^)]*\\)\\s*$"), "")
        .replace(" (05:00 PM)", "")

/** Hora en formato de El Salvador: «06:00 AM - 07:00 AM» → «6:00 a. m. – 7:00 a. m.». */
private fun horaLegible(t: String): String =
    t.replace(Regex("0?(\\d{1,2}):(\\d\\d)\\s?AM")) { "${it.groupValues[1].toInt()}:${it.groupValues[2]} a. m." }
        .replace(Regex("0?(\\d{1,2}):(\\d\\d)\\s?PM")) { "${it.groupValues[1].toInt()}:${it.groupValues[2]} p. m." }
        .replace(" - ", " – ")

/** Página del Código Electoral donde está el primer artículo citado en la base legal (para abrir el PDF ahí). */
private fun paginaDeBaseLegal(legalRef: String): Int? {
    if (!legalRef.contains("Código Electoral", ignoreCase = true)) return null
    val numero = Regex("\\d+").find(legalRef.substringAfter("Art"))?.value ?: return null
    return ElectoralCodeBank.findByNumber(numero)?.paginaPdf
}

private const val PREFS_PASO = "paso_a_paso"
private const val CLAVE_MARCAS = "tareas_marcadas"

private fun leerMarcas(context: Context): Set<String> =
    context.getSharedPreferences(PREFS_PASO, Context.MODE_PRIVATE).getStringSet(CLAVE_MARCAS, emptySet())?.toSet() ?: emptySet()

private fun guardarMarcas(context: Context, marcas: Set<String>) {
    context.getSharedPreferences(PREFS_PASO, Context.MODE_PRIVATE).edit().putStringSet(CLAVE_MARCAS, marcas).apply()
}

@Composable
private fun coloresPaso(): ColoresPaso {
    val oscuro = esTemaOscuro()
    return if (oscuro) ColoresPaso(
        avisoFondo = Color(0xFF3A2A06), avisoTexto = Color(0xFFFFE1A6), avisoBorde = Color(0xFFB7791F),
        completada = Color(0xFF6EE7A8), gris = Color(0xFF3A5372), jornada = Color(0xFF1B4F66)
    ) else ColoresPaso(
        avisoFondo = Color(0xFFFFF4DB), avisoTexto = Color(0xFF5C3600), avisoBorde = Color(0xFFE0A526),
        completada = Color(0xFF1B6B3A), gris = Color(0xFFB9D9DF), jornada = Color(0xFF0B2D39)
    )
}

private data class ColoresPaso(
    val avisoFondo: Color, val avisoTexto: Color, val avisoBorde: Color,
    val completada: Color, val gris: Color, val jornada: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasoAPasoScreen(
    viewModel: ElectoralViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var modo by rememberSaveable { mutableStateOf(PasoPasoMode.POR_INTEGRANTE) }
    var cargo by rememberSaveable { mutableStateOf(JrvMemberRole.PRESIDENTE) }
    var verCargos by rememberSaveable { mutableStateOf(false) }
    var marcas by remember { mutableStateOf(leerMarcas(context)) }
    val abiertas = remember { mutableStateMapOf<String, Int>() }

    val claveLista = if (modo == PasoPasoMode.POR_INTEGRANTE) cargo.name else "GENERAL"
    val etapas = remember(claveLista) {
        if (modo == PasoPasoMode.POR_INTEGRANTE) getStagesForMember(cargo) else getGeneralJornadaStages()
    }
    fun claveTarea(e: Int, t: Int) = "$claveLista:$e:$t"
    val total = etapas.sumOf { it.items.size }
    val hechas = etapas.withIndex().sumOf { (e, etapa) -> etapa.items.indices.count { claveTarea(e, it) in marcas } }
    // Etapa abierta: la que la persona eligió; si no eligió ninguna, la primera que no está completa.
    val primeraPendiente = etapas.indices.firstOrNull { e -> etapas[e].items.indices.any { claveTarea(e, it) !in marcas } } ?: -1
    val abierta = abiertas[claveLista] ?: primeraPendiente
    val colores = coloresPaso()

    fun alternarTarea(clave: String) {
        marcas = if (clave in marcas) marcas - clave else marcas + clave
        guardarMarcas(context, marcas)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("paso_a_paso_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "tarjeta") {
            TarjetaCargo(
                modo = modo,
                cargo = cargo,
                hechas = hechas,
                total = total,
                colorJornada = colores.jornada,
                onCambiar = { verCargos = true }
            )
        }
        item(key = "selector") {
            SelectorModo(modo = modo, onCambiar = { modo = it })
        }
        itemsIndexed(etapas, key = { i, e -> "$claveLista-${e.id}-$i" }) { i, etapa ->
            val tareasHechas = etapa.items.indices.count { claveTarea(i, it) in marcas }
            FilaEtapa(
                numero = i + 1,
                etapa = etapa,
                esUltima = i == etapas.lastIndex,
                abierta = abierta == i,
                esActual = i == primeraPendiente,
                tareasHechas = tareasHechas,
                estaMarcada = { t -> claveTarea(i, t) in marcas },
                colores = colores,
                onAlternarEtapa = { abiertas[claveLista] = if (abierta == i) -1 else i },
                onMarcar = { t -> alternarTarea(claveTarea(i, t)) },
                onBaseLegal = { pagina -> viewModel.openPdfDirectly("codigo_electoral_decreto_413", pagina) },
                onConsultar = {
                    val q = if (modo == PasoPasoMode.POR_INTEGRANTE) {
                        "¿Qué funciones específicas tiene ${cargo.title} en la fase de ${nombreLimpio(etapa.stageName)} según el Código Electoral de El Salvador?"
                    } else {
                        "¿Cuál es el procedimiento oficial para ${nombreLimpio(etapa.stageName)} de la jornada electoral según el Código Electoral de El Salvador?"
                    }
                    viewModel.onQueryInputChange(q)
                    viewModel.submitQuery(q)
                }
            )
        }
        if (hechas > 0) {
            item(key = "desmarcar") {
                TextButton(
                    onClick = {
                        marcas = marcas.filterNot { it.startsWith("$claveLista:") }.toSet()
                        guardarMarcas(context, marcas)
                        abiertas.remove(claveLista)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("paso_desmarcar_todo")
                ) {
                    Text("Desmarcar todas las tareas", color = colorAcento(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (verCargos) {
        ModalBottomSheet(
            onDismissRequest = { verCargos = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            OcultarBotonesEnVentana()
            HojaCargos(
                actual = cargo,
                onElegir = {
                    cargo = it
                    modo = PasoPasoMode.POR_INTEGRANTE
                    verCargos = false
                },
                onCerrar = { verCargos = false }
            )
        }
    }
}

@Composable
private fun TarjetaCargo(
    modo: PasoPasoMode,
    cargo: JrvMemberRole,
    hechas: Int,
    total: Int,
    colorJornada: Color,
    onCambiar: () -> Unit
) {
    val porCargo = modo == PasoPasoMode.POR_INTEGRANTE
    val fondo = if (porCargo) colorCargo(cargo) else colorJornada
    val progreso = if (total > 0) hechas.toFloat() / total else 0f
    val progresoAnimado by animateFloatAsState(targetValue = progreso, animationSpec = tween(400), label = "avance")
    Surface(
        color = fondo,
        contentColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().testTag("paso_tarjeta_cargo")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (porCargo) cargo.icon else Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (porCargo) "SU CARGO" else "TODA LA JORNADA",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = if (porCargo) cargo.title else "Guía general de la JRV",
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Button(
                    onClick = onCambiar,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = fondo),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.heightIn(min = 44.dp).testTag("paso_cambiar_cargo")
                ) {
                    Text("Cambiar", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$hechas de $total tareas listas", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                    Text("${(progreso * 100).toInt()} %", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(progresoAnimado).fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp)).background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectorModo(modo: PasoPasoMode, onCambiar: (PasoPasoMode) -> Unit) {
    val oscuro = esTemaOscuro()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(PasoPasoMode.POR_INTEGRANTE to "Mi cargo", PasoPasoMode.JORNADA_GENERAL to "Toda la jornada").forEach { (m, texto) ->
            val activo = m == modo
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (activo) (if (oscuro) Color(0xFF24405F) else Color.White) else Color.Transparent)
                    .clickable(role = Role.Tab) { onCambiar(m) }
                    .testTag(if (m == PasoPasoMode.POR_INTEGRANTE) "paso_modo_cargo" else "paso_modo_jornada"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = texto,
                    fontSize = 14.5.sp,
                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilaEtapa(
    numero: Int,
    etapa: ChronoStage,
    esUltima: Boolean,
    abierta: Boolean,
    esActual: Boolean,
    tareasHechas: Int,
    estaMarcada: (Int) -> Boolean,
    colores: ColoresPaso,
    onAlternarEtapa: () -> Unit,
    onMarcar: (Int) -> Unit,
    onBaseLegal: (Int) -> Unit,
    onConsultar: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val acento = colorAcento()
    val total = etapa.items.size
    val completa = total > 0 && tareasHechas == total
    val estado = when {
        completa -> "Completada"
        tareasHechas > 0 -> "En curso · $tareasHechas de $total tareas"
        else -> "Pendiente · $total tareas"
    }
    val colorEstado = when {
        completa -> colores.completada
        tareasHechas > 0 -> acento
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val giro by animateFloatAsState(targetValue = if (abierta) 180f else 0f, label = "flecha")

    // Riel de la línea del día: el punto de la etapa y, debajo, la línea hacia la siguiente.
    // La línea se dibuja con el alto REAL de la fila (sin IntrinsicSize, que calculaba la tarjeta abierta
    // casi al doble de su alto y dejaba un espacio vacío debajo de ella).
    val colorLinea = if (completa) primary else colores.gris
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                if (!esUltima) {
                    val x = 17.dp.toPx()
                    drawLine(
                        color = colorLinea,
                        start = Offset(x, 34.dp.toPx()),
                        end = Offset(x, size.height),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.width(34.dp), contentAlignment = Alignment.TopCenter) {
            NodoEtapa(numero = numero, completa = completa, esActual = esActual, colorGris = colores.gris)
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = if (abierta) BorderStroke(2.dp, primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.weight(1f).padding(bottom = 12.dp).testTag("paso_etapa_$numero")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .clickable(onClick = onAlternarEtapa)
                        .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(horaLegible(etapa.timeLabel), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = acento)
                        Text(nombreLimpio(etapa.stageName), fontSize = 15.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(estado, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = colorEstado)
                    }
                    Icon(
                        Icons.Default.ExpandMore,
                        contentDescription = if (abierta) "Cerrar etapa" else "Abrir etapa",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(giro)
                    )
                }
                AnimatedVisibility(visible = abierta, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        etapa.items.forEachIndexed { t, tarea ->
                            FilaTarea(titulo = tarea.title, detalle = tarea.detail, marcada = estaMarcada(t), onMarcar = { onMarcar(t) })
                        }
                        etapa.prohibitedOrWarning?.let { aviso ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colores.avisoFondo)
                                    .border(1.5.dp, colores.avisoBorde, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = colores.avisoTexto, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Atención", fontSize = 13.sp, fontWeight = FontWeight.Black, color = colores.avisoTexto)
                                    Text(aviso, fontSize = 13.5.sp, lineHeight = 19.sp, color = colores.avisoTexto)
                                }
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val pagina = paginaDeBaseLegal(etapa.legalRef)
                            if (etapa.legalRef.isNotBlank()) {
                                AssistChip(
                                    onClick = { pagina?.let(onBaseLegal) },
                                    enabled = pagina != null,
                                    label = { Text(etapa.legalRef.replace("Código Electoral Art", "Código Electoral, Art"), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = acento,
                                        leadingIconContentColor = acento,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    border = null,
                                    modifier = Modifier.heightIn(min = 40.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = onConsultar,
                                border = BorderStroke(1.5.dp, acento),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = acento),
                                modifier = Modifier.heightIn(min = 40.dp).testTag("paso_consultar_$numero")
                            ) {
                                Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Consultar en el asistente", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NodoEtapa(numero: Int, completa: Boolean, esActual: Boolean, colorGris: Color) {
    val primary = MaterialTheme.colorScheme.primary
    val pulso = rememberInfiniteTransition(label = "pulso")
    val escala by pulso.animateFloat(
        initialValue = 1f, targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "escala"
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
        if (esActual) {
            Box(modifier = Modifier.size(34.dp).scale(escala).clip(CircleShape).background(primary.copy(alpha = 0.22f)))
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    when {
                        completa -> primary
                        esActual -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.background
                    }
                )
                .border(
                    width = if (completa) 0.dp else if (esActual) 3.dp else 2.dp,
                    color = if (esActual) primary else colorGris,
                    shape = CircleShape
                )
                .semantics { contentDescription = if (completa) "Etapa $numero completada" else "Etapa $numero" },
            contentAlignment = Alignment.Center
        ) {
            if (completa) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
            } else {
                Text(
                    "$numero",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = if (esActual) colorAcento() else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FilaTarea(titulo: String, detalle: String, marcada: Boolean, onMarcar: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .toggleable(value = marcada, role = Role.Checkbox, onValueChange = { onMarcar() })
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (marcada) primary else Color.Transparent)
                .border(2.dp, if (marcada) primary else MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (marcada) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                titulo,
                fontSize = 14.5.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold,
                color = if (marcada) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
            Text(detalle, fontSize = 13.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HojaCargos(actual: JrvMemberRole, onElegir: (JrvMemberRole) -> Unit, onCerrar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("¿Cuál es su cargo?", fontSize = 22.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "La guía se ajusta a lo que le toca hacer durante la jornada.",
                    fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onCerrar, modifier = Modifier.testTag("paso_cerrar_cargos")) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar")
            }
        }
        JrvMemberRole.entries.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                fila.forEach { rol ->
                    val activo = rol == actual
                    Surface(
                        onClick = { onElegir(rol) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (activo) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (activo) 2.dp else 1.5.dp, if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).heightIn(min = 116.dp).testTag("paso_cargo_${rol.name}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(colorCargo(rol)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(rol.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Text(rol.title, fontSize = 14.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(fraseCargo(rol), fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (fila.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

// ===================== DATOS DE LAS ETAPAS (sin cambios) =====================

private fun getStagesForMember(role: JrvMemberRole): List<ChronoStage> {
    return when (role) {
        JrvMemberRole.PRESIDENTE -> listOf(
            ChronoStage(
                id = "pres_1",
                stageName = "1. Llegada e Instalación (06:00 AM)",
                timeLabel = "06:00 AM - 07:00 AM",
                overview = "Apertura del paquete electoral, verificación de miembros y acondicionamiento del área de votación.",
                items = listOf(
                    ChronoItem("Presentación", "Presentarse a las 6:00 AM con DUI vigente y credencial oficial del TSE."),
                    ChronoItem("Recepción del Paquete", "Recibir de la JEM el paquete electoral sellado y cotejar su número de JRV."),
                    ChronoItem("Verificación de Quórum", "Constatar la presencia de al menos 3 miembros propietarios; de faltar, llamar suplentes a las 6:15 AM."),
                    ChronoItem("Revisión de Urnas", "Mostrar a los vigilantes que las urnas plásticas están vacías y cerrarlas con los sellos."),
                    ChronoItem("Firma del Acta de Instalación", "Firmar junto a los integrantes y vigilantes presentes el Acta de Instalación.")
                ),
                legalRef = "Código Electoral Arts. 100, 190, 191, 192",
                prohibitedOrWarning = "No puede iniciar la votación antes de las 7:00 AM ni con menos de 3 miembros acreditados."
            ),
            ChronoStage(
                id = "pres_2",
                stageName = "2. Apertura y Conducción de la Votación (07:00 AM)",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Anuncio en voz alta del inicio de votación, orden en la mesa y resolución de incidencias.",
                items = listOf(
                    ChronoItem("Voto de Miembros y Vigilantes", "A las 7:00 AM convocar a miembros y vigilantes para votar primero y retener temporalmente sus DUI."),
                    ChronoItem("Anuncio de Apertura", "Declarar formalmente en voz alta abierta la votación para los ciudadanos en fila."),
                    ChronoItem("Verificación de Elector", "Constatar que el elector figure en el padrón y que su DUI coincida."),
                    ChronoItem("Mantenimiento del Orden", "Requerir auxilio inmediato de la PNC en caso de desórdenes, armas o propaganda.")
                ),
                legalRef = "Código Electoral Arts. 195, 196, 290",
                prohibitedOrWarning = "Prohibido admitir votantes sin DUI vigente o personas que ya tengan el dedo entintado."
            ),
            ChronoStage(
                id = "pres_3",
                stageName = "3. Cierre y Escrutinio Preliminar (05:00 PM)",
                timeLabel = "05:00 PM en adelante",
                overview = "Cierre de la mesa, conteo voto por voto, calificación y firma del acta oficial.",
                items = listOf(
                    ChronoItem("Cierre a las 5:00 PM", "Declarar cerrada la votación. Solo votan quienes ya estaban en la fila de la JRV."),
                    ChronoItem("Inutilización de Sobrantes", "Presenciar que el Secretario cuente e inutilice las papeletas sobrantes."),
                    ChronoItem("Conteo Voto por Voto", "Abrir la urna, extraer las papeletas y cantar en voz alta la calificación de cada voto."),
                    ChronoItem("Firma y Transmisión", "Firmar el Acta de Escrutinio, entregar copias a vigilantes y entregar el original al transmisor del TSE.")
                ),
                legalRef = "Código Electoral Arts. 198, 200, 205, 209, 211",
                prohibitedOrWarning = "La firma del acta de escrutinio es obligatoria e inexcusable para todos los miembros (Art. 114)."
            )
        )
        JrvMemberRole.SECRETARIO -> listOf(
            ChronoStage(
                id = "sec_1",
                stageName = "1. Conteo y Preparación de Papeletas (06:00 AM)",
                timeLabel = "06:00 AM - 07:00 AM",
                overview = "Revisión cuantitativa de paquetes, conteo de papeletas y firma previa en el reverso.",
                items = listOf(
                    ChronoItem("Inventario de Paquete", "Verificar cantidad exacta de papeletas recibidas y correlativos numéricos."),
                    ChronoItem("Firma y Sellado", "Firmar y estampar el sello oficial de la JRV en el reverso de cada papeleta."),
                    ChronoItem("Redacción del Acta de Instalación", "Llenar con letra clara el Acta de Instalación y recabar firmas.")
                ),
                legalRef = "Código Electoral Arts. 186, 192",
                prohibitedOrWarning = "No entregar ninguna papeleta sin que antes haya sido firmada y sellada por el Secretario."
            ),
            ChronoStage(
                id = "sec_2",
                stageName = "2. Entrega de Papeletas al Votante (07:00 AM)",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Retiro de la esquina desprendible y entrega formal de la papeleta doblada al ciudadano.",
                items = listOf(
                    ChronoItem("Mostrar Reverso", "Mostrar al elector y vigilantes que la papeleta tiene la firma y el sello de la mesa."),
                    ChronoItem("Desprender Esquina", "Retirar la esquina perforada con el número correlativo y depositarla en la bolsa especial."),
                    ChronoItem("Entrega al Votante", "Entregar la papeleta al ciudadano indicándole que pase solo al anaquel secreto.")
                ),
                legalRef = "Código Electoral Arts. 186 inc. 3°, 196 inc. 2°",
                prohibitedOrWarning = "Nunca entregar la papeleta con la esquina correlativa pegada."
            ),
            ChronoStage(
                id = "sec_3",
                stageName = "3. Llenado del Acta de Escrutinio Preliminar",
                timeLabel = "05:00 PM en adelante",
                overview = "Inutilización de sobrantes, registro de votos y entrega de copias oficiales.",
                items = listOf(
                    ChronoItem("Inutilizar Papeletas Sobrantes", "Contar sobrantes, consignar número en el acta y rasgarlas o cruzarlas."),
                    ChronoItem("Llenado de Formulario", "Anotar votos válidos por partido/coalición, nulos, abstenciones e impugnados."),
                    ChronoItem("Copias a Vigilantes", "Llenar y sellar las copias en papel carbón/autocopiante para cada vigilante acreditado.")
                ),
                legalRef = "Código Electoral Arts. 200, 209, 211",
                prohibitedOrWarning = "La omisión de entregar copias selladas a vigilantes es sancionada legalmente (Art. 235)."
            )
        )
        JrvMemberRole.VOCAL_1 -> listOf(
            ChronoStage(
                id = "voc1_1",
                stageName = "1. Padrón de Búsqueda y Acondicionamiento (06:00 AM)",
                timeLabel = "06:00 AM - 07:00 AM",
                overview = "Colocación visible del padrón de consulta externa y organización del padrón de firmas.",
                items = listOf(
                    ChronoItem("Fijación del Padrón", "Pegar un ejemplar del padrón en un muro visible cercano a la mesa."),
                    ChronoItem("Preparación de Tinta", "Verificar el frasco de tinta indeleble y su almohadilla o aplicador.")
                ),
                legalRef = "Código Electoral Arts. 193, 197",
                prohibitedOrWarning = "El padrón debe colocarse donde no obstruya el paso ni sea dañado por la intemperie."
            ),
            ChronoStage(
                id = "voc1_2",
                stageName = "2. Padrón de Firmas y Tinta Indeleble (07:00 AM)",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Recolección de firma/huella del ciudadano tras votar y aplicación de tinta indeleble.",
                items = listOf(
                    ChronoItem("Firma o Huella", "Ubicar la casilla del elector en el padrón de firmas y solicitar su firma o huella dactilar."),
                    ChronoItem("Aplicación de Tinta", "Manchar la cutícula del dedo pulgar derecho (o lugar visible) con tinta indeleble."),
                    ChronoItem("Devolución del DUI", "Devolver el Documento de Identidad al elector tras constatar el entintado.")
                ),
                legalRef = "Código Electoral Art. 197 inc. final",
                prohibitedOrWarning = "No devolver el DUI antes de que el elector haya firmado y recibido la tinta indeleble."
            ),
            ChronoStage(
                id = "voc1_3",
                stageName = "3. Cuadre del Padrón en el Escrutinio (05:00 PM)",
                timeLabel = "05:00 PM en adelante",
                overview = "Conteo exacto de firmas y huellas para cuadrar con las papeletas extraídas de la urna.",
                items = listOf(
                    ChronoItem("Conteo de Firmas", "Sumar el total de ciudadanos que efectivamente firmaron en el padrón."),
                    ChronoItem("Cotejo con Urna", "Cotejar que el total de firmas coincida con el total de votos dentro de la urna.")
                ),
                legalRef = "Código Electoral Arts. 200, 202 lit. k",
                prohibitedOrWarning = "Cualquier sobrante o faltante debe consignarse detalladamente en el acta."
            )
        )
        JrvMemberRole.VOCAL_2 -> listOf(
            ChronoStage(
                id = "voc2_1",
                stageName = "1. Búsqueda Rápida y Verificación de Electores",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Revisión rápida en el padrón alfabético para agilizar la fila de votantes.",
                items = listOf(
                    ChronoItem("Búsqueda en Padrón", "Buscar el número de correlativo del votante en el padrón de búsqueda."),
                    ChronoItem("Constatación de Vigencia", "Confirmar que los datos del DUI coincidan con el padrón electoral.")
                ),
                legalRef = "Código Electoral Art. 196",
                prohibitedOrWarning = "Si el DUI no coincide o está vencido/alterado, avisar al Presidente para resolución."
            ),
            ChronoStage(
                id = "voc2_2",
                stageName = "2. Apoyo en Escrutinio y Clasificación de Papeletas",
                timeLabel = "05:00 PM en adelante",
                overview = "Separación ordenada de votos por partido, nulos, válidos y abstenciones.",
                items = listOf(
                    ChronoItem("Pilas de Votos", "Colocar las papeletas en montones según la bandera o candidatura calificada."),
                    ChronoItem("Reconteo de Seguridad", "Recontar en grupos de 10 papeletas para verificar la exactitud de los totales.")
                ),
                legalRef = "Código Electoral Arts. 200, 205",
                prohibitedOrWarning = "Manipular las papeletas siempre a la vista de todos los vigilantes presentes."
            )
        )
        JrvMemberRole.VOCAL_3 -> listOf(
            ChronoStage(
                id = "voc3_1",
                stageName = "1. Custodia de Anaqueles y Voto Accesible",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Resguardo de la privacidad del voto y asistencia prioritaria a grupos vulnerables.",
                items = listOf(
                    ChronoItem("Privacidad del Anaquel", "Verificar que nadie observe ni tome fotografías a la papeleta dentro del anaquel."),
                    ChronoItem("Voto Preferente", "Facilitar acceso prioritario a adultos mayores, embarazadas y personas con discapacidad."),
                    ChronoItem("Crayones", "Constatar permanentemente que los crayones no se hayan agotado o roto en los anaqueles.")
                ),
                legalRef = "Código Electoral Arts. 194, 197",
                prohibitedOrWarning = "Prohibido el ingreso de acompañantes al anaquel salvo casos de asistencia a discapacidad severa."
            ),
            ChronoStage(
                id = "voc3_2",
                stageName = "2. Empaque y Sellado de Paquetes Finales",
                timeLabel = "Finalización de la jornada",
                overview = "Organización de sobres y custodia física del paquete electoral para entrega a la JEM.",
                items = listOf(
                    ChronoItem("Empaque de Sobres", "Introducir papeletas válidas, nulas, sobrantes e impugnadas en sus bolsas rotuladas."),
                    ChronoItem("Sellado de Caja", "Cerrar la caja del paquete con la cinta de seguridad adhesiva oficial."),
                    ChronoItem("Entrega a la JEM", "Acompañar al Presidente y Secretario a la entrega del paquete a la JEM y firmar recibo.")
                ),
                legalRef = "Código Electoral Art. 210",
                prohibitedOrWarning = "Nunca abandonar el paquete electoral desatendido en ningún momento."
            )
        )
        JrvMemberRole.VIGILANTE -> listOf(
            ChronoStage(
                id = "vig_1",
                stageName = "1. Acreditación e Instalación (06:00 AM)",
                timeLabel = "06:00 AM - 07:00 AM",
                overview = "Presentación de credencial sellada y fiscalización del armado de urnas y conteo inicial.",
                items = listOf(
                    ChronoItem("Acreditación ante JRV", "Presentar credencial emitida por el partido o TSE junto a su DUI."),
                    ChronoItem("Vigilancia de Urnas", "Comprobar visualmente que las urnas estén completamente vacías antes de sellarlas."),
                    ChronoItem("Firma de Instalación", "Firmar el Acta de Instalación de la mesa (o manifestar inconformidad si hubiere anomalía).")
                ),
                legalRef = "Código Electoral Arts. 123, 128, 192",
                prohibitedOrWarning = "Prohibido tocar físicamente papeletas o urnas (Art. 129)."
            ),
            ChronoStage(
                id = "vig_2",
                stageName = "2. Fiscalización de la Votación (07:00 AM)",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Observar la verificación de identidad en padrón y reportar anomalías a su supervisor o jefe de centro.",
                items = listOf(
                    ChronoItem("Emisión del Voto", "Votar en la mesa donde está acreditado a las 7:00 AM reteniendo temporalmente su DUI."),
                    ChronoItem("Fiscalización de Votantes", "Exigir que todo elector presente su DUI original y no tenga el dedo manchado."),
                    ChronoItem("Derecho a Voz", "Intervenir con respeto ante irregularidades sin interrumpir las funciones de la mesa.")
                ),
                legalRef = "Código Electoral Arts. 127, 128, 195",
                prohibitedOrWarning = "Prohibido hacer propaganda política o portar distintivos partidarios dentro del centro (Arts. 175, 177)."
            ),
            ChronoStage(
                id = "vig_3",
                stageName = "3. Escrutinio, Impugnaciones y Copia del Acta",
                timeLabel = "05:00 PM en adelante",
                overview = "Fiscalización voto por voto, derecho a solicitar impugnaciones y recepción obligatoria de copia sellada.",
                items = listOf(
                    ChronoItem("Vigilancia del Conteo", "Presenciar la apertura de urna y la calificación de cada papeleta en voz alta."),
                    ChronoItem("Impugnación Fundada", "Solicitar la impugnación de votos dudosos para resolución en escrutinio final."),
                    ChronoItem("Recepción de Copia Sellada", "Exigir y recibir copia certificada, firmada y sellada del Acta de Escrutinio Preliminar.")
                ),
                legalRef = "Código Electoral Arts. 200, 206, 209, 211",
                prohibitedOrWarning = "La negativa de la JRV a entregar copia del acta es delito sancionable por ley (Art. 235)."
            )
        )
        JrvMemberRole.SUPERVISOR -> listOf(
            ChronoStage(
                id = "sup_1",
                stageName = "1. Coordinación e Instalación de Mesas (06:00 AM)",
                timeLabel = "06:00 AM - 07:00 AM",
                overview = "Supervisión de hasta 20 JRV asignadas, verificación de llegada de vigilantes y provisión de insumos.",
                items = listOf(
                    ChronoItem("Acreditación", "Portar credencial de Supervisor emitida por el partido político contendiente."),
                    ChronoItem("Pase de Lista de Vigilantes", "Verificar que cada mesa asignada cuente con su vigilante propietario o suplente."),
                    ChronoItem("Sustituciones Oportunas", "Coordinar con la JEM la incorporación de vigilantes suplentes ante ausencias.")
                ),
                legalRef = "Código Electoral Arts. 125, 127",
                prohibitedOrWarning = "No puede integrar una JRV como miembro de mesa; su rol es fiscalizador."
            ),
            ChronoStage(
                id = "sup_2",
                stageName = "2. Emisión del Voto y Asesoría Legal",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Voto en la 2ª JRV del centro y asesoría legal continua a los vigilantes de mesa.",
                items = listOf(
                    ChronoItem("Voto en 2ª JRV", "Votar en la 2ª JRV del centro de votación si el centro tiene más de 20 mesas."),
                    ChronoItem("Asistencia Legal", "Asesorar a los vigilantes ante discrepancias en padrón o calificación de votos."),
                    ChronoItem("Coordinación con Jefe de Centro", "Reportar anomalías graves al Jefe de Centro y Fiscal Electoral.")
                ),
                legalRef = "Código Electoral Arts. 125, 195 inc. 2°",
                prohibitedOrWarning = "Prohibido interferir físicamente en el desarrollo de las votaciones."
            ),
            ChronoStage(
                id = "sup_3",
                stageName = "3. Recopilación de Copias de Actas de Escrutinio",
                timeLabel = "05:00 PM en adelante",
                overview = "Consolidar las copias de actas de las 20 JRV asignadas y entregarlas al Jefe de Centro.",
                items = listOf(
                    ChronoItem("Monitoreo de Escrutinio", "Supervisar que el conteo en todas las mesas a su cargo transcurra con normalidad."),
                    ChronoItem("Recolección de Actas", "Recibir de los vigilantes las copias originales selladas de las actas de escrutinio."),
                    ChronoItem("Entrega al Jefe de Centro", "Entregar el paquete de actas consolidadas al centro de cómputo partidario.")
                ),
                legalRef = "Código Electoral Arts. 125, 211",
                prohibitedOrWarning = "Asegurar que todas las copias cuenten con las firmas y sellos oficiales legibles."
            )
        )
        JrvMemberRole.JEFE_DE_CENTRO -> listOf(
            ChronoStage(
                id = "jefe_1",
                stageName = "1. Apertura del Centro de Votación y Logística (05:30 AM)",
                timeLabel = "05:30 AM - 07:00 AM",
                overview = "Máxima representación del partido en el centro escolar o sede de votación.",
                items = listOf(
                    ChronoItem("Presentación", "Acreditarse ante el Delegado de la JEM y la PNC con su credencial oficial."),
                    ChronoItem("Despliegue de Vigilancia", "Verificar la correcta distribución de supervisores y vigilantes en todas las mesas."),
                    ChronoItem("Colaboración en Instalación", "Colaborar con las autoridades electorales para facilitar la instalación ordenada.")
                ),
                legalRef = "Código Electoral Arts. 125, 127, 192",
                prohibitedOrWarning = "No puede realizar actividades proselitistas dentro del centro de votación."
            ),
            ChronoStage(
                id = "jefe_2",
                stageName = "2. Emisión del Voto y Representación Institucional",
                timeLabel = "07:00 AM - 05:00 PM",
                overview = "Voto en la 1ª JRV del centro e interlocución directa con Fiscalía, JEM y PNC.",
                items = listOf(
                    ChronoItem("Voto en 1ª JRV", "Votar en la primera Junta Receptora de Votos del centro donde está acreditado."),
                    ChronoItem("Interlocución con Autoridades", "Gestionar con la JEM y la Fiscalía Electoral cualquier incidencia grave o delito."),
                    ChronoItem("Resolución de Conflictos", "Apoyar la solución pacífica de discrepancias entre vigilantes y miembros de JRV.")
                ),
                legalRef = "Código Electoral Arts. 125, 195 inc. 2°, 252",
                prohibitedOrWarning = "Cualquier denuncia formal debe acompañarse de prueba documental o testimonial pertinente."
            ),
            ChronoStage(
                id = "jefe_3",
                stageName = "3. Transmisión de Resultados y Consolidación",
                timeLabel = "05:00 PM en adelante",
                overview = "Presenciar la transmisión de actas al TSE y custodiar el archivo partidario de actas.",
                items = listOf(
                    ChronoItem("Presenciar Transmisión", "Presenciar el escaneo y transmisión de actas por el operador del TSE (Art. 210 inc. 6°)."),
                    ChronoItem("Consolidación General", "Recibir las copias de actas de todos los supervisores del centro."),
                    ChronoItem("Custodia de Salida", "Acompañar el retiro y custodia policial de los paquetes electorales hacia la JEM.")
                ),
                legalRef = "Código Electoral Arts. 210, 211, 212",
                prohibitedOrWarning = "Verificar que ningún paquete electoral salga del centro sin custodia de la PNC."
            )
        )
    }
}

private fun getGeneralJornadaStages(): List<ChronoStage> {
    return listOf(
        ChronoStage(
            id = "gen_1",
            stageName = "Etapa 1: Llegada y Recepción de Paquetes (06:00 AM)",
            timeLabel = "06:00 AM - 06:15 AM",
            overview = "Reunión de integrantes acreditados, presentación de credenciales y recepción de materiales de la JEM.",
            items = listOf(
                ChronoItem("Presentación", "Llegada puntual a las 6:00 AM con DUI vigente y credencial oficial del TSE."),
                ChronoItem("Recepción de Material", "Recibir el paquete electoral sellado y comprobar que coincida con el número de JRV."),
                ChronoItem("Acreditación de Vigilantes", "Revisar credenciales de los vigilantes de partidos políticos presentes.")
            ),
            legalRef = "Código Electoral Arts. 100, 189, 190"
        ),
        ChronoStage(
            id = "gen_2",
            stageName = "Etapa 2: Instalación de Mesa y Armado de Urnas (06:15 - 07:00 AM)",
            timeLabel = "06:15 AM - 07:00 AM",
            overview = "Conteo y firma de papeletas por el Secretario, vaciado y sellado de urnas, y firma del Acta de Instalación.",
            items = listOf(
                ChronoItem("Conteo de Papeletas", "El Secretario cuenta y firma en el reverso las papeletas oficiales."),
                ChronoItem("Cierre de Urnas", "Verificar que las urnas estén vacías y colocar los sellos adhesivos de seguridad."),
                ChronoItem("Pegado de Padrón", "Pegar un ejemplar del padrón de electores en un lugar exterior visible."),
                ChronoItem("Acta de Instalación", "Llenar y firmar el Acta de Instalación por miembros de JRV y vigilantes.")
            ),
            legalRef = "Código Electoral Arts. 186, 192, 193, 194"
        ),
        ChronoStage(
            id = "gen_3",
            stageName = "Etapa 3: Apertura y Voto de Autoridades de Mesa (07:00 AM)",
            timeLabel = "07:00 AM",
            overview = "Inicio formal del sufragio. Votación de integrantes de mesa, vigilantes y apertura al público.",
            items = listOf(
                ChronoItem("Voto de JRV y Vigilantes", "Votan en primer lugar los integrantes de la mesa y vigilantes acreditados."),
                ChronoItem("Retención de DUI", "El Presidente retiene los DUI de los miembros de mesa hasta el cierre."),
                ChronoItem("Anuncio de Apertura", "El Presidente anuncia en voz alta el inicio de la votación ciudadana.")
            ),
            legalRef = "Código Electoral Art. 195"
        ),
        ChronoStage(
            id = "gen_4",
            stageName = "Etapa 4: Recepción Continua de Votos Ciudadanos (07:00 AM - 05:00 PM)",
            timeLabel = "07:00 AM - 05:00 PM",
            overview = "Flujo ininterrumpido de votación: verificación, papeleta sellada, voto secreto, firma y entintado.",
            items = listOf(
                ChronoItem("Identificación", "El elector presenta su DUI original vigente; se constata en el padrón de búsqueda."),
                ChronoItem("Papeleta y Desprendible", "El Secretario retira la esquina correlativa y entrega la papeleta sellada."),
                ChronoItem("Voto Secreto", "El ciudadano vota a solas en el anaquel y deposita la papeleta doblada en la urna."),
                ChronoItem("Firma y Tinta", "El ciudadano firma en el padrón de firmas, se mancha el pulgar con tinta indeleble y se le devuelve el DUI.")
            ),
            legalRef = "Código Electoral Arts. 196, 197"
        ),
        ChronoStage(
            id = "gen_5",
            stageName = "Etapa 5: Cierre de Votación (05:00 PM) e Inutilización de Sobrantes",
            timeLabel = "05:00 PM",
            overview = "Cierre formal de la votación ciudadana y conteo/inutilización inmediata de papeletas no utilizadas.",
            items = listOf(
                ChronoItem("Cierre de Puertas", "A las 5:00 PM se declara cerrada la votación. Solo votan electores ya formados en la fila."),
                ChronoItem("Voto de PNC y FAES", "Los agentes destacados votan en la última JRV del centro según Art. 195."),
                ChronoItem("Inutilización de Sobrantes", "Se cuentan y anulan las papeletas sobrantes antes de abrir la urna.")
            ),
            legalRef = "Código Electoral Arts. 195 inc. 3°, 198, 200 lit. a"
        ),
        ChronoStage(
            id = "gen_6",
            stageName = "Etapa 6: Escrutinio Preliminar Voto por Voto",
            timeLabel = "05:15 PM en adelante",
            overview = "Apertura de la urna, conteo público y calificación de votos válidos, nulos e impugnados.",
            items = listOf(
                ChronoItem("Apertura de Urna", "Abrir la urna y verificar que el total de papeletas cuadre con las firmas del padrón."),
                ChronoItem("Calificación en Voz Alta", "El Presidente muestra cada papeleta y canta el voto por partido/candidato."),
                ChronoItem("Clasificación de Votos", "Separación en montones: Votos Válidos, Votos Nulos y Votos Impugnados.")
            ),
            legalRef = "Código Electoral Arts. 200, 205, 206, 207"
        ),
        ChronoStage(
            id = "gen_7",
            stageName = "Etapa 7: Llenado de Actas, Copias a Vigilantes y Transmisión",
            timeLabel = "Conclusión del conteo",
            overview = "Redacción del Acta Oficial de Escrutinio, entrega de copias selladas y transmisión de resultados.",
            items = listOf(
                ChronoItem("Llenado del Acta", "Consignar resultados numéricos y firmar/sellar por todos los miembros."),
                ChronoItem("Entrega a Vigilantes", "Entregar obligatoriamente copia sellada y firmada a cada vigilante acreditado."),
                ChronoItem("Transmisión al TSE", "Entregar el acta original al técnico transmisor del TSE en presencia de Fiscales y Jefes de Centro.")
            ),
            legalRef = "Código Electoral Arts. 209, 210 inc. 6°, 211"
        ),
        ChronoStage(
            id = "gen_8",
            stageName = "Etapa 8: Empaque, Devolución y Custodia Policial",
            timeLabel = "Final de la jornada",
            overview = "Empaque de todo el material en la caja oficial, entrega a la JEM y custodia armada de la PNC.",
            items = listOf(
                ChronoItem("Empaque en Bolsas", "Guardar papeletas en sobres rotulados y sellar la caja con cinta de seguridad."),
                ChronoItem("Entrega a la JEM", "Entregar personalmente el paquete a la JEM y firmar el acta de entrega y recepción."),
                ChronoItem("Custodia de PNC", "La Policía Nacional Civil acompaña el traslado seguro de los paquetes.")
            ),
            legalRef = "Código Electoral Arts. 210, 212, 290"
        )
    )
}
