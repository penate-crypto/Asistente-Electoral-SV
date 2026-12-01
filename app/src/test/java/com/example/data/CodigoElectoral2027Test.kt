package com.example.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.search.codigo.ElectoralCodeBank
import com.example.data.search.codigo.ElectoralCodeSearch
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.Normalizer

/**
 * Código Electoral Actualizado 2027 (122 páginas): el buscador de artículos, las fuentes del asistente,
 * el buscador del libro y el test deben llevar a la página donde está cada artículo en el PDF nuevo.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CodigoElectoral2027Test {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ElectoralKnowledgeBase.init(context)
        BookInternalSearchEngine.init(context)
    }

    private fun sinTildes(s: String) =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace("\\p{Mn}+".toRegex(), "").lowercase()

    @Test
    fun elPdfNuevoEstaEnLaBibliotecaYSeUsaEnElBanco() {
        val doc = ElectoralLibraryData.documents.first { it.id == "codigo_electoral_decreto_413" }
        val nombre = doc.assetPath!!.substringAfterLast("/")
        val libros = context.assets.list("libros")!!.toList()
        assertTrue("Falta el PDF $nombre en assets/libros", libros.any { sinTildes(it) == sinTildes(nombre) })
        val art = ElectoralCodeBank.findByNumber("190")!!
        assertEquals(sinTildes(doc.assetPath!!), sinTildes(art.ubicacionPdf))
    }

    @Test
    fun bancoDelCodigoTieneLasPaginasDelPdf2027() {
        assertEquals(297, ElectoralCodeBank.all().size)
        val esperadas = mapOf("31" to 13, "100" to 41, "113" to 44, "190" to 72, "195" to 73, "196" to 74,
            "197" to 75, "198" to 76, "200" to 76, "207" to 80, "209" to 81, "242" to 94, "284" to 107, "290" to 108)
        esperadas.forEach { (n, pagina) ->
            assertEquals("Página del Art. $n", pagina, ElectoralCodeBank.findByNumber(n)!!.paginaPdf)
        }
        // Artículos derogados por la reforma de 2027 (PARLACEN, segunda elección)
        listOf("11", "106", "154", "155", "156", "157", "158", "223").forEach { n ->
            assertTrue("El Art. $n debe estar derogado", ElectoralCodeBank.findByNumber(n)!!.derogado)
        }
        // Texto reformado: el registro suspende inscripciones 90 días antes (antes 180)
        assertTrue(ElectoralCodeBank.findByNumber("20")!!.textoLiteral.contains("NOVENTA DÍAS"))
    }

    @Test
    fun buscarArticuloLlevaALaPaginaNueva() {
        val r = ElectoralCodeSearch.search("código electoral artículo 200")
        assertNotNull(r)
        assertEquals("200", r!!.articles[0].numero)
        assertEquals(76, r.articles[0].paginaPdf)
    }

    @Test
    fun todasLasFuentesDelAsistenteAbrenLaPaginaDelArticulo() {
        var revisadas = 0
        ElectoralKnowledgeBase.getAll().forEach { s ->
            s.respuesta.fuentesDocumentales.filter { it.pdfDocId == "codigo_electoral_decreto_413" }.forEach { f ->
                val numero = Regex("\\d+(?:-[A-Z])?").find(f.seccion ?: "")?.value
                assertNotNull("${s.id}: fuente sin artículo", numero)
                val art = ElectoralCodeBank.findByNumber(numero!!)
                assertNotNull("${s.id}: el Art. $numero no existe", art)
                assertEquals("${s.id}: página del Art. $numero", art!!.paginaPdf, f.pagina)
                revisadas++
            }
        }
        assertTrue("Debe revisar las fuentes del Código ($revisadas)", revisadas > 300)
    }

    @Test
    fun buscadorDelLibroLlevaALaPaginaNueva() {
        val doc = ElectoralLibraryData.documents.first { it.id == "codigo_electoral_decreto_413" }
        val r = BookInternalSearchEngine.searchDocument(
            documentId = doc.id, documentTitle = doc.title, query = "art 190", assetPath = doc.assetPath, context = context
        )
        assertTrue(r.isNotEmpty())
        assertEquals("Art. 190", r.first().articleRef)
        assertEquals(72, r.first().pageNumber)
    }

    @Test
    fun respuestasYaNoMencionanElParlacenComoEleccionVigente() {
        val esc002 = ElectoralKnowledgeBase.findById("ESC-002")!!
        assertFalse(esc002.respuesta.procedimiento.joinToString(" ").contains("PARLACEN"))
        val reg001 = ElectoralKnowledgeBase.findById("REG-001")!!
        assertTrue(reg001.respuesta.procedimiento.joinToString(" ").contains("90 días"))
    }
}
