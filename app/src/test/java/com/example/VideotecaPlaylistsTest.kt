package com.example

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppFontSize
import com.example.ui.VideotecaScreen
import com.example.ui.playlistsVideoteca
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Prompt 30: la Videoteca muestra solo el título y 3 miniaturas que abren listas de YouTube directamente. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VideotecaPlaylistsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun hayTresMiniaturasDistintasConEnlaceDePlaylistDeYoutube() {
        assertEquals(3, playlistsVideoteca.size)
        assertEquals(3, playlistsVideoteca.map { it.miniaturaRes }.distinct().size)
        assertEquals(3, playlistsVideoteca.map { it.enlaceUrl }.distinct().size)

        playlistsVideoteca.forEach { playlist ->
            assertFalse(
                "Quedó un marcador sin reemplazar en ${playlist.id}",
                playlist.enlaceUrl.contains("ENLACE_PLAYLIST_")
            )
            assertTrue(
                "El enlace debe iniciar con https:// (${playlist.enlaceUrl})",
                playlist.enlaceUrl.startsWith("https://")
            )
            assertTrue(
                "El enlace debe ser una lista de YouTube (${playlist.enlaceUrl})",
                playlist.enlaceUrl.contains("youtube.com/playlist?list=")
            )
        }
    }

    @Test
    fun muestraTituloYTresMiniaturasSinContenidoAnterior() {
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                VideotecaScreen()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Capacitaciones Electorales").assertIsDisplayed()

        playlistsVideoteca.forEach { playlist ->
            composeTestRule
                .onNodeWithTag("videoteca_screen")
                .performScrollToNode(hasTestTag("videoteca_playlist_${playlist.id}"))
            composeTestRule
                .onNodeWithTag("videoteca_playlist_${playlist.id}")
                .assertIsDisplayed()
        }

        // No quedan grupos, videos sueltos ni el aviso previo
        composeTestRule.onNodeWithText("Sesión Introductoria").assertDoesNotExist()
        composeTestRule.onNodeWithText("Capacitación con Urnita").assertDoesNotExist()
        composeTestRule.onNodeWithText("La JRV y sus funciones").assertDoesNotExist()
        composeTestRule.onNodeWithText("Saldrás de la app").assertDoesNotExist()
    }

    @Test
    fun alTocarCadaMiniaturaAbreSuEnlaceDirectamenteSinAviso() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val shadowApp = shadowOf(application)

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                VideotecaScreen()
            }
        }
        composeTestRule.waitForIdle()

        playlistsVideoteca.forEach { playlist ->
            composeTestRule
                .onNodeWithTag("videoteca_screen")
                .performScrollToNode(hasTestTag("videoteca_playlist_${playlist.id}"))
            composeTestRule
                .onNodeWithTag("videoteca_playlist_${playlist.id}")
                .performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithText("Saldrás de la app").assertDoesNotExist()

            val startedIntent = shadowApp.nextStartedActivity
            assertNotNull("Debe abrir un Intent para la playlist ${playlist.id}", startedIntent)
            assertEquals(Intent.ACTION_VIEW, startedIntent.action)
            assertEquals(playlist.enlaceUrl, startedIntent.dataString)
        }
    }
}
