package com.example

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/** Intent de dictado. Con [idioma] vacío se usa el idioma del teléfono. Siempre prefiere reconocer SIN conexión. */
fun intentDictado(idioma: String, paquete: String): Intent =
    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        if (idioma.isNotEmpty()) {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, idioma)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, idioma)
        }
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, paquete)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        // Pausas largas antes de cerrar cada frase; aunque el teléfono cierre la frase, la grabación sigue
        // (SesionDictado vuelve a escuchar) hasta que la persona toque Detener.
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 2000L)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "¿Cuál es su consulta electoral?")
    }

/** Envoltorio de android.speech.SpeechRecognizer para SesionDictado. Todo se llama en el hilo principal. */
class ReconocedorAndroid(private val sr: SpeechRecognizer, private val paquete: String) : ReconocedorVoz {

    override fun escuchar(idioma: String, oyente: OyenteVoz) {
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = oyente.listo()
            override fun onBeginningOfSpeech() = oyente.hayVoz()
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onPartialResults(partialResults: Bundle?) {
                partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    ?.takeIf { it.isNotBlank() }?.let { oyente.parcial(it) }
            }
            override fun onResults(results: Bundle?) =
                oyente.finalDeFrase(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull())
            override fun onError(error: Int) = oyente.error(error)
        })
        sr.startListening(intentDictado(idioma, paquete))
    }

    override fun detener() = sr.stopListening()
    override fun cancelar() = sr.cancel()
    override fun liberar() = sr.destroy()
}
