package com.example

import android.content.Context
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppFontSize
import com.example.data.database.QueryHistory
import com.example.data.database.QueryHistoryDao
import com.example.data.repository.ElectoralRepository
import com.example.ui.PasoAPasoScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ElectoralViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private class HistorialPaso : QueryHistoryDao {
    private val items = MutableStateFlow<List<QueryHistory>>(emptyList())
    override fun getAllHistoryFlow(): Flow<List<QueryHistory>> = items
    override suspend fun insertHistory(item: QueryHistory) {}
    override suspend fun clearAllHistory() {}
}

/**
 * Paso a paso: debajo de una etapa abierta no debe quedar espacio en blanco.
 * (Antes la fila calculaba su alto con IntrinsicSize y quedaba casi al doble del alto de la tarjeta.)
 * Usa el dibujo real del texto (GraphicsMode NATIVE), como en el teléfono.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
class PasoAPasoSinEspaciosTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun debajoDeLaEtapaAbiertaNoQuedaEspacioEnBlanco() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("paso_a_paso", Context.MODE_PRIVATE).edit().clear().commit()
        val viewModel = ElectoralViewModel(ElectoralRepository(HistorialPaso()))
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.GRANDE) {
                PasoAPasoScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()
        val densidad = context.resources.displayMetrics.density
        // La etapa 1 está abierta; se baja hasta ver la etapa 2.
        composeTestRule.onNodeWithTag("paso_a_paso_screen").performScrollToNode(hasTestTag("paso_etapa_2"))
        composeTestRule.waitForIdle()
        val etapa1 = composeTestRule.onAllNodesWithTag("paso_etapa_1", useUnmergedTree = true).fetchSemanticsNodes().first()
        val etapa2 = composeTestRule.onAllNodesWithTag("paso_etapa_2", useUnmergedTree = true).fetchSemanticsNodes().first()
        val finEtapa1 = etapa1.positionInRoot.y + etapa1.size.height
        val separacionDp = (etapa2.positionInRoot.y - finEtapa1) / densidad
        // 12 dp de margen de la tarjeta + 14 dp entre etapas = 26 dp
        assertTrue("Separación entre etapas de ${separacionDp} dp (debe ser unos 26 dp)", separacionDp in 20f..32f)
    }
}
