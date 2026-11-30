package com.example

import android.content.Context
import android.net.ConnectivityManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthSessionManager
import com.example.data.LegalConsentManager
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Abre la app real SIN internet y recorre las pantallas principales. Si algo lanza una excepción, la prueba falla. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w360dp-h780dp-xhdpi")
class AppSinInternetTest {

    companion object {
        init {
            // Cualquier intento de conexión HTTP fallará de inmediato (como un teléfono sin datos ni wifi).
            System.setProperty("http.proxyHost", "127.0.0.1"); System.setProperty("http.proxyPort", "9")
            System.setProperty("https.proxyHost", "127.0.0.1"); System.setProperty("https.proxyPort", "9")
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            LegalConsentManager.setConsentAccepted(ctx, true)
            AuthSessionManager.authenticate(ctx, "123456789", "clave123", rememberUser = true)
            val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            shadowOf(cm).setActiveNetworkInfo(null)
            shadowOf(cm).setDefaultNetworkActive(false)
        }
    }

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun foto(n: String) = rule.onRoot().captureRoboImage("build/capturas_offline/$n.png")
    private fun esperar(ms: Long = 1500) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle() }

    @Test
    fun recorreLaAppSinInternet() {
        esperar(6000) // pantalla de bienvenida
        rule.waitUntil(30_000) { rule.onAllNodesWithTag("nav_item_simulador").fetchSemanticsNodes().isNotEmpty() }
        foto("01_inicio")
        for ((tag, n) in listOf("nav_item_simulador" to "02_test", "nav_item_paso_a_paso" to "03_paso", "nav_item_videoteca" to "04_videoteca", "nav_item_biblioteca" to "05_biblioteca")) {
            rule.onNodeWithTag(tag).performClick(); esperar(); foto(n)
        }
        rule.onNodeWithTag("fab_asistente_urnita").performClick(); esperar(); foto("06_asistente")
        rule.onNodeWithTag("query_input_field").performTextInput("el votante olvidó su DUI")
        rule.onNodeWithTag("send_button").performClick(); esperar(3000); foto("07_respuesta")
        rule.onNodeWithTag("query_input_field").performTextInput("articulo 196 del codigo electoral")
        rule.onNodeWithTag("send_button").performClick(); esperar(3000); foto("08_articulo")
        rule.onNodeWithTag("microphone_button").performClick(); esperar(3000); foto("09_microfono")
        rule.onNodeWithTag("btn_cerrar_asistente").performClick(); esperar(); foto("10_cerrar")
        rule.onNodeWithTag("menu_button").performClick(); esperar()
        rule.onNodeWithText("Ajustes").performClick(); esperar(); foto("11_ajustes")
    }
}
