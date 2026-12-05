package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppFontSize
import com.example.data.AppSettingsManager
import com.example.data.VistaBiblioteca
import com.example.data.database.QueryHistory
import com.example.data.database.QueryHistoryDao
import com.example.data.repository.ElectoralRepository
import com.example.ui.BibliotecaScreen
import com.example.ui.TarjetaVistaBiblioteca
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ElectoralViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class HistorialBiblioteca : QueryHistoryDao {
    private val items = MutableStateFlow<List<QueryHistory>>(emptyList())
    override fun getAllHistoryFlow(): Flow<List<QueryHistory>> = items
    override suspend fun insertHistory(item: QueryHistory) { items.value = listOf(item) + items.value }
    override suspend fun clearAllHistory() { items.value = emptyList() }
}

/** Prompt 27: la Biblioteca se muestra en CARRUSEL por defecto; la Lista se elige en Ajustes. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BibliotecaCarruselPredeterminadoTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var viewModel: ElectoralViewModel

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        viewModel = ElectoralViewModel(ElectoralRepository(HistorialBiblioteca()))
    }

    @Test
    fun sinAjusteGuardadoLaVistaEsCarrusel() {
        assertEquals(VistaBiblioteca.CARRUSEL, viewModel.vistaBiblioteca.value)
        assertEquals(VistaBiblioteca.CARRUSEL, AppSettingsManager.getVistaBiblioteca(context))
        viewModel.initSettings(context)
        assertEquals(VistaBiblioteca.CARRUSEL, viewModel.vistaBiblioteca.value)
    }

    @Test
    fun laListaGuardadaEnVersionesAnterioresYaNoSeUsa() {
        // Antes la vista predeterminada era Lista y se guardaba en «vista_biblioteca»
        context.getSharedPreferences("asistente_electoral_settings_prefs", Context.MODE_PRIVATE)
            .edit().putString("vista_biblioteca", "LISTA").commit()
        assertEquals(VistaBiblioteca.CARRUSEL, AppSettingsManager.getVistaBiblioteca(context))
    }

    @Test
    fun laBibliotecaAbreEnCarrusel() {
        viewModel.initSettings(context)
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                BibliotecaScreen(viewModel = viewModel)
            }
        }
        composeTestRule.onNodeWithTag("biblioteca_carrusel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("biblioteca_lista").assertDoesNotExist()
    }

    @Test
    fun enAjustesSePuedeCambiarALista() {
        viewModel.initSettings(context)
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                TarjetaVistaBiblioteca(viewModel = viewModel)
            }
        }
        composeTestRule.onNodeWithTag("btn_vista_lista").performClick()
        composeTestRule.waitForIdle()
        assertEquals(VistaBiblioteca.LISTA, viewModel.vistaBiblioteca.value)
        assertEquals(VistaBiblioteca.LISTA, AppSettingsManager.getVistaBiblioteca(context))

        // Al abrir la app otra vez, se respeta la elección
        val otraVez = ElectoralViewModel(ElectoralRepository(HistorialBiblioteca()))
        otraVez.initSettings(context)
        assertEquals(VistaBiblioteca.LISTA, otraVez.vistaBiblioteca.value)

        composeTestRule.onNodeWithTag("btn_vista_carrusel").performClick()
        composeTestRule.waitForIdle()
        assertEquals(VistaBiblioteca.CARRUSEL, AppSettingsManager.getVistaBiblioteca(context))
    }
}
