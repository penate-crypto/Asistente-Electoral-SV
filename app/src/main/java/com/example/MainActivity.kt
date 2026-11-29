package com.example

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognitionService
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.data.BookInternalSearchEngine
import com.example.data.ElectoralTtsManager
import com.example.data.LegalConsentManager
import com.example.data.TtsPlaybackState
import com.example.data.database.AppDatabase
import com.example.data.repository.ElectoralRepository
import com.example.ui.ElectoralMainScreen
import com.example.ui.LegalNoticeScreen
import com.example.ui.LoginScreen
import com.example.ui.WelcomeIntroScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ElectoralUiState
import com.example.viewmodel.ElectoralViewModel
import com.example.viewmodel.ElectoralViewModelFactory
import com.example.viewmodel.VoiceConversationState

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: ElectoralTtsManager
    private var speechRecognizer: SpeechRecognizer? = null
    private var voiceAttempts: List<VoiceAttempt> = emptyList()
    private var voiceAttemptIndex = -1
    private var voiceRunId = 0
    private var voiceIntentLauncher: ActivityResultLauncher<Intent>? = null

    private lateinit var viewModel: ElectoralViewModel
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            val database = AppDatabase.getDatabase(this)
            val repository = ElectoralRepository(database.queryHistoryDao())
            val factory = ElectoralViewModelFactory(repository)
            viewModel = ViewModelProvider(this, factory)[ElectoralViewModel::class.java]
            viewModel.initSettings(this)
            BookInternalSearchEngine.init(this)
            com.example.data.search.knowledge.ElectoralKnowledgeBase.init(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Initialize advanced chunked Text-To-Speech engine
        ttsManager = ElectoralTtsManager(
            context = this,
            onStateChanged = { state ->
                viewModel.updateTtsPlaybackState(state)
            }
        )

        initSpeechRecognizerSafely()

        setContent {
            val currentFontSize by viewModel.appFontSize.collectAsState()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            val isLoggedIn by viewModel.isLoggedIn.collectAsState()

            MyApplicationTheme(
                darkTheme = isDarkTheme,
                appFontSize = currentFontSize
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    var hasAcceptedLegalConsent by remember {
                        mutableStateOf(LegalConsentManager.isConsentAccepted(context))
                    }

                    // Native Fallback Intent Launcher for devices/emulators without background speech service
                    val speechIntentLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.StartActivityForResult()
                    ) { result ->
                        if (result.resultCode == Activity.RESULT_OK) {
                            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                            val text = matches?.firstOrNull()
                            if (!text.isNullOrBlank()) {
                                viewModel.onVoiceQueryReceived(text)
                            } else {
                                viewModel.onVoiceError("No pude entender la consulta. Intenta nuevamente.")
                            }
                        } else {
                            viewModel.cancelVoiceListening("Escucha cancelada.")
                        }
                    }

                    // Runtime Microphone Permission Launcher
                    val micPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        if (isGranted) {
                            startVoiceListeningFlow(speechIntentLauncher)
                        } else {
                            viewModel.onVoiceError("Se requiere permiso de micrófono para conversar por voz.")
                            Toast.makeText(this, "Permiso de micrófono denegado.", Toast.LENGTH_SHORT).show()
                        }
                    }

                    val uiState by viewModel.uiState.collectAsState()
                    val isVoiceTurn by viewModel.isVoiceTurn.collectAsState()
                    val showIntroSplash by viewModel.showIntroSplash.collectAsState()

                    // Reactive Voice Speaker: When AI responds to a voice question, automatically speak the full answer!
                    LaunchedEffect(uiState) {
                        val state = uiState
                        if (state is ElectoralUiState.Success && isVoiceTurn) {
                            ttsManager.speakFullAnswer(state.answer)
                        } else if (state is ElectoralUiState.Error && isVoiceTurn) {
                            viewModel.onVoiceError("No fue posible obtener una respuesta. Intenta nuevamente.")
                        }
                    }

                    when {
                        showIntroSplash -> {
                            WelcomeIntroScreen(
                                onDismiss = { viewModel.dismissIntroSplash() }
                            )
                        }
                        !isLoggedIn -> {
                            LoginScreen(
                                onLoginSuccess = {
                                    viewModel.onLoginSuccess()
                                },
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = {
                                    viewModel.toggleDarkTheme(this)
                                }
                            )
                        }
                        !hasAcceptedLegalConsent -> {
                            LegalNoticeScreen(
                                onAcceptAndContinue = {
                                    hasAcceptedLegalConsent = true
                                },
                                onReject = {
                                    finish()
                                }
                            )
                        }
                        else -> {
                            ElectoralMainScreen(
                                viewModel = viewModel,
                                onVoiceButtonTapped = {
                                    handleVoiceButtonInteraction(micPermissionLauncher, speechIntentLauncher)
                                },
                                onSpeakText = { text ->
                                    ttsManager.speakFullAnswer(text)
                                },
                                onPauseSpeaking = {
                                    ttsManager.pause()
                                },
                                onResumeSpeaking = {
                                    ttsManager.resume()
                                },
                                onStopSpeaking = {
                                    ttsManager.stop()
                                },
                                onRestartSpeaking = {
                                    ttsManager.restart()
                                },
                                onToggleDarkTheme = {
                                    viewModel.toggleDarkTheme(this)
                                },
                                onLogout = {
                                    ttsManager.stop()
                                    viewModel.logout(this)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun initSpeechRecognizerSafely() {
        // El reconocedor ya no se crea al abrir la app: se crea en cada dictado (ver beginVoiceAttempts),
        // con el idioma que el teléfono tenga realmente disponible (sin conexión o en línea).
    }

    private fun handleVoiceButtonInteraction(
        micPermissionLauncher: ActivityResultLauncher<String>,
        speechIntentLauncher: ActivityResultLauncher<Intent>
    ) {
        val currentVoiceState = viewModel.voiceState.value
        val ttsState = viewModel.ttsPlaybackState.value

        when {
            currentVoiceState == VoiceConversationState.LISTENING -> {
                stopSpeechRecognition()
                viewModel.cancelVoiceListening("Escucha cancelada.")
            }
            ttsState == TtsPlaybackState.PLAYING -> {
                ttsManager.stop()
            }
            currentVoiceState == VoiceConversationState.PROCESSING -> {
                Toast.makeText(this, "Buscando la respuesta...", Toast.LENGTH_SHORT).show()
            }
            else -> {
                ttsManager.stop()
                val hasPermission = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    startVoiceListeningFlow(speechIntentLauncher)
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    }

    // ------------------------------------------------------------------ Dictado por voz (versión 2)
    // Orden de intentos: si uno falla, se pasa al siguiente sin molestar a la persona.
    //  1) Servicio de voz de GOOGLE (el mismo motor del dictado por voz de Gboard), si está instalado.
    //  2) Reconocedor EN EL TELÉFONO (Android 13+) con el español que tenga instalado.
    //  3) Reconocedor por defecto del teléfono (puede ser de Samsung, Xiaomi, etc.).
    //  4) Último recurso: el cuadro de dictado del sistema.
    // Siempre se prefiere reconocer SIN conexión (EXTRA_PREFER_OFFLINE). Mientras la persona habla, lo reconocido se
    // escribe en el campo de la consulta (resultados parciales). Si el motor falla al final pero ya había texto, se usa ese texto.
    private var textoParcial = ""
    private var huboVoz = false
    private var pedirRepetir = false

    private fun startVoiceListeningFlow(speechIntentLauncher: ActivityResultLauncher<Intent>) {
        voiceIntentLauncher = speechIntentLauncher
        voiceRunId++
        val run = voiceRunId
        viewModel.startVoiceListening()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            probeInstalledSpanish(run)
        } else {
            beginVoiceAttempts(run, emptyList())
        }
    }

    /** Pregunta al teléfono qué idiomas tiene instalados para reconocer voz SIN conexión (Android 13+). */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun probeInstalledSpanish(run: Int) {
        try {
            val probe = SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            probe.checkRecognitionSupport(intent, mainExecutor, object : RecognitionSupportCallback {
                override fun onSupportResult(recognitionSupport: RecognitionSupport) {
                    val spanish = recognitionSupport.installedOnDeviceLanguages.filter { it.startsWith("es", ignoreCase = true) }
                    probe.destroy()
                    if (run == voiceRunId) beginVoiceAttempts(run, spanish)
                }

                override fun onError(error: Int) {
                    probe.destroy()
                    if (run == voiceRunId) beginVoiceAttempts(run, emptyList())
                }
            })
        } catch (e: Exception) {
            beginVoiceAttempts(run, emptyList())
        }
    }

    /** Servicio de reconocimiento de voz de Google instalado en el teléfono (el que usa Gboard), o null si no hay. */
    private fun googleRecognitionService(): ComponentName? = try {
        val servicios = packageManager.queryIntentServices(Intent(RecognitionService.SERVICE_INTERFACE), 0)
        val google = servicios.firstOrNull { it.serviceInfo.packageName == "com.google.android.googlequicksearchbox" }
            ?: servicios.firstOrNull { it.serviceInfo.packageName.startsWith("com.google.android") }
        google?.let { ComponentName(it.serviceInfo.packageName, it.serviceInfo.name) }
    } catch (e: Exception) {
        null
    }

    private fun beginVoiceAttempts(run: Int, installedSpanish: List<String>) {
        if (run != voiceRunId) return
        val preferencia = listOf("es-US", "es-419", "es-MX", "es-SV", "es-ES", "es")
        val attempts = ArrayList<VoiceAttempt>()
        googleRecognitionService()?.let { servicio ->
            listOf("es-US", "es-419", "").forEach { attempts.add(VoiceAttempt(MotorVoz.GOOGLE, it, servicio)) }
        }
        installedSpanish
            .sortedBy { tag -> preferencia.indexOfFirst { it.equals(tag, ignoreCase = true) }.let { if (it < 0) 99 else it } }
            .forEach { attempts.add(VoiceAttempt(MotorVoz.EN_TELEFONO, it)) }
        listOf("es-SV", "es-419", "es-US", "").forEach { attempts.add(VoiceAttempt(MotorVoz.SISTEMA, it)) }
        voiceAttempts = attempts
        voiceAttemptIndex = -1
        nextVoiceAttempt(run, lastError = -1)
    }

    private fun nextVoiceAttempt(run: Int, lastError: Int) {
        if (run != voiceRunId) return
        voiceAttemptIndex++
        if (voiceAttemptIndex >= voiceAttempts.size) {
            finishVoiceWithSystemDialog(lastError)
            return
        }
        val attempt = voiceAttempts[voiceAttemptIndex]
        textoParcial = ""
        huboVoz = false
        try {
            speechRecognizer?.destroy()
            speechRecognizer = null
            val recognizer: SpeechRecognizer? = when (attempt.motor) {
                MotorVoz.GOOGLE -> attempt.servicio?.let { SpeechRecognizer.createSpeechRecognizer(this, it) }
                MotorVoz.EN_TELEFONO ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) SpeechRecognizer.createOnDeviceSpeechRecognizer(this) else null
                MotorVoz.SISTEMA ->
                    if (SpeechRecognizer.isRecognitionAvailable(this)) SpeechRecognizer.createSpeechRecognizer(this) else null
            }
            if (recognizer == null) {
                nextVoiceAttempt(run, ERROR_RECOGNIZER_UNAVAILABLE)
                return
            }
            recognizer.setRecognitionListener(buildVoiceListener(run))
            speechRecognizer = recognizer
            recognizer.startListening(buildSpeechIntent(attempt.language))
        } catch (e: Exception) {
            nextVoiceAttempt(run, ERROR_RECOGNIZER_UNAVAILABLE)
        }
    }

    /** Entrega el texto reconocido TAL CUAL lo dijo la persona y lo envía como consulta. */
    private fun entregarTexto(texto: String) {
        viewModel.onQueryInputChange("")
        viewModel.onVoiceQueryReceived(texto.trim())
    }

    private fun buildVoiceListener(run: Int) = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            mainHandler.post {
                if (run != voiceRunId) return@post
                viewModel.startVoiceListening()
                if (pedirRepetir) {
                    viewModel.setVoiceStatusMessage("No te entendí bien. Repite tu consulta, por favor…")
                    pedirRepetir = false
                }
            }
        }

        override fun onBeginningOfSpeech() {
            mainHandler.post { if (run == voiceRunId) huboVoz = true }
        }

        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val parcial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            mainHandler.post {
                if (run != voiceRunId || parcial.isNullOrBlank()) return@post
                textoParcial = parcial
                huboVoz = true
                viewModel.onVoicePartialText(parcial) // se ve en el campo mientras la persona habla
            }
        }

        override fun onError(error: Int) {
            mainHandler.post {
                if (run != voiceRunId) return@post
                when {
                    // El motor falló al final, pero ya había reconocido lo que la persona dijo: se usa ese texto.
                    textoParcial.isNotBlank() -> entregarTexto(textoParcial)
                    error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        viewModel.onVoiceError("Falta el permiso del micrófono. Actívalo en los ajustes del teléfono.")
                    // No se escuchó ninguna voz: no tiene sentido probar otro motor.
                    !huboVoz && (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || error == SpeechRecognizer.ERROR_NO_MATCH) ->
                        viewModel.onVoiceError("No escuché nada. Toca el micrófono y habla cerca del teléfono.")
                    // Hubo voz pero este motor no la reconoció, o el motor no está disponible: se prueba el siguiente.
                    else -> {
                        if (huboVoz) pedirRepetir = true
                        nextVoiceAttempt(run, error)
                    }
                }
            }
        }

        override fun onResults(results: Bundle?) {
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            mainHandler.post {
                if (run != voiceRunId) return@post
                val final = if (!text.isNullOrBlank()) text else textoParcial
                if (final.isNotBlank()) entregarTexto(final) else nextVoiceAttempt(run, SpeechRecognizer.ERROR_NO_MATCH)
            }
        }
    }

    /** Intent de dictado. Con [languageTag] vacío se usa el idioma del teléfono. Siempre prefiere reconocer SIN conexión. */
    private fun buildSpeechIntent(languageTag: String): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            if (languageTag.isNotEmpty()) {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            }
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            // Da tiempo a terminar la frase antes de cortar (algunos teléfonos ignoran estos valores).
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "¿Cuál es su consulta electoral?")
        }

    /** Último recurso: el cuadro de dictado del propio teléfono. Si tampoco existe, se avisa con el código del error. */
    private fun finishVoiceWithSystemDialog(lastError: Int) {
        val launcher = voiceIntentLauncher
        if (launcher != null) {
            try {
                launcher.launch(buildSpeechIntent(""))
                return
            } catch (e: ActivityNotFoundException) {
                // sigue abajo
            } catch (e: Exception) {
                // sigue abajo
            }
        }
        viewModel.onVoiceError(voiceHelpMessage(lastError))
    }

    private fun stopSpeechRecognition() {
        voiceRunId++ // ignora lo que llegue de intentos anteriores
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        try {
            stopSpeechRecognition()
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (_: Exception) {}
        try {
            ttsManager.shutdown()
        } catch (_: Exception) {}
        super.onDestroy()
    }
}

/** Motor de reconocimiento de voz que se intenta. */
private enum class MotorVoz { GOOGLE, EN_TELEFONO, SISTEMA }

/** Una forma de reconocer voz: motor, idioma ("" = el del teléfono) y, para Google, el servicio exacto. */
private data class VoiceAttempt(val motor: MotorVoz, val language: String, val servicio: ComponentName? = null)

// Códigos propios (los de SpeechRecognizer van de 1 a 15).
private const val ERROR_RECOGNIZER_UNAVAILABLE = 100

private fun voiceHelpMessage(code: Int): String =
    "No se pudo reconocer la voz (código $code). Revisa Ajustes › Voz sin conexión (descarga el español) o escribe tu pregunta."
