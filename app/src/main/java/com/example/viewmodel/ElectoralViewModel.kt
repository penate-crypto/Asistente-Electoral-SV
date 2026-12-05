package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppFontSize
import com.example.data.AppSettingsManager
import com.example.data.AuthSessionManager
import com.example.data.TtsPlaybackState
import com.example.data.database.QueryHistory
import com.example.data.repository.AnswerResult
import com.example.data.repository.ApiKeyStatus
import com.example.data.repository.ElectoralRepository
import com.example.data.search.codigo.CodeSearchResult
import com.example.data.search.codigo.ElectoralCodeSearch
import com.example.data.search.codigo.ElectoralConstitutionSearch
import com.example.data.search.engine.ElectoralSearchEngine
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import com.example.data.search.model.MatchConfidenceLevel
import com.example.data.keys.LocalCodeRedeemResult
import com.example.data.keys.LocalKeyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ElectoralScreen {
    CHAT,
    BIBLIOTECA,
    SIMULADOR,
    PASO_A_PASO,
    VIDEOTECA,
    CAPACITACION,
    CONFIGURACION
}

enum class VoiceConversationState {
    IDLE,          // Pulsa el micrófono para hablar
    PREPARING,     // Abriendo el micrófono (todavía no graba)
    LISTENING,     // Escuchando… hasta que la persona toque «Detener y enviar» (las pausas no cortan)
    PROCESSING,    // Procesando…
    SPEAKING,      // Respondiendo…
    ERROR          // Mensaje de error / cancelado
}

const val MENSAJE_GRABANDO = "Escuchando… toque el botón para detener y enviar."

class ElectoralViewModel(private val repository: ElectoralRepository) : ViewModel() {

    private val _showIntroSplash = MutableStateFlow(true)
    val showIntroSplash: StateFlow<Boolean> = _showIntroSplash.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isActivationReady = MutableStateFlow(false)
    val isActivationReady: StateFlow<Boolean> = _isActivationReady.asStateFlow()

    private val _activationUiState = MutableStateFlow<ActivationUiState>(ActivationUiState.Idle)
    val activationUiState: StateFlow<ActivationUiState> = _activationUiState.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _currentScreen = MutableStateFlow(ElectoralScreen.BIBLIOTECA)
    val currentScreen: StateFlow<ElectoralScreen> = _currentScreen.asStateFlow()

    private val _queryInput = MutableStateFlow("")
    val queryInput: StateFlow<String> = _queryInput.asStateFlow()

    // Specific Book Focus Mode
    private val _preferredBookId = MutableStateFlow<String?>(null)
    val preferredBookId: StateFlow<String?> = _preferredBookId.asStateFlow()

    private val _preferredBookTitle = MutableStateFlow<String?>(null)
    val preferredBookTitle: StateFlow<String?> = _preferredBookTitle.asStateFlow()

    // Direct PDF Navigation State from Response Cards
    private val _activePdfReaderDoc = MutableStateFlow<com.example.data.PdfDocument?>(null)
    val activePdfReaderDoc: StateFlow<com.example.data.PdfDocument?> = _activePdfReaderDoc.asStateFlow()

    private val _activePdfReaderPage = MutableStateFlow<Int>(0)
    val activePdfReaderPage: StateFlow<Int> = _activePdfReaderPage.asStateFlow()

    // Voice conversation state machine
    private val _voiceState = MutableStateFlow(VoiceConversationState.IDLE)
    val voiceState: StateFlow<VoiceConversationState> = _voiceState.asStateFlow()

    private val _voiceStatusMessage = MutableStateFlow("")
    val voiceStatusMessage: StateFlow<String> = _voiceStatusMessage.asStateFlow()

    private val _isVoiceTurn = MutableStateFlow(false)
    val isVoiceTurn: StateFlow<Boolean> = _isVoiceTurn.asStateFlow()

    // Enhanced TTS Playback state
    private val _ttsPlaybackState = MutableStateFlow(TtsPlaybackState.IDLE)
    val ttsPlaybackState: StateFlow<TtsPlaybackState> = _ttsPlaybackState.asStateFlow()

    private val _currentlySpeakingAnswer = MutableStateFlow<String?>(null)
    val currentlySpeakingAnswer: StateFlow<String?> = _currentlySpeakingAnswer.asStateFlow()

    private val _uiState = MutableStateFlow<ElectoralUiState>(ElectoralUiState.Idle)
    val uiState: StateFlow<ElectoralUiState> = _uiState.asStateFlow()

    private val _apiKeyStatus = MutableStateFlow(ApiKeyStatus.AVAILABLE)
    val apiKeyStatus: StateFlow<ApiKeyStatus> = _apiKeyStatus.asStateFlow()

    private val _appFontSize = MutableStateFlow(AppFontSize.MEDIANO)
    val appFontSize: StateFlow<AppFontSize> = _appFontSize.asStateFlow()

    val historyList: StateFlow<List<QueryHistory>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        checkApiKeyStatus()
    }

    private val _vistaBiblioteca = MutableStateFlow(com.example.data.VistaBiblioteca.CARRUSEL)
    val vistaBiblioteca: StateFlow<com.example.data.VistaBiblioteca> = _vistaBiblioteca.asStateFlow()

    fun updateVistaBiblioteca(context: Context, vista: com.example.data.VistaBiblioteca) {
        _vistaBiblioteca.value = vista
        AppSettingsManager.setVistaBiblioteca(context, vista)
    }

    /** true mientras la Biblioteca muestra el visor PDF o el buscador del libro (para ocultar la burbuja de Urnita). */
    private val _pdfAbierto = MutableStateFlow(false)
    val pdfAbierto: StateFlow<Boolean> = _pdfAbierto.asStateFlow()

    fun setPdfAbierto(abierto: Boolean) {
        _pdfAbierto.value = abierto
    }

    fun initSettings(context: Context) {
        _appFontSize.value = AppSettingsManager.getAppFontSize(context)
        _isDarkTheme.value = AppSettingsManager.isDarkTheme(context)
        val legacyLoggedIn = AuthSessionManager.isUserLoggedIn(context)
        _isLoggedIn.value = legacyLoggedIn
        _vistaBiblioteca.value = AppSettingsManager.getVistaBiblioteca(context)

        val appContext = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val activated = runCatching {
                LocalKeyRepository(appContext).isActivated()
            }.getOrDefault(false)
            if (activated) {
                _isLoggedIn.value = true
            }
            _isActivationReady.value = true
        }
    }

    fun redeemActivationCode(context: Context, rawCode: String) {
        if (_activationUiState.value is ActivationUiState.Validating) return
        val trimmed = rawCode.trim()
        if (trimmed.isEmpty()) {
            _activationUiState.value = ActivationUiState.Error("Ingresa tu código de activación.")
            return
        }
        _activationUiState.value = ActivationUiState.Validating
        val appContext = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                LocalKeyRepository(appContext).redeemAndActivate(trimmed)
            }.getOrElse {
                _activationUiState.value = ActivationUiState.Error(
                    "No se pudo verificar el código en este momento. Intenta de nuevo."
                )
                return@launch
            }
            when (result) {
                LocalCodeRedeemResult.Success -> {
                    _activationUiState.value = ActivationUiState.Success
                    _isLoggedIn.value = true
                }
                LocalCodeRedeemResult.AlreadyUsed -> {
                    _activationUiState.value = ActivationUiState.Error(
                        "Este código de activación ya fue utilizado en este dispositivo."
                    )
                }
                LocalCodeRedeemResult.InvalidCode -> {
                    _activationUiState.value = ActivationUiState.Error(
                        "Código de activación no válido. Verifica que esté escrito correctamente."
                    )
                }
            }
        }
    }

    fun clearActivationError() {
        if (_activationUiState.value is ActivationUiState.Error) {
            _activationUiState.value = ActivationUiState.Idle
        }
    }

    fun toggleDarkTheme(context: Context) {
        val newTheme = AppSettingsManager.toggleDarkTheme(context)
        _isDarkTheme.value = newTheme
    }

    fun setDarkTheme(context: Context, isDark: Boolean) {
        AppSettingsManager.setDarkTheme(context, isDark)
        _isDarkTheme.value = isDark
    }

    fun onLoginSuccess() {
        _isLoggedIn.value = true
    }

    fun logout(context: Context) {
        AuthSessionManager.logout(context)
        val appContext = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { LocalKeyRepository(appContext).clearActivation() }
        }
        _activationUiState.value = ActivationUiState.Idle
        _isLoggedIn.value = false
    }

    fun initFontSize(context: Context) {
        _appFontSize.value = AppSettingsManager.getAppFontSize(context)
    }

    fun updateAppFontSize(context: Context, fontSize: AppFontSize) {
        _appFontSize.value = fontSize
        AppSettingsManager.setAppFontSize(context, fontSize)
    }

    /** Última pestaña visitada (Biblioteca, Test, Paso a paso o Videoteca). */
    private var pantallaAnterior: ElectoralScreen = ElectoralScreen.BIBLIOTECA

    fun setScreen(screen: ElectoralScreen) {
        val actual = _currentScreen.value
        if (screen != actual && actual != ElectoralScreen.CHAT && actual != ElectoralScreen.CONFIGURACION) {
            pantallaAnterior = actual
        }
        _currentScreen.value = screen
    }

    /** Cierra el asistente o Ajustes y vuelve a la pestaña donde estaba la persona. */
    fun volverAPestana() {
        _currentScreen.value = pantallaAnterior
    }

    fun dismissIntroSplash() {
        _showIntroSplash.value = false
    }

    fun onQueryInputChange(newInput: String) {
        _queryInput.value = newInput
    }

    fun setPreferredBook(docId: String?, docTitle: String?) {
        _preferredBookId.value = docId
        _preferredBookTitle.value = docTitle
    }

    fun startDocumentSpecificQuery(docId: String, docTitle: String) {
        _preferredBookId.value = docId
        _preferredBookTitle.value = docTitle
        setScreen(ElectoralScreen.CHAT)
    }

    fun clearPreferredBook() {
        _preferredBookId.value = null
        _preferredBookTitle.value = null
    }

    fun openPdfDirectly(docId: String, page: Int = 1) {
        val foundDoc = com.example.data.ElectoralLibraryData.documents.firstOrNull { it.id == docId }
            ?: com.example.data.ElectoralLibraryData.documents.firstOrNull()
        if (foundDoc != null) {
            _activePdfReaderDoc.value = foundDoc
            _activePdfReaderPage.value = (page - 1).coerceAtLeast(0)
            setScreen(ElectoralScreen.BIBLIOTECA)
        }
    }

    fun closeDirectPdfReader() {
        _activePdfReaderDoc.value = null
        _activePdfReaderPage.value = 0
    }

    fun getSuggestionsForInput(input: String): List<String> {
        return repository.getSpellingAndSmartSuggestions(input)
    }

    private fun checkApiKeyStatus() {
        viewModelScope.launch {
            _apiKeyStatus.value = repository.getApiKeyStatus()
        }
    }

    // Voice Conversation Lifecycle Management
    // Dictado como el de un dictador: toca el micrófono → PREPARING (abre el micrófono) → LISTENING (escucha;
    // lo dicho aparece en el campo) → «Detener y enviar» → PROCESSING → SPEAKING (lee la respuesta).
    // El micrófono SIEMPRE se apaga antes de enviar, así la lectura de la respuesta nunca se transcribe.

    /** true desde que se toca «Detener y enviar» hasta que llega el texto final del micrófono. */
    private var esperandoTextoFinal = false

    /** Se está abriendo el micrófono: todavía no graba (la persona aún no debe hablar). */
    fun onVoicePreparing() {
        esperandoTextoFinal = false
        _isVoiceTurn.value = true
        _voiceState.value = VoiceConversationState.PREPARING
        _voiceStatusMessage.value = "Preparando el micrófono…"
    }

    /** El micrófono ya escucha: sigue escuchando hasta «Detener y enviar» (las pausas no cortan). */
    fun startVoiceListening() {
        _isVoiceTurn.value = true
        _voiceState.value = VoiceConversationState.LISTENING
        _voiceStatusMessage.value = MENSAJE_GRABANDO
    }

    /**
     * Texto que el micrófono va entendiendo: se muestra en el campo de la consulta.
     * Solo mientras se dicta: cualquier texto que llegue después (por ejemplo, si el micrófono oyera la lectura
     * de la respuesta) se ignora.
     */
    fun onVoicePartialText(text: String) {
        val dictando = _voiceState.value == VoiceConversationState.LISTENING ||
            _voiceState.value == VoiceConversationState.PREPARING
        if (!dictando) return
        _queryInput.value = text
        _voiceStatusMessage.value = MENSAJE_GRABANDO
    }

    /** DETENER Y ENVIAR: se apaga el micrófono; al llegar el texto final ([onVoiceRecorded]) se envía solo. */
    fun detenerYEnviar() {
        val dictando = _voiceState.value == VoiceConversationState.LISTENING ||
            _voiceState.value == VoiceConversationState.PREPARING
        if (!dictando) return
        esperandoTextoFinal = true
        _isVoiceTurn.value = true
        _voiceState.value = VoiceConversationState.PROCESSING
        _voiceStatusMessage.value = "Procesando…"
    }

    /**
     * Texto final del dictado (el micrófono ya está apagado): se envía al asistente.
     * Llega al tocar «Detener y enviar» o cuando el dictado se detiene solo (2 minutos o silencio largo).
     * Si el dictado ya terminó, se ignora (nunca se envía dos veces ni se mezcla con la lectura de la respuesta).
     */
    fun onVoiceRecorded(text: String) {
        val vigente = _voiceState.value == VoiceConversationState.LISTENING ||
            _voiceState.value == VoiceConversationState.PREPARING ||
            (_voiceState.value == VoiceConversationState.PROCESSING && esperandoTextoFinal)
        if (!vigente) return
        esperandoTextoFinal = false
        val texto = text.trim()
        if (texto.isBlank()) {
            _queryInput.value = ""
            onVoiceError("No escuché nada. Toca el micrófono y habla cerca del teléfono.")
            return
        }
        _queryInput.value = ""
        onVoiceQueryReceived(texto)
    }

    fun setVoiceStatusMessage(message: String) {
        _voiceStatusMessage.value = message
    }

    fun cancelVoiceListening(message: String = "Escucha cancelada.", borrarTexto: Boolean = false) {
        esperandoTextoFinal = false
        _isVoiceTurn.value = false
        _voiceState.value = VoiceConversationState.IDLE
        _voiceStatusMessage.value = message
        if (borrarTexto) _queryInput.value = ""
    }

    fun onVoiceQueryReceived(recognizedText: String) {
        if (recognizedText.isBlank()) {
            _voiceState.value = VoiceConversationState.ERROR
            _voiceStatusMessage.value = "No pude entender la consulta. Intenta nuevamente."
            _isVoiceTurn.value = false
            return
        }
        _isVoiceTurn.value = true
        _voiceState.value = VoiceConversationState.PROCESSING
        _voiceStatusMessage.value = "Procesando…"
        submitQuery(customQuery = recognizedText, isFromVoice = true)
    }

    fun onVoiceSpeakingStarted(text: String? = null) {
        _voiceState.value = VoiceConversationState.SPEAKING
        _voiceStatusMessage.value = "Respondiendo con voz completa…"
        _ttsPlaybackState.value = TtsPlaybackState.PLAYING
        if (text != null) {
            _currentlySpeakingAnswer.value = text
        }
    }

    fun onVoiceSpeakingPaused() {
        _ttsPlaybackState.value = TtsPlaybackState.PAUSED
        _voiceStatusMessage.value = "Audio en pausa"
    }

    fun onVoiceSpeakingResumed() {
        _ttsPlaybackState.value = TtsPlaybackState.PLAYING
        _voiceState.value = VoiceConversationState.SPEAKING
        _voiceStatusMessage.value = "Reproduciendo respuesta…"
    }

    fun onVoiceSpeakingFinished() {
        _voiceState.value = VoiceConversationState.IDLE
        _voiceStatusMessage.value = ""
        _ttsPlaybackState.value = TtsPlaybackState.IDLE
        _isVoiceTurn.value = false
        _currentlySpeakingAnswer.value = null
    }

    fun onVoiceError(errorMessage: String) {
        _voiceState.value = VoiceConversationState.ERROR
        _voiceStatusMessage.value = errorMessage
        _ttsPlaybackState.value = TtsPlaybackState.IDLE
        _isVoiceTurn.value = false
        _currentlySpeakingAnswer.value = null
    }

    fun updateTtsPlaybackState(state: TtsPlaybackState) {
        _ttsPlaybackState.value = state
        when (state) {
            TtsPlaybackState.PLAYING -> {
                _voiceState.value = VoiceConversationState.SPEAKING
                _voiceStatusMessage.value = "Reproduciendo respuesta…"
            }
            TtsPlaybackState.PAUSED -> {
                _voiceStatusMessage.value = "Audio en pausa"
            }
            TtsPlaybackState.STOPPED, TtsPlaybackState.IDLE -> {
                _voiceState.value = VoiceConversationState.IDLE
                _voiceStatusMessage.value = ""
                _currentlySpeakingAnswer.value = null
            }
        }
    }

    fun submitQuery(customQuery: String? = null, isFromVoice: Boolean = false) {
        val rawQuery = customQuery ?: _queryInput.value
        val queryToSend = rawQuery.trim().replace("\\s+".toRegex(), " ")
        if (queryToSend.isBlank()) return
        setScreen(ElectoralScreen.CHAT)

        // Clear text field after taking input for manual typing
        if (customQuery == null) {
            _queryInput.value = ""
        }

        if (isFromVoice) {
            _isVoiceTurn.value = true
            _voiceState.value = VoiceConversationState.PROCESSING
            _voiceStatusMessage.value = "Procesando…"
        }

        _uiState.value = ElectoralUiState.Loading(queryToSend)

        val conversationHistory = historyList.value.takeLast(4).map { it.question to it.answer }
        val preferredDoc = _preferredBookId.value

        viewModelScope.launch {
            when (val result = repository.askAssistant(
                question = queryToSend,
                preferredDocumentId = preferredDoc,
                conversationHistory = conversationHistory
            )) {
                is AnswerResult.Success -> {
                    _uiState.value = ElectoralUiState.Success(
                        question = queryToSend,
                        answer = result.text,
                        suggestions = result.suggestions,
                        primaryPdfDocId = result.primaryPdfDocId,
                        primaryPdfPage = result.primaryPdfPage,
                        codeSearchResult = result.codeSearchResult
                    )
                }
                is AnswerResult.Error -> {
                    _uiState.value = ElectoralUiState.Error(
                        question = queryToSend,
                        message = result.errorMessage
                    )
                    if (isFromVoice || _isVoiceTurn.value) {
                        _voiceState.value = VoiceConversationState.ERROR
                        _voiceStatusMessage.value = "No fue posible obtener una respuesta. Intenta nuevamente."
                        _isVoiceTurn.value = false
                    }
                }
            }
            checkApiKeyStatus()
        }
    }

    fun openSituationById(situationId: String) {
        val situation = ElectoralKnowledgeBase.findById(situationId) ?: return
        val formatted = ElectoralSearchEngine.formatStructuredResponse(
            situation = situation,
            confidenceLevel = MatchConfidenceLevel.HIGH
        )
        val firstDocSource = situation.respuesta.fuentesDocumentales.firstOrNull()
        val primaryDocId = firstDocSource?.pdfDocId ?: situation.respuesta.primaryPdfDocId
        val primaryPage = firstDocSource?.pagina ?: situation.respuesta.primaryPdfPage
        setScreen(ElectoralScreen.CHAT)
        _uiState.value = ElectoralUiState.Success(
            question = situation.titulo,
            answer = formatted,
            suggestions = emptyList(),
            primaryPdfDocId = primaryDocId,
            primaryPdfPage = primaryPage,
            codeSearchResult = null
        )
    }

    fun selectHistoryItem(item: QueryHistory) {
        setScreen(ElectoralScreen.CHAT)
        val codigo = ElectoralCodeSearch.search(item.question)
        val constitucion = if (codigo == null) ElectoralConstitutionSearch.search(item.question) else null
        val resultadoLey = codigo ?: constitucion
        val firstArt = resultadoLey?.articles?.firstOrNull()
        val suggestions = if (resultadoLey != null) emptyList() else repository.getSpellingAndSmartSuggestions(item.question)
        _uiState.value = ElectoralUiState.Success(
            question = item.question,
            answer = item.answer,
            suggestions = suggestions,
            primaryPdfDocId = firstArt?.pdfDocId,
            primaryPdfPage = firstArt?.paginaPdf ?: 1,
            codeSearchResult = resultadoLey
        )
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun resetState() {
        _uiState.value = ElectoralUiState.Idle
    }
}

sealed interface ActivationUiState {
    data object Idle : ActivationUiState
    data object Validating : ActivationUiState
    data object Success : ActivationUiState
    data class Error(val message: String) : ActivationUiState
}

sealed class ElectoralUiState {
    object Idle : ElectoralUiState()
    data class Loading(val question: String) : ElectoralUiState()
    data class Success(
        val question: String,
        val answer: String,
        val suggestions: List<String> = emptyList(),
        val primaryPdfDocId: String? = null,
        val primaryPdfPage: Int = 1,
        val codeSearchResult: CodeSearchResult? = null
    ) : ElectoralUiState()
    data class Error(val question: String, val message: String) : ElectoralUiState()
}

class ElectoralViewModelFactory(private val repository: ElectoralRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ElectoralViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ElectoralViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
