package com.example

import android.content.ComponentName
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.AppFontSize
import com.example.data.database.QueryHistory
import com.example.data.database.QueryHistoryDao
import com.example.data.repository.ElectoralRepository
import com.example.ui.BarraDeConsulta
import com.example.viewmodel.ElectoralUiState
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ElectoralViewModel
import com.example.viewmodel.VoiceConversationState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Reconocedor simulado: la prueba decide qué «dice» el teléfono. */
private class ReconocedorFalso(val nombre: String) : ReconocedorVoz {
    var oyente: OyenteVoz? = null
    var escuchas = 0
    var detenido = false
    var liberado = false
    override fun escuchar(idioma: String, oyente: OyenteVoz) { this.oyente = oyente; escuchas++ }
    override fun detener() { detenido = true }
    override fun cancelar() {}
    override fun liberar() { liberado = true }
}

/** Reloj manual: las tareas «para después» se ejecutan cuando la prueba avanza el tiempo. */
private class RelojFalso : Programador {
    private var ahora = 0L
    private val tareas = mutableListOf<Pair<Long, () -> Unit>>()
    override fun despues(ms: Long, accion: () -> Unit) { tareas.add(ahora + ms to accion) }
    fun avanzar(ms: Long) {
        ahora += ms
        while (true) {
            val t = tareas.filter { it.first <= ahora }.minByOrNull { it.first } ?: break
            tareas.remove(t); t.second()
        }
    }
}

private class AvisosFalsos : AvisosDictado {
    val eventos = mutableListOf<String>()
    var texto = ""
    var listo: String? = null
    var motor: IntentoVoz? = null
    override fun preparando() { eventos += "preparando" }
    override fun grabando() { eventos += "grabando" }
    override fun texto(textoCompleto: String) { texto = textoCompleto }
    override fun reintentando() { eventos += "reintentando" }
    override fun listo(textoCompleto: String) { listo = textoCompleto; eventos += "listo" }
    override fun sinVoz() { eventos += "sinVoz" }
    override fun sinPermiso() { eventos += "sinPermiso" }
    override fun sinMotores(ultimoError: Int, huboErrorDeRed: Boolean) { eventos += "sinMotores:$ultimoError:$huboErrorDeRed" }
    override fun motorQueFunciono(intento: IntentoVoz) { motor = intento; eventos += "motor:${intento.clave()}" }
}

private class HistorialVoz : QueryHistoryDao {
    private val items = MutableStateFlow<List<QueryHistory>>(emptyList())
    override fun getAllHistoryFlow(): Flow<List<QueryHistory>> = items
    override suspend fun insertHistory(item: QueryHistory) {}
    override suspend fun clearAllHistory() {}
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DictadoPorVozTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val google = IntentoVoz(MotorVoz.GOOGLE, "es-US", ComponentName("com.google", "Voz"))
    private val telefono = IntentoVoz(MotorVoz.EN_TELEFONO, "es-MX")

    private fun sesion(intentos: List<IntentoVoz>, reconocedores: Map<IntentoVoz, ReconocedorFalso?>, reloj: RelojFalso, avisos: AvisosFalsos, previo: String = "") =
        SesionDictado(intentos, FabricaReconocedor { reconocedores[it] }, reloj, avisos, previo)

    @Test
    fun lasPausasNoCortanYNadaSeEnviaHastaDetener() {
        val r = ReconocedorFalso("google"); val reloj = RelojFalso(); val avisos = AvisosFalsos()
        val s = sesion(listOf(google), mapOf(google to r), reloj, avisos)
        s.iniciar()
        assertEquals(listOf("preparando"), avisos.eventos)
        r.oyente!!.listo()
        assertTrue("grabando" in avisos.eventos)
        r.oyente!!.parcial("el votante")
        r.oyente!!.finalDeFrase("el votante")          // la persona hizo una pausa
        assertEquals("Tras la pausa vuelve a escuchar solo", 2, r.escuchas)
        assertEquals(null, avisos.listo)               // NO se envía ni se termina
        r.oyente!!.parcial("olvidó su DUI")
        assertEquals("el votante olvidó su DUI", avisos.texto)
        // Silencio largo: el teléfono cierra la frase sin texto, pero sigue grabando
        r.oyente!!.error(CodigosVoz.SILENCIO)
        assertEquals(3, r.escuchas)
        assertFalse(s.terminada)
        r.oyente!!.parcial("y no tiene otro documento")
        s.detener()                                    // DETENER
        assertTrue(r.detenido)
        r.oyente!!.finalDeFrase("y no tiene otro documento")
        assertEquals("el votante olvidó su DUI y no tiene otro documento", avisos.listo)
        assertTrue(s.terminada)
        assertTrue(r.liberado)
        assertEquals("motor:GOOGLE|es-US", avisos.eventos.first { it.startsWith("motor:") })
    }

    @Test
    fun siElMotorNoEntregaElFinalSeUsaLoQueHabia() {
        val r = ReconocedorFalso("google"); val reloj = RelojFalso(); val avisos = AvisosFalsos()
        val s = sesion(listOf(google), mapOf(google to r), reloj, avisos)
        s.iniciar(); r.oyente!!.listo(); r.oyente!!.parcial("hay pleito en la fila")
        s.detener()
        reloj.avanzar(1_999)
        assertEquals(null, avisos.listo)
        reloj.avanzar(1)
        assertEquals("hay pleito en la fila", avisos.listo)
    }

    @Test
    fun sinVozSeDetieneSolaYAvisa() {
        val r = ReconocedorFalso("google"); val reloj = RelojFalso(); val avisos = AvisosFalsos()
        val s = sesion(listOf(google), mapOf(google to r), reloj, avisos)
        s.iniciar(); r.oyente!!.listo()
        repeat(3) { r.oyente!!.error(CodigosVoz.SILENCIO) }
        assertTrue(s.terminada)
        assertTrue("sinVoz" in avisos.eventos)
    }

    @Test
    fun motorOcupadoSeReintentaYSinInternetPasaAlSiguienteSinPerderTexto() {
        val rg = ReconocedorFalso("google"); val rt = ReconocedorFalso("telefono"); val reloj = RelojFalso(); val avisos = AvisosFalsos()
        val s = sesion(listOf(google, telefono), mapOf(google to rg, telefono to rt), reloj, avisos)
        s.iniciar()
        rg.oyente!!.error(CodigosVoz.OCUPADO)          // pasa al reiniciar muy rápido
        assertEquals(1, rg.escuchas)
        reloj.avanzar(400)
        assertEquals("Reintenta el mismo motor después de 0,4 s", 2, rg.escuchas)
        rg.oyente!!.listo(); rg.oyente!!.parcial("el presidente")
        rg.oyente!!.error(CodigosVoz.RED)              // se fue el internet
        assertEquals("Pasa al reconocedor del teléfono", 1, rt.escuchas)
        rt.oyente!!.listo(); rt.oyente!!.parcial("no llegó")
        assertEquals("el presidente no llegó", avisos.texto)
        s.detener(); rt.oyente!!.finalDeFrase("no llegó")
        assertEquals("el presidente no llegó", avisos.listo)
    }

    @Test
    fun ningunMotorFuncionaAvisaParaUsarElCuadroDelSistema() {
        val reloj = RelojFalso(); val avisos = AvisosFalsos()
        val s = sesion(listOf(google, telefono), mapOf(google to null, telefono to null), reloj, avisos)
        s.iniciar()
        assertTrue(s.terminada)
        assertTrue(avisos.eventos.any { it.startsWith("sinMotores:${CodigosVoz.NO_DISPONIBLE}") })
    }

    @Test
    fun seguirGrabandoContinuaDespuesDelTextoAnteriorYCancelarIgnoraLoQueLlegueTarde() {
        val r = ReconocedorFalso("google"); val reloj = RelojFalso(); val avisos = AvisosFalsos()
        val s = sesion(listOf(google), mapOf(google to r), reloj, avisos, previo = "el votante olvidó su DUI")
        s.iniciar(); r.oyente!!.listo(); r.oyente!!.parcial("qué hago")
        assertEquals("el votante olvidó su DUI qué hago", avisos.texto)
        val oyenteViejo = r.oyente!!
        s.cancelar()
        oyenteViejo.finalDeFrase("algo tarde")
        assertEquals(null, avisos.listo)
    }

    @Test
    fun elMotorQueFuncionoVaPrimeroLaProximaVez() {
        val g = ComponentName("com.google", "Voz")
        val sinRecordar = ordenarIntentos(null, g, emptyList(), listOf("es-MX"), hayEnTelefono = true, haySistema = true)
        assertEquals(MotorVoz.GOOGLE, sinRecordar.first().motor)
        val recordado = ordenarIntentos("EN_TELEFONO|es-MX", g, emptyList(), listOf("es-MX"), hayEnTelefono = true, haySistema = true)
        assertEquals(IntentoVoz(MotorVoz.EN_TELEFONO, "es-MX"), recordado.first())
        assertEquals(sinRecordar.size, recordado.size)
    }

    @Test
    fun viewModelDetenerYEnviarApagaElMicrofonoYEnviaUnaSolaVez() {
        val vm = ElectoralViewModel(ElectoralRepository(HistorialVoz()))
        vm.onVoicePreparing()
        assertEquals(VoiceConversationState.PREPARING, vm.voiceState.value)
        vm.startVoiceListening()
        assertEquals(VoiceConversationState.LISTENING, vm.voiceState.value)
        vm.onVoicePartialText("el votante olvidó su")
        assertEquals("Lo dicho aparece en el campo", "el votante olvidó su", vm.queryInput.value)
        // DETENER Y ENVIAR
        vm.detenerYEnviar()
        assertEquals(VoiceConversationState.PROCESSING, vm.voiceState.value)
        vm.onVoicePartialText("texto que llega tarde")
        assertEquals("Después de detener ya no se escribe nada en el campo", "el votante olvidó su", vm.queryInput.value)
        vm.onVoiceRecorded("el votante olvidó su DUI ")   // texto final: el micrófono ya está apagado
        assertEquals("", vm.queryInput.value)
        val enviado = vm.uiState.value
        assertTrue(enviado is ElectoralUiState.Loading || enviado is ElectoralUiState.Success)
        val pregunta = (enviado as? ElectoralUiState.Loading)?.question ?: (enviado as ElectoralUiState.Success).question
        assertEquals("el votante olvidó su DUI", pregunta)
        // Si el micrófono oyera la lectura de la respuesta, no se escribe ni se envía nada más
        vm.onVoicePartialText("la respuesta leída en voz alta")
        vm.onVoiceRecorded("la respuesta leída en voz alta")
        assertEquals("", vm.queryInput.value)
        val despues = vm.uiState.value
        val preguntaDespues = (despues as? ElectoralUiState.Loading)?.question ?: (despues as? ElectoralUiState.Success)?.question
        assertEquals("el votante olvidó su DUI", preguntaDespues)
    }

    @Test
    fun viewModelSinVozAvisaYNoEnvia() {
        val vm = ElectoralViewModel(ElectoralRepository(HistorialVoz()))
        vm.onVoicePreparing(); vm.startVoiceListening(); vm.detenerYEnviar()
        vm.onVoiceRecorded("   ")
        assertEquals(VoiceConversationState.ERROR, vm.voiceState.value)
        assertTrue(vm.uiState.value !is ElectoralUiState.Loading)
    }

    @Test
    fun barraOcultaMicrofonoYEnviarMientrasEscuchaYDejaUnSoloBoton() {
        var estado by androidx.compose.runtime.mutableStateOf(VoiceConversationState.IDLE)
        var texto by androidx.compose.runtime.mutableStateOf("")
        var detuvoYEnvio = false; var envioTexto = false
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false, appFontSize = AppFontSize.MEDIANO) {
                BarraDeConsulta(
                    texto = texto, onTextoChange = { texto = it }, estadoVoz = estado, buscando = false,
                    onMicrofono = { estado = VoiceConversationState.LISTENING },
                    onDetenerYEnviar = { detuvoYEnvio = true; estado = VoiceConversationState.PROCESSING },
                    onEnviarTexto = { envioTexto = true }
                )
            }
        }
        // Normal: micrófono y Enviar
        composeTestRule.onNodeWithTag("microphone_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("send_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("boton_detener_y_enviar").assertDoesNotExist()
        // Toca el micrófono: se ocultan micrófono y Enviar; queda solo «Detener y enviar»
        composeTestRule.onNodeWithTag("microphone_button").performClick()
        texto = "hay pleito en la fila"
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("send_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("microphone_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("punto_escuchando").assertIsDisplayed()
        composeTestRule.onNodeWithTag("boton_detener_y_enviar").assertIsDisplayed().performClick()
        assertTrue(detuvoYEnvio)
        assertFalse("El Enviar de texto no se usa al dictar", envioTexto)
        // Al terminar vuelven el micrófono y Enviar
        composeTestRule.onNodeWithTag("microphone_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("boton_detener_y_enviar").assertDoesNotExist()
    }
}
