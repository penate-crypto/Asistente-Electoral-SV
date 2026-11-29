package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PdfDocument
import com.example.data.VistaBiblioteca
import com.example.viewmodel.ElectoralViewModel
import java.text.Normalizer

// Color de portada, nombre corto y número de páginas de cada PDF (medidos de los archivos reales de assets/libros).
private val coloresPortada = mapOf(
    "codigo_electoral_decreto_413" to Color(0xFF0A6E7A),
    "constitucion_republica_1983" to Color(0xFF1D4E89),
    "instructivo_jrv_tse" to Color(0xFF00707A),
    "ley_de_partidos_politicos" to Color(0xFF5B2C83),
    "codigo_penal_delitos_electorales" to Color(0xFF8E1F2F),
    "ley_acceso_informacion_publica" to Color(0xFF2F5D1E),
    "ley_sufragio_extranjero_542" to Color(0xFF8A4B08),
    "ley_reestructuracion_municipal_763" to Color(0xFF3B4A8C),
    "disposiciones_candidaturas_no_partidarias" to Color(0xFF6B3E1F),
    "reglamento_observacion_electoral" to Color(0xFF14566B),
    "acuerdo_legislativo_reforma_electoral" to Color(0xFF4A2F6B),
    "ciclo_electoral_salvadoreno" to Color(0xFF0E5A52)
)
private val nombresCortos = mapOf(
    "codigo_electoral_decreto_413" to "Código Electoral",
    "constitucion_republica_1983" to "Constitución",
    "instructivo_jrv_tse" to "Instructivo JRV",
    "ley_de_partidos_politicos" to "Ley de Partidos",
    "codigo_penal_delitos_electorales" to "Código Penal",
    "ley_acceso_informacion_publica" to "Acceso a la Información",
    "ley_sufragio_extranjero_542" to "Sufragio en el Extranjero",
    "ley_reestructuracion_municipal_763" to "Reestructuración Municipal",
    "disposiciones_candidaturas_no_partidarias" to "Candidaturas no partidarias",
    "reglamento_observacion_electoral" to "Observación Electoral",
    "acuerdo_legislativo_reforma_electoral" to "Segunda Elección",
    "ciclo_electoral_salvadoreno" to "Ciclo Electoral"
)
private val paginasPdf = mapOf(
    "codigo_electoral_decreto_413" to 105,
    "constitucion_republica_1983" to 62,
    "instructivo_jrv_tse" to 61,
    "ley_de_partidos_politicos" to 41,
    "codigo_penal_delitos_electorales" to 131,
    "ley_acceso_informacion_publica" to 41,
    "ley_sufragio_extranjero_542" to 12,
    "ley_reestructuracion_municipal_763" to 19,
    "disposiciones_candidaturas_no_partidarias" to 8,
    "reglamento_observacion_electoral" to 12,
    "acuerdo_legislativo_reforma_electoral" to 6,
    "ciclo_electoral_salvadoreno" to 1
)

private fun colorPortada(doc: PdfDocument): Color = coloresPortada[doc.id] ?: Color(0xFF0A6E7A)
private fun nombreCorto(doc: PdfDocument): String = nombresCortos[doc.id] ?: doc.title
private fun textoPaginas(doc: PdfDocument): String? = paginasPdf[doc.id]?.let { if (it == 1) "1 página" else "$it páginas" }

private fun normalizar(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace("\\p{Mn}+".toRegex(), "").lowercase().trim()

@Composable
private fun EncabezadoBiblioteca(subtitulo: String, modifier: Modifier = Modifier, contador: String? = null) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Biblioteca", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitulo, fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (contador != null) {
            Text(
                text = contador,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun EtiquetaCategoria(texto: String) {
    Text(
        text = texto,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun BotonesDocumento(doc: PdfDocument, onAbrir: (PdfDocument) -> Unit, onBuscar: (PdfDocument) -> Unit, vertical: Boolean) {
    val acento = colorAcento()
    val abrir: @Composable (Modifier) -> Unit = { m ->
        Button(
            onClick = { onAbrir(doc) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = m.height(48.dp).testTag("btn_open_pdf_${doc.id}")
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Abrir PDF", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
    val buscar: @Composable (Modifier) -> Unit = { m ->
        OutlinedButton(
            onClick = { onBuscar(doc) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, acento),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = acento),
            modifier = m.height(48.dp).testTag("btn_search_in_book_${doc.id}")
        ) {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Buscar en el libro", fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
    if (vertical) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            abrir(Modifier.fillMaxWidth())
            buscar(Modifier.fillMaxWidth())
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            abrir(Modifier.weight(1f))
            buscar(Modifier.weight(1f))
        }
    }
}

@Composable
private fun TarjetaDocumento(doc: PdfDocument, onAbrir: (PdfDocument) -> Unit, onBuscar: (PdfDocument) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().testTag("doc_item_${doc.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier
                        .size(width = 48.dp, height = 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorPortada(doc)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Text("PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(doc.title, fontSize = 15.5.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    val meta = listOfNotNull(doc.authority.takeIf { it.isNotBlank() }, textoPaginas(doc)).joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Text(meta, fontSize = 12.5.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                    EtiquetaCategoria(doc.category)
                }
            }
            BotonesDocumento(doc, onAbrir, onBuscar, vertical = false)
        }
    }
}

/** Vista LISTA: encabezado, buscador de documentos, filtros por categoría y tarjetas. */
@Composable
fun BibliotecaLista(
    docs: List<PdfDocument>,
    onAbrir: (PdfDocument) -> Unit,
    onBuscar: (PdfDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    var filtro by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf<String?>(null) }
    val categorias = remember(docs) { docs.map { it.category }.distinct() }
    val visibles = remember(docs, filtro, categoria) {
        val f = normalizar(filtro)
        docs.filter { (categoria == null || it.category == categoria) && (f.isEmpty() || normalizar(it.title).contains(f)) }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("biblioteca_lista"),
        // abajo deja espacio para que la burbuja de Urnita no tape los botones de la última tarjeta
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { EncabezadoBiblioteca("Elige el documento que quieres abrir o en el que quieres buscar.") }
        item {
            OutlinedTextField(
                value = filtro,
                onValueChange = { filtro = it },
                placeholder = { Text("Buscar documento…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("biblioteca_filtro")
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { ChipCategoria("Todos", categoria == null) { categoria = null } }
                items(categorias) { c -> ChipCategoria(c, categoria == c) { categoria = c } }
            }
        }
        if (visibles.isEmpty()) {
            item {
                Text(
                    text = "No hay documentos con ese nombre.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
        items(visibles, key = { it.id }) { doc -> TarjetaDocumento(doc, onAbrir, onBuscar) }
    }
}

@Composable
private fun ChipCategoria(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = seleccionada,
        onClick = onClick,
        label = { Text(texto, fontSize = 13.sp, fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium) },
        shape = RoundedCornerShape(18.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/**
 * Vista CARRUSEL: un libro grande a la vez. Se desliza de lado y es circular:
 * después del último libro vuelve el primero (y antes del primero está el último).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BibliotecaCarrusel(
    docs: List<PdfDocument>,
    onAbrir: (PdfDocument) -> Unit,
    onBuscar: (PdfDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    if (docs.isEmpty()) return
    val n = docs.size
    // Muchas páginas virtuales y se empieza en medio: en la práctica nunca se llega al borde.
    val totalPaginas = n * 2000
    val pagerState = rememberPagerState(initialPage = n * 1000, pageCount = { totalPaginas })
    val actual = pagerState.currentPage % n

    Column(modifier = modifier.fillMaxSize().padding(top = 16.dp).testTag("biblioteca_carrusel")) {
        EncabezadoBiblioteca(
            subtitulo = "Desliza para ver cada libro",
            contador = "${actual + 1} / $n",
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 36.dp),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { pagina ->
            TarjetaCarrusel(
                doc = docs[pagina % n],
                onAbrir = onAbrir,
                onBuscar = onBuscar,
                modifier = Modifier.fillMaxSize().padding(vertical = 6.dp)
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(n) { i ->
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (i == actual) 22.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (i == actual) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        // espacio para la burbuja de Urnita
        Spacer(modifier = Modifier.height(76.dp))
    }
}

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

/** Tarjeta de Ajustes: elegir cómo se muestra la Biblioteca (Lista o Carrusel). */
@Composable
fun TarjetaVistaBiblioteca(viewModel: ElectoralViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val vista by viewModel.vistaBiblioteca.collectAsState()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth().testTag("section_vista_biblioteca")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text("Vista de la Biblioteca", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text("Cómo se muestran los libros", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpcionVista(
                    titulo = "Lista",
                    descripcion = "Todos los libros uno debajo del otro, con buscador y filtros",
                    icono = { Icon(Icons.Default.ViewList, contentDescription = null, modifier = Modifier.size(36.dp)) },
                    seleccionada = vista == VistaBiblioteca.LISTA,
                    onClick = { viewModel.updateVistaBiblioteca(context, VistaBiblioteca.LISTA) },
                    modifier = Modifier.weight(1f).testTag("btn_vista_lista")
                )
                OpcionVista(
                    titulo = "Carrusel",
                    descripcion = "Un libro grande a la vez; desliza de lado sin fin",
                    icono = { Icon(Icons.Default.ViewCarousel, contentDescription = null, modifier = Modifier.size(36.dp)) },
                    seleccionada = vista == VistaBiblioteca.CARRUSEL,
                    onClick = { viewModel.updateVistaBiblioteca(context, VistaBiblioteca.CARRUSEL) },
                    modifier = Modifier.weight(1f).testTag("btn_vista_carrusel")
                )
            }
        }
    }
}

@Composable
private fun OpcionVista(
    titulo: String,
    descripcion: String,
    icono: @Composable () -> Unit,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo = if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val texto = if (seleccionada) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = fondo,
        contentColor = texto,
        border = BorderStroke(1.5.dp, if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            icono()
            Text(titulo, fontSize = 14.5.sp, fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.SemiBold, color = texto)
            Text(descripcion, fontSize = 12.sp, lineHeight = 16.sp, color = texto.copy(alpha = 0.85f))
        }
    }
}

/** Pestaña Videoteca: por ahora solo «Próximamente». */
@Composable
fun VideotecaScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp)
            .testTag("videoteca_screen")
    ) {
        Text("Videoteca", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        Text("Videos de capacitación electoral.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = colorAcento(), modifier = Modifier.size(52.dp))
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("Próximamente", fontSize = 26.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Aquí encontrarás videos de capacitación para cada cargo de la JRV.",
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 280.dp)
            )
        }
    }
}
