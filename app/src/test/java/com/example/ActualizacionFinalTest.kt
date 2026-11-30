package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppFontSize
import com.example.data.ExamBankData
import com.example.data.database.QueryHistory
import com.example.data.database.QueryHistoryDao
import com.example.data.repository.ElectoralRepository
import com.example.data.search.codigo.ElectoralCodeBank
import com.example.data.search.codigo.ElectoralConstitutionBank
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import com.example.ui.CASOS_FRECUENTES_IDS
import com.example.ui.PasoAPasoScreen
import com.example.ui.SimulacionScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ElectoralViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class HistorialVacio : QueryHistoryDao {
    private val items = MutableStateFlow<List<QueryHistory>>(emptyList())
    override fun getAllHistoryFlow(): Flow<List<QueryHistory>> = items
    override suspend fun insertHistory(item: QueryHistory) { items.value = listOf(item) + items.value }
    override suspend fun clearAllHistory() { items.value = emptyList() }
}

/** Prompt 21 «Actualización final»: banco de 125 preguntas, Test (Examen, Modo estudio, Casos) y Paso a paso. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ActualizacionFinalTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var viewModel: ElectoralViewModel

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ElectoralKnowledgeBase.init(context)
        viewModel = ElectoralViewModel(ElectoralRepository(HistorialVacio()))
    }

    // ---------------- Banco de preguntas ----------------

    @Test
    fun bancoTiene125PreguntasValidasYSinLeiv() {
        val todas = ExamBankData.all125Questions
        assertEquals(125, todas.size)
        assertEquals("Los ids deben ser únicos", 125, todas.map { it.id }.toSet().size)
        todas.forEach { q ->
            assertEquals("${q.id} debe tener 4 opciones", 4, q.options.size)
            assertTrue("${q.id}: respuesta correcta fuera de rango", q.correctOptionIndex in q.options.indices)
            val texto = listOf(q.category, q.questionText, q.explanation, q.normativeReference, q.sourceDocument, q.sourceDocumentId).joinToString(" ")
            assertFalse("${q.id} menciona la LEIV", texto.contains("LEIV", ignoreCase = true) || texto.contains("ley_genero", ignoreCase = true))
        }
    }

    @Test
    fun verFuenteAbreLaPaginaDelArticuloCitado() {
        ExamBankData.all125Questions.forEach { q ->
            val numero = Regex("\\d+").find(q.sourceArticle)?.value
            when (q.sourceDocumentId) {
                "codigo_electoral_decreto_413" -> {
                    val art = ElectoralCodeBank.findByNumber(numero!!)
                    assertNotNull("${q.id}: el Art. $numero no existe en el Código Electoral", art)
                    assertEquals("${q.id}: página del Art. $numero", art!!.paginaPdf, q.sourcePage)
                }
                "constitucion_republica_1983" -> {
                    val art = ElectoralConstitutionBank.findByNumber(numero!!)
                    assertNotNull("${q.id}: el Art. $numero no existe en la Constitución", art)
                    assertEquals("${q.id}: página del Art. $numero", art!!.paginaPdf, q.sourcePage)
                }
                "instructivo_jrv_tse" -> assertTrue("${q.id}: página del instructivo", (q.sourcePage ?: 0) in 1..61)
                else -> throw AssertionError("${q.id}: documento inesperado ${q.sourceDocumentId}")
            }
        }
    }

    @Test
    fun losTreintaCasosExistenEnElBancoDeConocimiento() {
        assertEquals(30, CASOS_FRECUENTES_IDS.size)
        CASOS_FRECUENTES_IDS.forEach { id ->
            val s = ElectoralKnowledgeBase.findById(id)
            assertNotNull("Falta la situación $id", s)
            assertTrue("$id sin «qué hacer»", s!!.respuesta.procedimiento.isNotEmpty())
        }
    }

    // ---------------- Pestaña Test ----------------

    private fun mostrarTest() {
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                SimulacionScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun examenSeAbreEnPantallaLimpiaYAvanzaPreguntaPorPregunta() {
        mostrarTest()
        composeTestRule.onNodeWithTag("test_boton_examen").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("examen_pantalla_limpia").assertIsDisplayed()
        composeTestRule.onNodeWithTag("examen_contador").assertTextContains("Pregunta 1 de 25")
        composeTestRule.onNodeWithTag("examen_siguiente").assertIsNotEnabled()

        // La X pregunta antes de salir; «Seguir respondiendo» vuelve al examen.
        composeTestRule.onNodeWithTag("examen_x").performClick()
        composeTestRule.onNodeWithText("¿Salir del examen?").assertIsDisplayed()
        composeTestRule.onNodeWithTag("examen_seguir").performClick()
        composeTestRule.onNodeWithTag("examen_contador").assertTextContains("Pregunta 1 de 25")

        // Responde las 25 preguntas una por una.
        repeat(25) { i ->
            composeTestRule.onNodeWithTag("examen_contador").assertTextContains("Pregunta ${i + 1} de 25")
            composeTestRule.onNodeWithTag("examen_opcion_0").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("examen_siguiente").assertIsEnabled().performClick()
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithTag("examen_resultado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Resultado del examen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("examen_otra_vez").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun modoEstudioMuestraLas125PreguntasYBusca() {
        mostrarTest()
        composeTestRule.onNodeWithTag("test_boton_estudio").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("modo_estudio").assertIsDisplayed()
        composeTestRule.onNodeWithText("125 preguntas con su respuesta").assertIsDisplayed()
        composeTestRule.onNodeWithText("125 preguntas").assertIsDisplayed()
        composeTestRule.onNodeWithTag("estudio_buscar").performTextInput("pulgar")
        composeTestRule.waitForIdle()
        assertTrue(
            "La búsqueda «pulgar» debe encontrar la pregunta nueva de la tinta",
            composeTestRule.onAllNodesWithText("dedo pulgar de la mano derecha", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun casosYSolucionesMuestraLos30CasosYSuSolucion() {
        context.getSharedPreferences("test_electoral", Context.MODE_PRIVATE).edit().clear().commit()
        mostrarTest()
        composeTestRule.onNodeWithTag("test_boton_casos").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("casos_lista").assertIsDisplayed()
        composeTestRule.onNodeWithTag("casos_repasados").assertTextContains("0 de 30")
        composeTestRule.onNodeWithTag("casos_lista").performScrollToNode(hasTestTag("caso_DUI-001"))
        composeTestRule.onNodeWithTag("caso_DUI-001").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("caso_detalle").assertIsDisplayed()
        composeTestRule.onNodeWithText("Qué hacer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Caso 6 de 30").assertIsDisplayed()
        composeTestRule.onNodeWithTag("caso_siguiente").performClick()
        composeTestRule.onNodeWithText("Caso 7 de 30").assertIsDisplayed()
        composeTestRule.onNodeWithTag("caso_volver").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("casos_repasados").assertTextContains("2 de 30")
    }

    // ---------------- Paso a paso ----------------

    @Test
    fun pasoAPasoCambiaDeCargoYMarcaTareas() {
        context.getSharedPreferences("paso_a_paso", Context.MODE_PRIVATE).edit().clear().commit()
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                PasoAPasoScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("paso_tarjeta_cargo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Presidente de JRV").assertIsDisplayed()
        composeTestRule.onNodeWithText("0 de 13 tareas listas").assertIsDisplayed()

        // La primera etapa está abierta: marcar una tarea suma al avance.
        composeTestRule.onNodeWithText("Presentación").performClick()
        composeTestRule.onNodeWithText("1 de 13 tareas listas").assertIsDisplayed()

        // Cambiar de cargo con la hoja de cargos.
        composeTestRule.onNodeWithTag("paso_cambiar_cargo").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("¿Cuál es su cargo?").assertIsDisplayed()
        composeTestRule.onNodeWithTag("paso_cargo_SECRETARIO").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Secretario de JRV").assertIsDisplayed()
        composeTestRule.onNodeWithText("0 de 9 tareas listas").assertIsDisplayed()

        // Toda la jornada: guía general.
        composeTestRule.onNodeWithTag("paso_modo_jornada").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Guía general de la JRV").assertIsDisplayed()
    }
}
