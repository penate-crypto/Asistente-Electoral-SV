package com.example.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.search.engine.ElectoralSearchEngine
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** El asistente solo responde temas electorales: las preguntas de otros temas reciben el aviso de «Ámbito de Consulta». */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FiltroDeTemaTest {

    @Before
    fun setUp() {
        ElectoralKnowledgeBase.init(ApplicationProvider.getApplicationContext<Context>())
    }

    @Test
    fun preguntasDeOtrosTemasSeRechazan() {
        listOf(
            "cual es la capital de francia",
            "que quieres comer hoy",
            "cuanto cuesta un celular",
            "a que hora abre el supermercado",
            "como hago pupusas",
            "se fue la luz en mi casa",
            "como abro una cuenta de ahorro",
            "quien gano el partido de futbol"
        ).forEach { q ->
            assertTrue("Debió rechazarse: $q", ElectoralSearchEngine.search(q).isOffTopic)
        }
    }

    @Test
    fun preguntasElectoralesNoSeRechazan() {
        listOf(
            "el votante olvidó su DUI",
            "llego un bolo a votar",
            "se fue la luz a la hora del exclutinio y no se muestra",
            "hay pleito en el centro de votacion",
            "las embarazadas pasan primero",
            "como apelo",
            "tareas del primer vocal",
            "como nos sentamos en la mesa"
        ).forEach { q ->
            val r = ElectoralSearchEngine.search(q)
            assertFalse("No debió rechazarse: $q", r.isOffTopic)
            assertTrue("Debió encontrar una situación: $q", r.topSituation != null)
        }
    }
}
