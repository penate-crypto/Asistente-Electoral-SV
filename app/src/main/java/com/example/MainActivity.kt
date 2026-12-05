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
    private var voiceIntentLauncher: ActivityResultLauncher<Intent>? = null

    private lateinit var viewModel: ElectoralViewModel
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        // «Caja negra»: si la app se cierra por un error, el informe se guarda y se muestra al abrirla otra vez.
        RegistroDeErrores.instalar(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Pantalla completa: se ocultan los botones de navegación del teléfono (◁ ○ □).
        com.example.ui.ocultarBotonesDeNavegacion(window)

        // El ViewModel SIEMPRE se crea (antes, si algo fallaba aquí, la app se cerraba más adelante).
        val database = AppDatabase.getDatabase(this)
        val repository = ElectoralRepository(database.queryHistoryDao())
        viewModel = ViewModelProvider(this, ElectoralViewModelFactory(repository))[ElectoralViewModel::class.java]
        // Cada carga de datos se protege por separado: si una falla, las demás siguen y la app no se cierra.
        try { viewModel.initSettings(this) } catch (e: Exception) { e.printStackTrace() }
        try { BookInternalSearchEngine.init(this) } catch (e: Exception) { e.printStackTrace() }
        try { com.example.data.search.knowledge.ElectoralKnowledgeBase.init(this) } catch (e: Exception) { e.printStackTrace() }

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
            val isActivationReady by viewModel.isActivationReady.collectAsState()
            val activationUiState by viewModel.activationUiState.collectAsState()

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
                                viewModel.onVoiceRecorded(text)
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
                        // Si se envía una consulta mientras el micrófono sigue abierto, se apaga en ese momento.
                        if (state is ElectoralUiState.Loading) apagarMicrofono()
                        if (state is ElectoralUiState.Success && isVoiceTurn) {
                            // El micrófono nunca queda abierto mientras se lee la respuesta (no se transcribe la lectura).
                            apagarMicrofono()
                            ttsManager.speakFullAnswer(state.answer)
                        } else if (state is ElectoralUiState.Error && isVoiceTurn) {
                            viewModel.onVoiceError("No fue posible obtener una respuesta. Intenta nuevamente.")
                        }
                    }

                    // Si la app se cerró por un error la vez anterior, se muestra el informe para copiarlo y enviarlo.
                    var informeError by remember { mutableStateOf(RegistroDeErrores.leer(context)) }
                    informeError?.let { informe ->
                        com.example.ui.DialogoInformeError(
                            informe = informe,
                            onCopiar = {
                                val portapapeles = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                portapapeles.setPrimaryClip(android.content.ClipData.newPlainText("Informe de error", informe))
                                Toast.makeText(context, "Informe copiado", Toast.LENGTH_SHORT).show()
                                RegistroDeErrores.borrar(context)
                                informeError = null
                            },
                            onCerrar = {
                                RegistroDeErrores.borrar(context)
                                informeError = null
                            }
                        )
                    }

                    when {
                        showIntroSplash -> {
                            WelcomeIntroScreen(
                                onDismiss = { viewModel.dismissIntroSplash() }
                            )
                        }
                        !isLoggedIn && !isActivationReady -> {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                            ) {}
                        }
                        !isLoggedIn -> {
                            LoginScreen(
                                activationUiState = activationUiState,
                                onActivateCode = { code ->
                                    viewModel.redeemActivationCode(this, code)
                                },
                                onClearError = {
                                    viewModel.clearActivationError()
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
                                onDetenerYEnviar = { detenerYEnviarDictado() },
                                onSpeakText = { text ->
                                    apagarMicrofono()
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
        // El reconocedor no se crea al abrir la app: se crea al tocar el micrófono (ver iniciarDictado).
    }

    // ------------------------------------------------------------------ Dictado por voz (versión 4)
    // Como un dictador: micrófono → escucha (lo dicho aparece en el campo) → «Detener y enviar».
    // La lógica está en DictadoPorVoz.kt (SesionDictado); aquí solo se conecta con Android y con la pantalla.
    private var sesionDictado: SesionDictado? = null
    private var espanolTelefono: List<String>? = null   // español instalado SIN conexión (se consulta una vez)
    private var espanolGoogle: List<String>? = null
    private val prefsVoz by lazy { getSharedPreferences("dictado_voz", Context.MODE_PRIVATE) }
    private val programadorVoz = object : Programador {
        override fun despues(ms: Long, accion: () -> Unit) {
            mainHandler.postDelayed({ accion() }, ms)
        }
    }

    private fun handleVoiceButtonInteraction(
        micPermissionLauncher: ActivityResultLauncher<String>,
        speechIntentLauncher: ActivityResultLauncher<Intent>
    ) {
        val currentVoiceState = viewModel.voiceState.value
        val ttsState = viewModel.ttsPlaybackState.value

        when {
            // Escuchando: el botón es DETENER Y ENVIAR
            currentVoiceState == VoiceConversationState.LISTENING -> detenerYEnviarDictado()
            // Abriendo el micrófono: se cancela
            currentVoiceState == VoiceConversationState.PREPARING -> cancelarDictado()
            ttsState == TtsPlaybackState.PLAYING -> {
                ttsManager.stop()
            }
            currentVoiceState == VoiceConversationState.PROCESSING -> {
                Toast.makeText(this, "Buscando la respuesta...", Toast.LENGTH_SHORT).show()
            }
            // Sin dictar: empieza a ESCUCHAR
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

    /**
     * DETENER Y ENVIAR: se apaga el micrófono y, cuando entrega el texto final, la pregunta se envía sola
     * (avisos.listo → viewModel.onVoiceRecorded). Si el micrófono todavía se estaba preparando, solo se cancela.
     */
    private fun detenerYEnviarDictado() {
        if (viewModel.voiceState.value == VoiceConversationState.PREPARING) {
            cancelarDictado()
            return
        }
        viewModel.detenerYEnviar()
        val sesion = sesionDictado
        if (sesion == null || sesion.terminada) {
            sesionDictado = null
            viewModel.onVoiceRecorded(viewModel.queryInput.value)
        } else {
            sesion.detener()
        }
    }

    /** CANCELAR (micrófono aún preparándose): se apaga sin enviar; lo que ya estaba escrito se conserva. */
    private fun cancelarDictado() {
        sesionDictado?.cancelar()
        sesionDictado = null
        viewModel.cancelVoiceListening("")
    }

    /**
     * Apaga el micrófono si sigue abierto (por ejemplo, antes de leer una respuesta en voz alta, para que la
     * lectura nunca se transcriba). Si el dictado ya terminó, no hace nada.
     */
    private fun apagarMicrofono() {
        val sesion = sesionDictado ?: return
        if (sesion.terminada) return
        sesion.cancelar()
        sesionDictado = null
        val estado = viewModel.voiceState.value
        if (estado == VoiceConversationState.PREPARING || estado == VoiceConversationState.LISTENING) {
            viewModel.cancelVoiceListening("")
        }
    }

    private fun startVoiceListeningFlow(speechIntentLauncher: ActivityResultLauncher<Intent>) {
        voiceIntentLauncher = speechIntentLauncher
        sesionDictado?.cancelar()
        sesionDictado = null
        // Si ya había algo escrito en el campo, lo dictado se agrega después.
        val textoPrevio = viewModel.queryInput.value.trim()
        viewModel.onVoicePreparing()
        val recordado = prefsVoz.getString("motor", null)
        val listo = { iniciarDictado(textoPrevio) }
        if (recordado != null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || (espanolTelefono != null && espanolGoogle != null)) {
            // Arranque rápido: no se vuelve a preguntar al teléfono qué español tiene en cada toque.
            listo()
        } else {
            consultarEspanolInstalado(null) { enTelefono ->
                espanolTelefono = enTelefono
                val google = googleRecognitionService()
                if (google != null) {
                    consultarEspanolInstalado(google) { enGoogle -> espanolGoogle = enGoogle; listo() }
                } else {
                    espanolGoogle = emptyList(); listo()
                }
            }
        }
    }

    private fun iniciarDictado(textoPrevio: String) {
        if (viewModel.voiceState.value != VoiceConversationState.PREPARING) return // se canceló mientras tanto
        val hayEnTelefono = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            runCatching { SpeechRecognizer.isOnDeviceRecognitionAvailable(this) }.getOrDefault(false)
        val intentos = ordenarIntentos(
            recordado = prefsVoz.getString("motor", null),
            servicioGoogle = googleRecognitionService(),
            espanolGoogle = espanolGoogle.orEmpty(),
            espanolTelefono = espanolTelefono.orEmpty(),
            hayEnTelefono = hayEnTelefono,
            haySistema = runCatching { SpeechRecognizer.isRecognitionAvailable(this) }.getOrDefault(false)
        )
        val fabrica = FabricaReconocedor { intento ->
            val sr: SpeechRecognizer? = when (intento.motor) {
                MotorVoz.GOOGLE -> intento.servicio?.let { SpeechRecognizer.createSpeechRecognizer(this, it) }
                MotorVoz.EN_TELEFONO ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) SpeechRecognizer.createOnDeviceSpeechRecognizer(this) else null
                MotorVoz.SISTEMA -> SpeechRecognizer.createSpeechRecognizer(this)
            }
            sr?.let { ReconocedorAndroid(it, packageName) }
        }
        val sesion = SesionDictado(intentos, fabrica, programadorVoz, avisosDictado(), textoPrevio)
        sesionDictado = sesion
        sesion.iniciar()
    }

    private fun avisosDictado() = object : AvisosDictado {
        override fun preparando() = viewModel.onVoicePreparing()
        override fun grabando() = viewModel.startVoiceListening()
        override fun texto(textoCompleto: String) = viewModel.onVoicePartialText(textoCompleto)
        override fun reintentando() = viewModel.setVoiceStatusMessage("No entendí la última frase. Repítala, por favor… (sigo grabando)")
        override fun listo(textoCompleto: String) = viewModel.onVoiceRecorded(textoCompleto)
        override fun sinVoz() = viewModel.onVoiceError("No escuché nada. Toca el micrófono y habla cerca del teléfono.")
        override fun sinPermiso() = viewModel.onVoiceError("Falta el permiso del micrófono. Actívalo en los ajustes del teléfono.")
        override fun sinMotores(ultimoError: Int, huboErrorDeRed: Boolean) = finishVoiceWithSystemDialog(ultimoError, huboErrorDeRed)
        override fun motorQueFunciono(intento: IntentoVoz) {
            prefsVoz.edit().putString("motor", intento.clave()).apply()
        }
    }

    /**
     * Pregunta a un reconocedor (el del teléfono si [servicio] es null, o el de Google) qué idiomas español tiene
     * instalados para funcionar SIN internet (Android 13+). Se hace una sola vez; si no contesta en 0,8 s, se sigue.
     */
    private fun consultarEspanolInstalado(servicio: ComponentName?, listo: (List<String>) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            listo(emptyList()); return
        }
        var respondido = false
        val responder = { idiomas: List<String> ->
            if (!respondido) {
                respondido = true
                listo(idiomas)
            }
        }
        try {
            if (servicio == null && !SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
                responder(emptyList())
                return
            }
            val sonda = if (servicio == null) SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
                        else SpeechRecognizer.createSpeechRecognizer(this, servicio)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            sonda.checkRecognitionSupport(intent, mainExecutor, object : RecognitionSupportCallback {
                override fun onSupportResult(recognitionSupport: RecognitionSupport) {
                    val espanol = recognitionSupport.installedOnDeviceLanguages.filter { it.startsWith("es", ignoreCase = true) }
                    runCatching { sonda.destroy() }
                    responder(espanol)
                }

                override fun onError(error: Int) {
                    runCatching { sonda.destroy() }
                    responder(emptyList())
                }
            })
            mainHandler.postDelayed({
                if (!respondido) runCatching { sonda.destroy() }
                responder(emptyList())
            }, 800)
        } catch (e: Exception) {
            responder(emptyList())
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

    /** Último recurso: el cuadro de dictado del propio teléfono. Si tampoco existe, se avisa con el código del error. */
    private fun finishVoiceWithSystemDialog(lastError: Int, huboErrorDeRed: Boolean) {
        sesionDictado = null
        val espanolInstalado = !espanolTelefono.isNullOrEmpty() || !espanolGoogle.isNullOrEmpty()
        if (huboErrorDeRed && !espanolInstalado) {
            // Sin internet y sin español descargado ningún reconocedor puede funcionar: se explica qué hacer.
            viewModel.onVoiceError(
                "Sin internet, tu teléfono necesita el español sin conexión para reconocer la voz. " +
                    "Descárgalo una vez en Ajustes › Voz sin conexión. Mientras tanto, escribe tu pregunta: la búsqueda funciona sin internet."
            )
            return
        }
        prefsVoz.edit().remove("motor").apply() // el motor recordado ya no sirve
        val launcher = voiceIntentLauncher
        if (launcher != null) {
            try {
                launcher.launch(intentDictado("", packageName))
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
        try {
            sesionDictado?.cancelar()
            sesionDictado = null
        } catch (_: Exception) {}
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Al volver a la app (o al cerrar el teclado o una ventana) los botones se ocultan otra vez.
        if (hasFocus) com.example.ui.ocultarBotonesDeNavegacion(window)
    }

    override fun onDestroy() {
        try {
            stopSpeechRecognition()
        } catch (_: Exception) {}
        try {
            ttsManager.shutdown()
        } catch (_: Exception) {}
        super.onDestroy()
    }
}

private fun voiceHelpMessage(code: Int): String =
    "No se pudo reconocer la voz (código $code). Revisa Ajustes › Voz sin conexión (descarga el español) o escribe tu pregunta."
