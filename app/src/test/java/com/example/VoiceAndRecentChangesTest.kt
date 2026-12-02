package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppFontSize
import com.example.data.database.QueryHistory
import com.example.data.database.QueryHistoryDao
import com.example.data.repository.ElectoralRepository
import com.example.data.search.engine.ElectoralSearchEngine
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import com.example.ui.EstadoVozSinConexion
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ElectoralUiState
import com.example.viewmodel.ElectoralViewModel
import com.example.viewmodel.VoiceConversationState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.json.JSONObject
import org.junit.After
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

private class FakeQueryHistoryDao : QueryHistoryDao {
    private val items = MutableStateFlow<List<QueryHistory>>(emptyList())

    override fun getAllHistoryFlow(): Flow<List<QueryHistory>> = items

    override suspend fun insertHistory(item: QueryHistory) {
        items.value = listOf(item) + items.value
    }

    override suspend fun clearAllHistory() {
        items.value = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceAndRecentChangesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var context: Context

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        ElectoralKnowledgeBase.init(context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun viewModelVoicePartialResultsStatusAndExactDelivery() = runTest(testDispatcher) {
        val viewModel = ElectoralViewModel(ElectoralRepository(FakeQueryHistoryDao()))

        viewModel.startVoiceListening()
        assertEquals(VoiceConversationState.LISTENING, viewModel.voiceState.value)
        assertTrue(viewModel.isVoiceTurn.value)
        assertEquals(com.example.viewmodel.MENSAJE_GRABANDO, viewModel.voiceStatusMessage.value)

        // Resultados parciales mientras habla: se reflejan en el campo de consulta
        viewModel.onVoicePartialText("el votante olvidó su DUI")
        assertEquals("el votante olvidó su DUI", viewModel.queryInput.value)
        assertEquals(com.example.viewmodel.MENSAJE_GRABANDO, viewModel.voiceStatusMessage.value)

        // Mensaje de reintento cuando el primer motor no entiende
        val retryMsg = "No te entendí bien. Repite tu consulta, por favor…"
        viewModel.setVoiceStatusMessage(retryMsg)
        assertEquals(retryMsg, viewModel.voiceStatusMessage.value)

        // Entrega exacta de la consulta hablada
        val spokenQuery = "el votante olvidó su DUI"
        viewModel.onQueryInputChange("")
        viewModel.onVoiceQueryReceived(spokenQuery)
        assertEquals(VoiceConversationState.PROCESSING, viewModel.voiceState.value)

        val deadline = System.currentTimeMillis() + 5000L
        while (viewModel.uiState.value is ElectoralUiState.Loading && System.currentTimeMillis() < deadline) {
            advanceUntilIdle()
            Thread.sleep(25)
        }
        advanceUntilIdle()

        val uiState = viewModel.uiState.value
        assertTrue("Debe resolver la consulta por voz con éxito (estado actual: $uiState)", uiState is ElectoralUiState.Success)
        val success = uiState as ElectoralUiState.Success
        assertEquals("Debe conservar exactamente la frase dicha", spokenQuery, success.question)
        assertTrue(success.answer.isNotBlank())

        // Error cuando no se escucha voz
        val silenceMsg = "No escuché nada. Toca el micrófono y habla cerca del teléfono."
        viewModel.onVoiceError(silenceMsg)
        assertEquals(VoiceConversationState.ERROR, viewModel.voiceState.value)
        assertFalse(viewModel.isVoiceTurn.value)
        assertEquals(silenceMsg, viewModel.voiceStatusMessage.value)
    }

    @Test
    fun prompt17VoiceQueriesMatchExpectedElectoralSituations() {
        val duiResult = ElectoralSearchEngine.search("el votante olvidó su DUI")
        assertFalse(duiResult.isOffTopic)
        assertNotNull(duiResult.topSituation)
        assertEquals("DUI-001", duiResult.topSituation!!.id)

        val propagandaQuery = "una señora llegó a votar con la camiseta de un partido político, qué hago"
        val propResult = ElectoralSearchEngine.search(propagandaQuery)
        assertFalse("La consulta de propaganda electoral no debe rechazarse", propResult.isOffTopic)
        assertNotNull("Debe encontrar una situación para propaganda en centro de votación", propResult.topSituation)
    }

    @Test
    fun knowledgeBaseV23AndInstructivoJrv2027IndexAreIntact() {
        val all = ElectoralKnowledgeBase.getAll()
        assertEquals(169, all.size)
        assertNotNull("Debe existir ESC-028 en v2.3", ElectoralKnowledgeBase.findById("ESC-028"))
        assertNotNull("Debe existir VIG-017 en v2.3", ElectoralKnowledgeBase.findById("VIG-017"))

        val indexJson = context.assets.open("libros_indice_completo.json").bufferedReader().use { it.readText() }
        val root = JSONObject(indexJson)
        val jrvKey = root.keys().asSequence().firstOrNull { it.equals("instructivo-JRV.pdf", ignoreCase = true) }
        assertNotNull("Debe existir instructivo-JRV.pdf en libros_indice_completo.json", jrvKey)
        val jrvObj = root.getJSONObject(jrvKey!!)
        assertEquals(61, jrvObj.getInt("totalPages"))
        assertEquals(41, jrvObj.getJSONArray("articles").length())
    }

    @Test
    fun estadoVozSinConexionRendersStatusMessage() {
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                EstadoVozSinConexion()
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithText("español sin conexión", substring = true, ignoreCase = true)
            .assertIsDisplayed()
    }

    @Test
    fun themeAppliesGlobalFontScalingAcrossAllThreeSizes() {
        var smallScale = 0f
        var mediumScale = 0f
        var largeScale = 0f

        composeTestRule.setContent {
            MyApplicationTheme(appFontSize = AppFontSize.PEQUENO) {
                smallScale = LocalDensity.current.fontScale
            }
            MyApplicationTheme(appFontSize = AppFontSize.MEDIANO) {
                mediumScale = LocalDensity.current.fontScale
            }
            MyApplicationTheme(appFontSize = AppFontSize.GRANDE) {
                largeScale = LocalDensity.current.fontScale
            }
        }
        composeTestRule.waitForIdle()

        assertTrue("Pequeño debe ser menor que Mediano", smallScale < mediumScale)
        assertTrue("Grande debe ser mayor que Mediano", largeScale > mediumScale)
        assertEquals(
            AppFontSize.PEQUENO.scaleFactor / AppFontSize.MEDIANO.scaleFactor,
            smallScale / mediumScale,
            0.001f
        )
        assertEquals(
            AppFontSize.GRANDE.scaleFactor / AppFontSize.MEDIANO.scaleFactor,
            largeScale / mediumScale,
            0.001f
        )
    }

    @Test
    fun manifestDeclaresRecordAudioPermission() {
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertTrue(
            "AndroidManifest debe declarar RECORD_AUDIO",
            Manifest.permission.RECORD_AUDIO in permissions
        )
    }
}
