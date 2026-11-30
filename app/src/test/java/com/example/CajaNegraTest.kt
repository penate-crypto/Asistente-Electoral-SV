package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthSessionManager
import com.example.data.LegalConsentManager
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w360dp-h780dp-xhdpi")
class CajaNegraTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test
    fun guardaElErrorYLoMuestraAlAbrir() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        LegalConsentManager.setConsentAccepted(ctx, true)
        AuthSessionManager.authenticate(ctx, "123456789", "clave123", rememberUser = true)
        // Simula un cierre inesperado (sin pasar el error al manejador del sistema de pruebas).
        Thread.setDefaultUncaughtExceptionHandler { _: Thread, _: Throwable -> }
        RegistroDeErrores.instalar(ctx)
        Thread.getDefaultUncaughtExceptionHandler()!!.uncaughtException(Thread.currentThread(), IllegalStateException("prueba de caja negra"))
        val informe = RegistroDeErrores.leer(ctx)
        assertTrue(informe != null && informe.contains("prueba de caja negra"))
        ActivityScenario.launch(MainActivity::class.java).use {
            rule.waitForIdle()
            rule.onNodeWithText("La app se cerró por un error").assertIsDisplayed()
            rule.onRoot().captureRoboImage("build/capturas_offline/12_caja_negra.png")
            rule.onNodeWithText("Cerrar").performClick()
        }
        assertTrue(RegistroDeErrores.leer(ctx) == null)
    }
}
