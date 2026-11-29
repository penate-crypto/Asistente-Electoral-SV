package com.example.ui

import android.content.Intent
import android.os.Build
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Muestra si el reconocedor de voz DEL TELÉFONO (Android 13+) tiene el español instalado para funcionar sin internet.
 * Nota: en algunas marcas el dictado sin conexión lo hace la app de Google y no aparece aquí; por eso la prueba
 * definitiva es usar el micrófono con el teléfono en modo avión.
 */
@Composable
fun EstadoVozSinConexion() {
    val context = LocalContext.current
    var texto by remember { mutableStateOf("Revisando el español sin conexión…") }
    var listo by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            try {
                val reconocedor = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                reconocedor.checkRecognitionSupport(intent, context.mainExecutor, object : RecognitionSupportCallback {
                    override fun onSupportResult(soporte: RecognitionSupport) {
                        val espanol = soporte.installedOnDeviceLanguages.filter { it.startsWith("es", ignoreCase = true) }
                        listo = espanol.isNotEmpty()
                        texto = if (espanol.isNotEmpty())
                            "Español sin conexión instalado en el reconocedor del teléfono (${espanol.joinToString()})."
                        else
                            "El reconocedor del teléfono NO tiene el español sin conexión. Sigue los pasos de abajo y prueba en modo avión."
                        reconocedor.destroy()
                    }

                    override fun onError(error: Int) {
                        texto = "No se pudo comprobar el español sin conexión (código $error). Prueba el micrófono en modo avión."
                        reconocedor.destroy()
                    }
                })
            } catch (e: Exception) {
                texto = "No se pudo comprobar el español sin conexión en este teléfono. Prueba el micrófono en modo avión."
            }
        } else {
            texto = "Este teléfono no permite comprobarlo desde la app. Prueba el micrófono en modo avión."
        }
    }
    Text(
        text = texto,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = when (listo) {
            true -> colorAcento()
            false -> MaterialTheme.colorScheme.error
            null -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    )
}
