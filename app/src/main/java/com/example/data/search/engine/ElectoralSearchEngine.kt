package com.example.data.search.engine

import com.example.data.ElectoralLibraryData
import com.example.data.search.entities.ElectoralEntityExtractor
import com.example.data.search.knowledge.ElectoralKnowledgeBase
import com.example.data.search.model.*
import com.example.data.search.normalization.ElectoralNormalizer

object ElectoralSearchEngine {

    private val OFF_TOPIC_KEYWORDS = listOf(
        "receta", "cocina", "pastel", "futbol", "messi", "ronaldo", "pelicula",
        "cancion", "musica", "chiste", "poema", "cuento", "bitcoin", "cripto",
        "videojuego", "clima manana", "horoscopo", "astrologia"
    )

    private val SPORTS_KEYWORDS = listOf("futbol", "messi", "ronaldo", "beisbol", "baloncesto", "gol", "mundial", "liga")

    /**
     * Master Search Function:
     * Receives raw query (from text or speech-to-text) and returns a validated,
     * structured electoral result backed entirely by the local knowledge base.
     */
    fun search(rawQuery: String): ElectoralSearchResult {
        val trimmed = rawQuery.trim()
        if (trimmed.isBlank()) {
            return ElectoralSearchResult(
                matchLevel = MatchConfidenceLevel.LOW,
                topSituation = null,
                score = 0.0,
                formattedResponse = "Por favor, ingrese una pregunta o describa una situación electoral para realizar la consulta."
            )
        }

        // 0. Off-topic check
        val cleanRaw = ElectoralNormalizer.stripAccents(trimmed.lowercase())
            .replace("[^a-z0-9\\s]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
        val isSportsQuery = SPORTS_KEYWORDS.any { ElectoralNormalizer.containsWholeWord(cleanRaw, it) }
        if (OFF_TOPIC_KEYWORDS.any { ElectoralNormalizer.containsWholeWord(cleanRaw, it) } &&
            !isElectoralQuery(cleanRaw, ignorePartido = isSportsQuery)
        ) {
            return resultadoFueraDeTema()
        }

        // 1. Normalization
        val normalizedQuery = ElectoralNormalizer.normalize(trimmed)

        // 1b. Filtro de tema (lista blanca): la pregunta debe tener al menos UNA señal electoral:
        //     una palabra electoral, una palabra de los grupos de sinónimos (bolo, pleito, apagón…)
        //     o una palabra que el corrector convierte en electoral (exclutinio → escrutinio, boleta → papeleta).
        //     Sin ninguna señal, no se busca una situación: se responde que la app es solo para temas electorales.
        val textoCorregido = normalizedQuery.tokens.joinToString(" ")
        if (!tieneSenalElectoral(cleanRaw, textoCorregido, ignorePartido = isSportsQuery)) {
            return resultadoFueraDeTema()
        }

        // 2. Entity, Context & Intent Extraction
        val entities = ElectoralEntityExtractor.extract(
            normalizedText = normalizedQuery.cleanedText,
            rawQuery = trimmed
        )

        // 3. Score against all active (non-obsolete) situations in the Knowledge Base
        val candidateSituations = ElectoralKnowledgeBase.getAll().filter { it.estado != RecordStatus.OBSOLETO }
        val scoredList = candidateSituations.map { situation ->
            ElectoralScoringEngine.scoreSituation(
                situation = situation,
                normalizedQuery = normalizedQuery,
                entities = entities
            )
        }.sortedWith(
            compareByDescending<ScoredSituation> { it.totalScore }
                .thenBy { it.situation.prioridadJerarquica }
        )

        val topCandidate = scoredList.firstOrNull()
        val secondCandidate = scoredList.getOrNull(1)
        val topScore = topCandidate?.totalScore ?: 0.0
        val secondScore = secondCandidate?.totalScore ?: 0.0

        // 4. Ambiguity Detection: If two top candidates have very close scores and are both medium/high
        val isAmbiguous = topCandidate != null && secondCandidate != null &&
                topScore >= ElectoralScoringEngine.THRESHOLD_MEDIUM &&
                secondScore >= ElectoralScoringEngine.THRESHOLD_MEDIUM &&
                (topScore - secondScore) < 5.0 &&
                topCandidate.situation.id != secondCandidate.situation.id

        // 5. Determine Confidence Level and Clarification Options
        return when {
            isAmbiguous -> {
                // Ambiguity: Present clarification options clearly
                val options = scoredList.take(3).map { it.situation }
                val clarificationText = buildAmbiguityClarificationMessage(options)
                ElectoralSearchResult(
                    matchLevel = MatchConfidenceLevel.MEDIUM,
                    topSituation = topCandidate?.situation,
                    score = topScore,
                    scoreBreakdown = topCandidate?.scoreBreakdown ?: emptyMap(),
                    clarificationOptions = options,
                    formattedResponse = clarificationText
                )
            }

            topScore >= ElectoralScoringEngine.THRESHOLD_HIGH && topCandidate != null -> {
                // High Confidence Match
                val relatedSituations = topCandidate.situation.respuestasRelacionadas
                    .mapNotNull { ElectoralKnowledgeBase.findById(it) }

                ElectoralSearchResult(
                    matchLevel = MatchConfidenceLevel.HIGH,
                    topSituation = topCandidate.situation,
                    score = topScore,
                    scoreBreakdown = topCandidate.scoreBreakdown,
                    clarificationOptions = relatedSituations.take(3),
                    formattedResponse = formatStructuredResponse(topCandidate.situation, MatchConfidenceLevel.HIGH)
                )
            }

            topScore >= ElectoralScoringEngine.THRESHOLD_MEDIUM && topCandidate != null -> {
                // Medium Confidence Match - Potential ambiguity or partial match
                val otherCloseCandidates = scoredList.drop(1)
                    .filter { it.totalScore >= ElectoralScoringEngine.THRESHOLD_MEDIUM }
                    .map { it.situation }
                    .take(3)

                ElectoralSearchResult(
                    matchLevel = MatchConfidenceLevel.MEDIUM,
                    topSituation = topCandidate.situation,
                    score = topScore,
                    scoreBreakdown = topCandidate.scoreBreakdown,
                    clarificationOptions = otherCloseCandidates,
                    formattedResponse = formatStructuredResponse(topCandidate.situation, MatchConfidenceLevel.MEDIUM)
                )
            }

            else -> {
                // Low Confidence Match - Do NOT invent answers. Search documentary library as backup.
                val documentaryResults = searchDocumentaryLibrary(normalizedQuery.cleanedText)
                ElectoralSearchResult(
                    matchLevel = MatchConfidenceLevel.LOW,
                    topSituation = null,
                    score = topScore,
                    clarificationOptions = emptyList(),
                    formattedResponse = buildLowMatchMessage(trimmed, documentaryResults),
                    documentaryResults = documentaryResults
                )
            }
        }
    }

    private fun resultadoFueraDeTema(): ElectoralSearchResult {
        val offTopicMsg = """
            ℹ️ **Ámbito de Consulta:**
            Asistente Electoral SV está diseñado exclusivamente para consultas electorales, procedimientos de votación, normativa electoral, funciones de organismos electorales (JRV, JED, JEM, TSE, Fiscalía Electoral, PNC) y temas jurídicos electorales de la República de El Salvador.

            Por favor formule una pregunta relacionada con el proceso electoral.
        """.trimIndent()
        return ElectoralSearchResult(
            matchLevel = MatchConfidenceLevel.LOW,
            topSituation = null,
            score = 0.0,
            formattedResponse = offTopicMsg,
            isOffTopic = true,
            offTopicMessage = offTopicMsg
        )
    }

    /** Palabras electorales adicionales (plurales, conjugaciones y términos frecuentes en la mesa). */
    private val TERMINOS_ELECTORALES_EXTRA = listOf(
        "votos", "vote", "voto", "vota", "votan", "votaron", "votamos", "votas", "votaste", "votado", "votando", "sufragar",
        "papeletas", "boletas", "urnas", "deposito de votos", "padrones", "vigilantes", "fiscales", "actas", "credenciales",
        "junta", "juntas", "receptora", "tribunal", "magistrado", "magistrados", "concejo", "concejal", "concejales",
        "alcaldia", "municipal", "departamental", "asamblea", "diputados", "diputada", "presidencial", "vicepresidente",
        "escrutar", "impugnar", "impugnacion", "anular", "anulado", "nula", "abstencion", "abstenciones", "preferente",
        "banderas", "candidatos", "independiente", "no partidario", "militante", "observadores", "electores", "votantes",
        "miembro de la mesa", "miembros de la mesa", "miembros de la jrv", "jornada electoral", "dia de la eleccion",
        "inscripcion", "residencia", "domicilio", "jefes de centro", "supervisores", "presidenta", "secretaria",
        "primer vocal", "segundo vocal", "tercer vocal", "suplente", "suplentes", "quorum", "instalar", "instalada",
        "voten", "volantes", "listado", "no trajo el documento", "trajo el documento", "su documento", "el documento esta",
        "apellido de casada", "cambio de apellido", "cambio el apellido", "cambio su apellido", "apellido distinto",
        "viuda", "viudo", "enviudo", "divorcio", "divorciada", "divorciado", "resolucion", "resoluciones", "apelar", "apelo",
        "apelacion", "impugno", "dia libre", "nos pagan", "pagan a los miembros", "embarazadas", "ancianos", "prioridad",
        "dedo pintado", "marcar el dedo", "el dedo", "escaner", "kit de transmision", "kit", "transmitir", "transmite",
        "mandar los resultados", "resultados", "las cinco", "a las 5", "5 de la tarde", "gente formada", "cola sigue",
        "reforma constitucional", "segunda vuelta", "sellado", "bebe en brazos", "encuestadores", "turnar", "para contar",
        "se entrega todo", "justifico", "justificar", "pido una revision", "pedir revision", "recurso de revision"
    )

    /** true si la pregunta tiene al menos una señal de que es una consulta electoral. */
    private fun tieneSenalElectoral(cleanRaw: String, cleanNormalized: String, ignorePartido: Boolean): Boolean =
        isElectoralQuery(cleanRaw, ignorePartido) ||
            isElectoralQuery(cleanNormalized, ignorePartido) ||
            TERMINOS_ELECTORALES_EXTRA.any {
                ElectoralNormalizer.containsWholeWord(cleanRaw, it) || ElectoralNormalizer.containsWholeWord(cleanNormalized, it)
            } ||
            com.example.data.search.synonyms.ElectoralConceptRegistry.mencionaAlgunConcepto(cleanNormalized) ||
            com.example.data.search.synonyms.ElectoralConceptRegistry.mencionaAlgunConcepto(cleanRaw)

    private fun isElectoralQuery(cleanText: String, ignorePartido: Boolean = false): Boolean {
        val electoralTerms = listOf(
            "jrv", "voto", "votacion", "votar", "dui", "urna", "papeleta", "electoral",
            "padron", "escrutinio", "mesa", "vigilante", "fiscal", "pnc", "fgr",
            "tse", "acta", "tinta", "centro de votacion", "impugnado", "nulo",
            "partido", "partidos", "escuela", "recinto", "propaganda", "campana",
            "candidato", "candidata", "eleccion", "elecciones", "sufragio",
            "jem", "jed", "jve", "jelvex", "observador", "credencial", "ley seca",
            "conteo", "recuento", "instalacion", "apertura", "cierre", "boleta",
            "municipio", "distrito", "alcalde", "diputado", "constitucion", "codigo",
            "reglamento", "multa", "excusa", "permiso", "patrono", "exterior",
            "extranjero", "consulado", "pasaporte", "bandera", "coalicion", "cruzado",
            "asistido", "discapacidad", "braille", "sello", "crayon", "anaquel",
            "cabina", "sobre", "paquete", "transmision", "nulidad", "recurso",
            "delito", "fraude", "coaccion", "soborno", "violencia", "politica",
            "leiv", "ciudadano", "elector", "votante", "vocal", "secretario",
            "presidente", "jefe de centro", "supervisor", "gestor", "delegado",
            "silencio electoral", "encuesta", "encuestas", "rnpn", "registro"
        )
        return electoralTerms.any {
            !(ignorePartido && (it == "partido" || it == "partidos")) &&
                ElectoralNormalizer.containsWholeWord(cleanText, it)
        }
    }

    /**
     * Formats an ElectoralSituation into a clean, official, structured Markdown text
     * conforming strictly to the requested sections:
     * - SITUACIÓN DETECTADA
     * - ¿QUÉ HACER? (numbered steps)
     * - ¿QUÉ NO HACER? (prohibitions)
     * - ¿QUIÉN PUEDE? / ¿QUIÉN NO PUEDE? (if applicable)
     * - FUNDAMENTO LEGAL
     * - FUENTES
     */
    fun formatStructuredResponse(
        situation: ElectoralSituation,
        confidenceLevel: MatchConfidenceLevel
    ): String {
        val resp = situation.respuesta
        val sb = StringBuilder()

        // Nivel de confianza discreto
        when (confidenceLevel) {
            MatchConfidenceLevel.HIGH -> {
                sb.append("✅ **Coincidencia encontrada**\n\n")
            }
            MatchConfidenceLevel.MEDIUM -> {
                sb.append("ℹ️ **Coincidencia probable**\n\n")
            }
            MatchConfidenceLevel.LOW -> {
                sb.append("⚠️ **Coincidencia baja**\n\n")
            }
        }

        // Encabezado claro de Tema
        sb.append("Tema: ${situation.titulo}\n\n")

        // 1. SITUACIÓN DETECTADA
        sb.append("SITUACIÓN DETECTADA\n")
        sb.append("${resp.situacion}\n\n")

        // 2. ¿QUÉ HACER? (Procedimiento oficial numerado)
        sb.append("¿QUÉ HACER?\n")
        resp.procedimiento.forEachIndexed { index, proc ->
            val stepNumber = index + 1
            val cleanProc = proc.replace(Regex("^\\d+\\.\\s*"), "")
            sb.append("$stepNumber. $cleanProc\n")
        }
        sb.append("\n")

        // 3. ¿QUÉ NO HACER? (Prohibiciones y prevenciones de seguridad)
        if (resp.noHacer.isNotEmpty()) {
            sb.append("¿QUÉ NO HACER?\n")
            resp.noHacer.forEach { no ->
                val cleanNo = no.replace(Regex("^(NO\\s*|•\\s*)", RegexOption.IGNORE_CASE), "")
                sb.append("- No $cleanNo\n")
            }
            sb.append("\n")
        }

        // 4. ¿QUIÉN PUEDE? / ¿QUIÉN NO PUEDE? / ¿QUIÉN INTERVIENE? / CONDICIONES
        resp.autorizaciones?.let { auth ->
            if (auth.quienPuede.isNotEmpty()) {
                sb.append("¿QUIÉN PUEDE?\n")
                auth.quienPuede.forEach { item ->
                    sb.append("• $item\n")
                }
                sb.append("\n")
            }
            if (auth.quienNoPuede.isNotEmpty()) {
                sb.append("¿QUIÉN NO PUEDE?\n")
                auth.quienNoPuede.forEach { item ->
                    sb.append("• $item\n")
                }
                sb.append("\n")
            }
        }

        val intervienen = mutableListOf<String>()
        resp.autorizaciones?.let { auth ->
            if (auth.quienInterviene.isNotEmpty()) {
                intervienen.addAll(auth.quienInterviene)
            }
        }
        if (intervienen.isEmpty() && (resp.autorizaciones?.quienPuede?.isEmpty() != false) && situation.actores.isNotEmpty()) {
            intervienen.addAll(situation.actores.map { it.replaceFirstChar { c -> c.uppercase() } })
        }
        if (intervienen.isNotEmpty()) {
            sb.append("¿QUIÉN INTERVIENE?\n")
            intervienen.distinct().forEach { item ->
                sb.append("• $item\n")
            }
            sb.append("\n")
        }

        resp.autorizaciones?.let { auth ->
            if (auth.condiciones.isNotEmpty()) {
                sb.append("CONDICIONES\n")
                auth.condiciones.forEach { item ->
                    sb.append("• $item\n")
                }
                sb.append("\n")
            }
        }

        // 5. FUNDAMENTO LEGAL
        sb.append("FUNDAMENTO LEGAL\n")
        if (resp.fundamentosDetallados.isNotEmpty()) {
            resp.fundamentosDetallados.forEach { fund ->
                sb.append("• ${fund.ley} — ${fund.articulo}${if (fund.incisoOrNumeral.isNotBlank()) " (${fund.incisoOrNumeral})" else ""}\n")
                if (fund.descripcion.isNotBlank()) {
                    sb.append("  ${fund.descripcion}\n")
                }
            }
        } else if (resp.fundamento.isNotEmpty()) {
            resp.fundamento.forEach { f ->
                sb.append("• $f\n")
            }
        } else {
            sb.append("• Normativa e instructivos vigentes del Tribunal Supremo Electoral.\n")
        }
        sb.append("\n")

        // 6. ADVERTENCIA (Si aplica)
        if (!resp.advertencia.isNullOrBlank()) {
            sb.append("ADVERTENCIA\n")
            sb.append("⚠️ ${resp.advertencia}\n\n")
        }

        // 7. FUENTES
        sb.append("FUENTES\n")
        if (resp.fuentesDocumentales.isNotEmpty()) {
            resp.fuentesDocumentales.forEach { f ->
                val pagInfo = if (f.pagina != null && f.pagina > 0) " (Pág. ${f.pagina})" else ""
                val artInfo = if (!f.articuloRelacionado.isNullOrBlank()) " — ${f.articuloRelacionado}" else ""
                sb.append("• ${f.documento}$pagInfo$artInfo\n")
            }
        } else if (resp.fuentes.isNotEmpty()) {
            resp.fuentes.forEach { f ->
                sb.append("• $f\n")
            }
        } else {
            sb.append("• Tribunal Supremo Electoral (TSE)\n")
        }

        sb.append("\nEsta respuesta proviene exclusivamente del banco oficial de situaciones JSON.")

        return sb.toString().trim()
    }

    private fun buildAmbiguityClarificationMessage(options: List<ElectoralSituation>): String {
        val sb = StringBuilder()
        sb.append("ℹ️ **Coincidencia probable**\n\n")
        sb.append("Encontré varias opciones en el banco de conocimientos. Por favor seleccione la que mejor describe su caso:\n\n")
        options.forEachIndexed { idx, opt ->
            sb.append("${idx + 1}. **${opt.titulo}**\n")
            sb.append("   ${opt.respuesta.situacion}\n\n")
        }
        sb.append("Toque o escriba el número de opción para ver el procedimiento exacto.")
        return sb.toString().trim()
    }

    private fun searchDocumentaryLibrary(cleanedText: String): List<DocumentarySearchResultItem> {
        val results = mutableListOf<DocumentarySearchResultItem>()
        val terms = cleanedText.split(" ").filter { it.length > 3 }

        for (doc in ElectoralLibraryData.documents) {
            for (page in doc.pages) {
                val fullPageContent = page.sections.joinToString(" ") { it.content }
                val pageTextLower = ElectoralNormalizer.stripAccents(fullPageContent.lowercase())
                val matchCount = terms.count { pageTextLower.contains(it) }
                if (matchCount >= 2 || (terms.size == 1 && matchCount == 1)) {
                    val snippet = fullPageContent.take(160).replace("\n", " ") + "..."
                    results.add(
                        DocumentarySearchResultItem(
                            docId = doc.id,
                            documentTitle = doc.title,
                            pageNumber = page.pageNumber,
                            matchedSnippet = snippet
                        )
                    )
                }
            }
        }
        return results.take(3)
    }

    private fun buildLowMatchMessage(query: String, documentaryResults: List<DocumentarySearchResultItem>): String {
        val sb = StringBuilder()
        sb.append("⚠️ No se encontró una respuesta relacionada con esta consulta en el banco de conocimiento.\n\n")
        sb.append("Consulta recibida:\n\"$query\"\n\n")
        sb.append("Para proteger la certeza jurídica electoral, la aplicación no inventa respuestas que no existan en su banco oficial.\n\n")
        sb.append("💡 **Sugerencia:**\n")
        sb.append("Por favor, formule su pregunta utilizando términos del proceso electoral (por ejemplo: \"instalación de mesa\", \"votante con DUI\", \"vigilante portando arma\", \"quién puede portar arma\", \"cierre de votación\", \"permisos de trabajo art 113\").")

        return sb.toString().trim()
    }
}
