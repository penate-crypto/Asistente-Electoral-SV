package com.example.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ElectoralLibraryData
import com.example.data.PdfDocument
import com.example.data.PdfRendererManager
import com.example.viewmodel.ElectoralScreen
import com.example.viewmodel.ElectoralViewModel
import java.text.Normalizer

private fun normalizePdfMatch(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .lowercase()

@Composable
fun BibliotecaScreen(
    viewModel: ElectoralViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val directDoc by viewModel.activePdfReaderDoc.collectAsState()
    val directPage by viewModel.activePdfReaderPage.collectAsState()
    var viewingDocument by remember { mutableStateOf<PdfDocument?>(null) }
    var searchingDocument by remember { mutableStateOf<PdfDocument?>(null) }
    var readerInitialPage by remember { mutableStateOf(0) }

    LaunchedEffect(directDoc, directPage) {
        if (directDoc != null) {
            viewingDocument = directDoc
            readerInitialPage = directPage
        }
    }

    val vista by viewModel.vistaBiblioteca.collectAsState()
    LaunchedEffect(viewingDocument, searchingDocument) {
        viewModel.setPdfAbierto(viewingDocument != null || searchingDocument != null)
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.setPdfAbierto(false) }
    }

    // Discover any additional PDFs in assets
    val discoveredPdfs = remember(context) {
        PdfRendererManager.discoverAssetPdfs(context)
    }

    // Dynamic document list: all 12 official library documents matched with discovered PDF asset paths
    val allDocuments = remember(discoveredPdfs) {
        val baseDocs = ElectoralLibraryData.documents.map { defaultDoc ->
            val matchPath = discoveredPdfs.firstOrNull { discovered ->
                val lowerDisc = normalizePdfMatch(discovered)
                when (defaultDoc.id) {
                    "codigo_electoral_decreto_413" -> lowerDisc.contains("codigo") && lowerDisc.contains("electoral")
                    "constitucion_republica_1983" -> lowerDisc.contains("constitucion")
                    "instructivo_jrv_tse" -> lowerDisc.contains("instructivo") && lowerDisc.contains("jrv")
                    "ley_de_partidos_politicos" -> lowerDisc.contains("partidos")
                    "ley_acceso_informacion_publica" -> lowerDisc.contains("acceso") || lowerDisc.contains("informacion")
                    "ley_sufragio_extranjero_542" -> lowerDisc.contains("extranjero") || lowerDisc.contains("sufragio")
                    "ley_reestructuracion_municipal_763" -> lowerDisc.contains("reestructuracion") || lowerDisc.contains("municipal")
                    "codigo_penal_delitos_electorales" -> lowerDisc.contains("penal")
                    "acuerdo_legislativo_reforma_electoral" -> lowerDisc.contains("acuerdo") || lowerDisc.contains("reforma") || lowerDisc.contains("segunda")
                    "ciclo_electoral_salvadoreno" -> lowerDisc.contains("ciclo")
                    "disposiciones_candidaturas_no_partidarias" -> lowerDisc.contains("no-partidaria") || lowerDisc.contains("candidaturas")
                    "reglamento_observacion_electoral" -> lowerDisc.contains("observacion")
                    else -> false
                }
            } ?: defaultDoc.assetPath
            defaultDoc.copy(assetPath = matchPath)
        }.toMutableList()

        // If extra user-added PDFs exist that are not among the 9 defaults, add them dynamically
        for (pdfPath in discoveredPdfs) {
            val isAlreadyHandled = baseDocs.any { it.assetPath.equals(pdfPath, ignoreCase = true) }
            if (!isAlreadyHandled) {
                val fileName = pdfPath.substringAfterLast("/")
                val lowerPath = normalizePdfMatch(pdfPath)
                val isElectoralCode = lowerPath.contains("codigo") && lowerPath.contains("electoral")
                if (!isElectoralCode) {
                    baseDocs.add(
                        PdfDocument(
                            id = "doc_${pdfPath.hashCode()}",
                            title = fileName.removeSuffix(".pdf").replace("-", " ").replace("_", " "),
                            category = "Documentos y Manuales",
                            summary = "Documento oficial disponible en PDF para consulta y estudio electoral.",
                            authority = "Tribunal Supremo Electoral • República de El Salvador",
                            releaseDate = "Oficial",
                            assetPath = pdfPath,
                            pages = emptyList()
                        )
                    )
                }
            }
        }
        baseDocs.distinctBy { it.id }
    }

    // 1. If searching within a specific document, open internal search view
    if (searchingDocument != null) {
        BookInternalSearchScreen(
            document = searchingDocument!!,
            onClose = { searchingDocument = null },
            onOpenPage = { page ->
                viewingDocument = searchingDocument
                readerInitialPage = (page - 1).coerceAtLeast(0)
                searchingDocument = null
            },
            onConsultAi = { queryText ->
                viewModel.startDocumentSpecificQuery(searchingDocument!!.id, searchingDocument!!.title)
                viewModel.onQueryInputChange(queryText)
                viewModel.submitQuery(queryText)
                searchingDocument = null
            },
            modifier = modifier
        )
        return
    }

    // 2. If viewing document, open absolute full-screen PDF reader
    if (viewingDocument != null) {
        PdfReaderScreen(
            document = viewingDocument!!,
            initialPageIndex = readerInitialPage,
            onClose = {
                viewingDocument = null
                readerInitialPage = 0
                viewModel.closeDirectPdfReader()
            },
            viewModel = viewModel,
            modifier = modifier
        )
        return
    }

    val abrirDocumento: (PdfDocument) -> Unit = { doc ->
        viewingDocument = doc
        readerInitialPage = 0
    }
    val buscarEnDocumento: (PdfDocument) -> Unit = { doc -> searchingDocument = doc }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (vista) {
            com.example.data.VistaBiblioteca.LISTA -> BibliotecaLista(allDocuments, abrirDocumento, buscarEnDocumento)
            com.example.data.VistaBiblioteca.CARRUSEL -> BibliotecaCarrusel(allDocuments, abrirDocumento, buscarEnDocumento)
        }
    }
}
