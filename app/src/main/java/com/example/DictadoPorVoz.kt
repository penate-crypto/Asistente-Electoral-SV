package com.example

import android.content.ComponentName

// =====================================================================================
// DICTADO POR VOZ con «Grabar / Detener / Enviar»
//
// • La persona toca GRABAR: el micrófono queda grabando hasta que ella toque DETENER.
//   Las pausas para pensar ya NO cortan la grabación: cuando el reconocedor termina una frase,
//   el texto se guarda y se vuelve a escuchar enseguida con el mismo motor.
// • Al tocar DETENER, el texto queda en el campo para revisarlo (y corregirlo si hace falta).
//   Nada se envía solo: la pregunta se envía cuando la persona toca ENVIAR.
// • El motor de voz que funcionó se recuerda: la próxima vez se empieza directo con él (arranque rápido).
//   Si un motor falla, se prueba el siguiente sin perder lo que ya se había dicho.
//
// Esta clase no depende de Android: así se puede probar con un reconocedor simulado.
// =====================================================================================

/** Motor de reconocimiento de voz que se intenta. */
enum class MotorVoz { GOOGLE, EN_TELEFONO, SISTEMA }

/** Una forma de reconocer voz: motor, idioma ("" = el del teléfono) y, para Google, el servicio exacto. */
data class IntentoVoz(val motor: MotorVoz, val idioma: String, val servicio: ComponentName? = null) {
    /** Texto para guardar en preferencias («GOOGLE|es-US»). */
    fun clave(): String = motor.name + "|" + idioma
}

/** Lo que avisa un reconocedor (envoltorio de RecognitionListener). */
interface OyenteVoz {
    fun listo()                  // el micrófono ya está grabando
    fun hayVoz()                 // empezó a hablar
    fun parcial(texto: String)   // lo que va entendiendo de la frase actual
    fun finalDeFrase(texto: String?) // terminó una frase (texto final, o null si no entendió)
    fun error(codigo: Int)       // códigos de android.speech.SpeechRecognizer
}

/** Un reconocedor concreto (envoltorio de SpeechRecognizer). */
interface ReconocedorVoz {
    fun escuchar(idioma: String, oyente: OyenteVoz)
    fun detener()   // termina de escuchar y entrega el resultado final de la frase
    fun cancelar()  // descarta
    fun liberar()   // libera el micrófono
}

/** Crea el reconocedor de un intento; null si ese motor no existe en el teléfono. */
fun interface FabricaReconocedor {
    fun crear(intento: IntentoVoz): ReconocedorVoz?
}

/** Ejecuta código más tarde en el hilo principal (Handler en la app; reloj manual en las pruebas). */
interface Programador {
    fun despues(ms: Long, accion: () -> Unit)
}

/** Lo que la sesión le dice a la pantalla. */
interface AvisosDictado {
    fun preparando()                          // abriendo el micrófono
    fun grabando()                            // ya graba: «Grabando… toque Detener»
    fun texto(textoCompleto: String)          // texto acumulado + frase actual (se ve en el campo)
    fun reintentando()                        // el motor no entendió la última frase: se pide repetir
    fun listo(textoCompleto: String)          // terminó: el texto queda para revisar y enviar
    fun sinVoz()                              // no se escuchó nada
    fun sinPermiso()                          // falta el permiso del micrófono
    fun sinMotores(ultimoError: Int, huboErrorDeRed: Boolean) // ningún motor funcionó
    fun motorQueFunciono(intento: IntentoVoz) // para recordarlo
}

/** Códigos de android.speech.SpeechRecognizer (copiados para no depender de Android). */
object CodigosVoz {
    const val RED_TIEMPO = 1
    const val RED = 2
    const val AUDIO = 3
    const val SERVIDOR = 4
    const val CLIENTE = 5
    const val SILENCIO = 6
    const val SIN_COINCIDENCIA = 7
    const val OCUPADO = 8
    const val SIN_PERMISO = 9
    const val DEMASIADAS_PETICIONES = 10
    const val SERVIDOR_DESCONECTADO = 11
    const val IDIOMA_NO_SOPORTADO = 12
    const val IDIOMA_NO_DISPONIBLE = 13
    const val NO_DISPONIBLE = 100 // propio: el motor no existe en el teléfono
    val SIN_INTERNET = setOf(RED_TIEMPO, RED, SERVIDOR, SERVIDOR_DESCONECTADO, IDIOMA_NO_SOPORTADO, IDIOMA_NO_DISPONIBLE)
}

class SesionDictado(
    private val intentos: List<IntentoVoz>,
    private val fabrica: FabricaReconocedor,
    private val programador: Programador,
    private val avisos: AvisosDictado,
    /** Texto que ya estaba en el campo («Seguir grabando» continúa después de él). */
    textoPrevio: String = "",
    /** Tiempo máximo de grabación; al llegar se detiene sola. */
    private val maximoMs: Long = 120_000L,
    /** Frases seguidas sin voz antes de detenerse sola (cada una dura unos 5 s según el teléfono). */
    private val maximoSilencios: Int = 3
) {
    private enum class Estado { PREPARANDO, GRABANDO, DETENIENDO, TERMINADA }

    private var estado = Estado.PREPARANDO
    private var indice = -1
    private var reconocedor: ReconocedorVoz? = null
    private var turno = 0                       // invalida avisos de reconocedores anteriores
    private var acumulado = textoPrevio.trim()  // frases ya terminadas
    private var fraseActual = ""                // lo que se va entendiendo de la frase en curso
    private var huboVozEnFrase = false
    private var silenciosSeguidos = 0
    private var reintentosOcupado = 0
    private var huboErrorDeRed = false
    private var ultimoError = -1
    private var motorRecordado = false
    private var huboHablado = acumulado.isNotEmpty()

    val terminada: Boolean get() = estado == Estado.TERMINADA

    fun iniciar() {
        avisos.preparando()
        programador.despues(maximoMs) { if (estado == Estado.GRABANDO) detener() }
        siguienteIntento()
    }

    /** DETENER: se termina la frase en curso y el texto queda listo para revisar. */
    fun detener() {
        when (estado) {
            Estado.PREPARANDO -> terminarListoOSinVoz()
            Estado.GRABANDO -> {
                estado = Estado.DETENIENDO
                val miTurno = turno
                runCatching { reconocedor?.detener() }
                // Si el motor no entrega el resultado final, no se queda esperando: 2 s y se usa lo que había.
                programador.despues(2_000L) { if (miTurno == turno && estado == Estado.DETENIENDO) terminarListoOSinVoz() }
            }
            else -> Unit
        }
    }

    /** CANCELAR: se descarta todo. */
    fun cancelar() {
        if (estado == Estado.TERMINADA) return
        estado = Estado.TERMINADA
        turno++
        runCatching { reconocedor?.cancelar() }
        liberar()
    }

    private fun textoCompleto(): String = listOf(acumulado, fraseActual).filter { it.isNotBlank() }.joinToString(" ").trim()

    private fun liberar() {
        runCatching { reconocedor?.liberar() }
        reconocedor = null
    }

    private fun terminarListoOSinVoz() {
        if (estado == Estado.TERMINADA) return
        if (fraseActual.isNotBlank()) {
            acumulado = textoCompleto()
            fraseActual = ""
        }
        estado = Estado.TERMINADA
        turno++
        runCatching { reconocedor?.cancelar() }
        liberar()
        if (acumulado.isNotBlank()) avisos.listo(acumulado) else avisos.sinVoz()
    }

    private fun siguienteIntento() {
        if (estado == Estado.TERMINADA) return
        liberar()
        indice++
        reintentosOcupado = 0
        if (indice >= intentos.size) {
            // Si ya se había dicho algo, no se pierde: queda listo para enviar.
            if (textoCompleto().isNotBlank()) {
                terminarListoOSinVoz()
            } else {
                estado = Estado.TERMINADA
                avisos.sinMotores(ultimoError, huboErrorDeRed)
            }
            return
        }
        val r = try { fabrica.crear(intentos[indice]) } catch (e: Exception) { null }
        if (r == null) {
            ultimoError = CodigosVoz.NO_DISPONIBLE
            siguienteIntento()
            return
        }
        reconocedor = r
        escucharOtraVez()
    }

    /** Empieza (o retoma) la escucha con el reconocedor actual. */
    private fun escucharOtraVez() {
        val r = reconocedor ?: return
        turno++
        val miTurno = turno
        fraseActual = ""
        huboVozEnFrase = false
        try {
            r.escuchar(intentos[indice].idioma, crearOyente(miTurno))
        } catch (e: Exception) {
            ultimoError = CodigosVoz.CLIENTE
            siguienteIntento()
        }
    }

    private fun crearOyente(miTurno: Int) = object : OyenteVoz {
        private fun vigente() = miTurno == turno && estado != Estado.TERMINADA

        override fun listo() {
            if (!vigente()) return
            if (estado == Estado.PREPARANDO) {
                estado = Estado.GRABANDO
                avisos.grabando()
            }
        }

        override fun hayVoz() {
            if (!vigente()) return
            huboVozEnFrase = true
        }

        override fun parcial(texto: String) {
            if (!vigente() || texto.isBlank()) return
            fraseActual = texto.trim()
            huboVozEnFrase = true
            huboHablado = true
            silenciosSeguidos = 0
            recordarMotor()
            avisos.texto(textoCompleto())
        }

        override fun finalDeFrase(texto: String?) {
            if (!vigente()) return
            val frase = (texto?.takeIf { it.isNotBlank() } ?: fraseActual).trim()
            if (frase.isNotBlank()) {
                acumulado = listOf(acumulado, frase).filter { it.isNotBlank() }.joinToString(" ")
                fraseActual = ""
                huboHablado = true
                silenciosSeguidos = 0
                recordarMotor()
                avisos.texto(acumulado)
            }
            when (estado) {
                Estado.DETENIENDO -> terminarListoOSinVoz()
                Estado.PREPARANDO, Estado.GRABANDO -> {
                    if (estado == Estado.PREPARANDO) { estado = Estado.GRABANDO; avisos.grabando() }
                    if (frase.isBlank()) silenciosSeguidos++
                    if (silenciosSeguidos >= maximoSilencios) terminarListoOSinVoz() else escucharOtraVez()
                }
                Estado.TERMINADA -> Unit
            }
        }

        override fun error(codigo: Int) {
            if (!vigente()) return
            ultimoError = codigo
            // Lo entendido de la frase no se pierde nunca.
            if (fraseActual.isNotBlank()) {
                acumulado = textoCompleto()
                fraseActual = ""
            }
            if (estado == Estado.DETENIENDO) {
                terminarListoOSinVoz()
                return
            }
            when {
                codigo == CodigosVoz.SIN_PERMISO -> {
                    estado = Estado.TERMINADA
                    liberar()
                    avisos.sinPermiso()
                }
                // Silencio o frase no entendida: se sigue grabando con el mismo motor (la pausa NO corta).
                codigo == CodigosVoz.SILENCIO || codigo == CodigosVoz.SIN_COINCIDENCIA -> {
                    if (estado == Estado.PREPARANDO) { estado = Estado.GRABANDO; avisos.grabando() }
                    if (huboVozEnFrase && codigo == CodigosVoz.SIN_COINCIDENCIA) avisos.reintentando()
                    silenciosSeguidos++
                    if (silenciosSeguidos >= maximoSilencios) terminarListoOSinVoz() else escucharOtraVez()
                }
                // Motor ocupado (pasa al reiniciar muy rápido): se espera un poco y se reintenta el mismo.
                (codigo == CodigosVoz.OCUPADO || codigo == CodigosVoz.CLIENTE) && reintentosOcupado < 2 -> {
                    reintentosOcupado++
                    val t = turno
                    runCatching { reconocedor?.cancelar() }
                    programador.despues(400L) { if (t == turno && estado != Estado.TERMINADA) escucharOtraVez() }
                }
                // Sin internet, idioma no disponible, motor inexistente…: se prueba el siguiente motor.
                else -> {
                    if (codigo in CodigosVoz.SIN_INTERNET) huboErrorDeRed = true
                    siguienteIntento()
                }
            }
        }
    }

    private fun recordarMotor() {
        if (motorRecordado || indice !in intentos.indices) return
        motorRecordado = true
        avisos.motorQueFunciono(intentos[indice])
    }
}

/**
 * Orden de los motores: primero el que funcionó la última vez; luego Google (el motor del dictado de Gboard)
 * con el español que tenga DESCARGADO y las variantes comunes; luego el reconocedor EN EL TELÉFONO
 * (Android 13+) y por último el reconocedor por defecto del teléfono.
 */
fun ordenarIntentos(
    recordado: String?,
    servicioGoogle: ComponentName?,
    espanolGoogle: List<String>,
    espanolTelefono: List<String>,
    hayEnTelefono: Boolean,
    haySistema: Boolean
): List<IntentoVoz> {
    val preferencia = listOf("es-US", "es-419", "es-MX", "es-SV", "es-ES", "es")
    val ordenar = { l: List<String> ->
        l.sortedBy { tag -> preferencia.indexOfFirst { it.equals(tag, ignoreCase = true) }.let { if (it < 0) 99 else it } }
    }
    val lista = ArrayList<IntentoVoz>()
    if (servicioGoogle != null) {
        (ordenar(espanolGoogle) + listOf("es-US", "es-419", "es-MX", ""))
            .distinctBy { it.lowercase() }
            .forEach { lista.add(IntentoVoz(MotorVoz.GOOGLE, it, servicioGoogle)) }
    }
    if (hayEnTelefono) ordenar(espanolTelefono).forEach { lista.add(IntentoVoz(MotorVoz.EN_TELEFONO, it)) }
    if (haySistema) listOf("es-SV", "es-419", "").forEach { lista.add(IntentoVoz(MotorVoz.SISTEMA, it)) }
    val primero = recordado?.let { r -> lista.firstOrNull { it.clave() == r } }
    return if (primero != null) listOf(primero) + (lista - primero) else lista
}
