package com.example.data

object ExamBankData {

    // =========================================================================
    // 25 PREGUNTAS EXISTENTES (CONSERVADAS ÍNTEGRAMENTE CON SUS METADATOS)
    // =========================================================================
    val initial25Questions: List<ExamQuestion> = listOf(
        // Pregunta 1
        ExamQuestion(
            id = "q1",
            category = "JRV e Instalación",
            questionText = "¿A qué hora deben presentarse obligatoriamente los miembros de la JRV para su instalación legal según el Código Electoral?",
            situationContext = "Conforme al Art. 190 del Código Electoral, la preparación de la mesa debe iniciar previo a la apertura ciudadana.",
            options = listOf("A las 05:00 AM", "A las 06:00 AM", "A las 06:30 AM", "A las 07:00 AM"),
            correctOptionIndex = 1,
            explanation = "El Art. 190 del Código Electoral establece que las Juntas Receptoras de Votos se instalarán a las 06:00 horas del día señalado para la elección.",
            normativeReference = "Código Electoral Art. 190",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 190",
            sourcePage = 72,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 2
        ExamQuestion(
            id = "q2",
            category = "JRV e Instalación",
            questionText = "¿Con qué número mínimo de miembros propietarios puede instalarse y funcionar válidamente una Junta Receptora de Votos?",
            situationContext = "En caso de inasistencia de algunos integrantes designados por el TSE.",
            options = listOf("Con 2 miembros", "Con mínimo 3 miembros", "Únicamente con los 5 miembros completos", "Con 4 miembros"),
            correctOptionIndex = 1,
            explanation = "El Art. 100 del Código Electoral dice que las Juntas Receptoras de Votos podrán instalarse con un mínimo de tres miembros propietarios (de un máximo de cinco).",
            normativeReference = "Código Electoral Art. 100",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 100",
            sourcePage = 41,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 3
        ExamQuestion(
            id = "q3",
            category = "Votación y Sufragio",
            questionText = "¿Cuál es el único documento legalmente válido para que un ciudadano vote en las elecciones nacionales en El Salvador?",
            situationContext = "Un elector se presenta a la mesa electoral solicitando emitir el sufragio.",
            options = listOf("Licencia de conducir vigente", "Pasaporte ordinario", "Documento Único de Identidad (DUI) vigente", "Carné electoral histórico"),
            correctOptionIndex = 2,
            explanation = "El Art. 31 del Código Electoral estipula que el Documento Único de Identidad (DUI) vigente es el único que acredita al ciudadano o ciudadana para emitir el voto.",
            normativeReference = "Código Electoral Art. 31",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 31",
            sourcePage = 13,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 4: Ballot Validity
        ExamQuestion(
            id = "q4",
            category = "Calificación de Votos",
            questionText = "¿Cómo debe calificarse el siguiente voto según la legislación electoral salvadoreña?",
            situationContext = "En una papeleta de elección presidencial, el elector marcó con una cruz perfectamente clara sobre la bandera de un solo partido político contendiente.",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.VALID_SINGLE_PARTY_CROSS,
            ballotVisualDescription = "Papeleta con una cruz (X) clara y delimitada sobre la bandera del Partido A, sin marcas en otras casillas.",
            options = listOf("VOTO VÁLIDO", "VOTO NULO", "VOTO IMPUGNADO", "ABSTENCIÓN"),
            correctOptionIndex = 0,
            explanation = "El Art. 205 del Código Electoral determina que es voto válido cuando la voluntad del votante esté claramente determinada por cualquier marca sobre la bandera del partido.",
            normativeReference = "Código Electoral Art. 205",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 205",
            sourcePage = 79,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 5: Ballot Validity
        ExamQuestion(
            id = "q5",
            category = "Calificación de Votos",
            questionText = "¿Cómo debe calificarse el siguiente voto según la legislación electoral salvadoreña?",
            situationContext = "El elector marcó con una cruz sobre la bandera del Partido A y también marcó con una cruz sobre la bandera del Partido B (ambos partidos NO están coaligados).",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.NULL_TWO_RIVAL_PARTIES,
            ballotVisualDescription = "Papeleta con marcas simultáneas sobre banderas de dos partidos políticos rivales independientes.",
            options = listOf("VOTO VÁLIDO (se divide entre dos)", "VOTO NULO", "VOTO IMPUGNADO", "ABSTENCIÓN"),
            correctOptionIndex = 1,
            explanation = "El Art. 207 lit. a del Código Electoral establece que el voto será nulo cuando en la papeleta apareciere claramente marcada la intención de voto en dos o más banderas de partidos no coaligados.",
            normativeReference = "Código Electoral Art. 207 lit. a",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 207 lit. a",
            sourcePage = 80,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 6: Ballot Validity
        ExamQuestion(
            id = "q6",
            category = "Calificación de Votos",
            questionText = "¿Cómo debe calificarse una papeleta que contiene frases o dibujos obscenos e insultos?",
            situationContext = "Durante el escrutinio preliminar aparece una papeleta con insultos y dibujos grotescos sobre los candidatos.",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.NULL_OBSCENE_INSULT_TEXT,
            ballotVisualDescription = "Papeleta con texto difamatorio, palabras soeces y dibujos obscenos en su anverso.",
            options = listOf("VOTO VÁLIDO", "VOTO NULO", "ABSTENCIÓN", "VOTO IMPUGNADO"),
            correctOptionIndex = 1,
            explanation = "El Art. 207 lit. h del Código Electoral establece expresamente la nulidad del voto si la papeleta contiene palabras o figuras obscenas.",
            normativeReference = "Código Electoral Art. 207 lit. h",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 207 lit. h",
            sourcePage = 80,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 7
        ExamQuestion(
            id = "q7",
            category = "Derechos y Permisos",
            questionText = "Según el Art. 113 del Código Electoral, ¿qué tipo de permiso laboral tienen por ley los ciudadanos nombrados para integrar una JRV?",
            situationContext = "Un empleador privado amenaza con descontar el día de salario a un empleado que asistirá a capacitarse y servir en la JRV.",
            options = listOf("Permiso sin goce de sueldo", "Permiso obligatorio con goce de sueldo durante capacitación, elección y día posterior", "Únicamente medio día de descanso", "No tienen ningún permiso garantizado"),
            correctOptionIndex = 1,
            explanation = "El Art. 113 obliga a todo empleador público o privado a conceder permiso con goce de sueldo durante la capacitación, el desempeño de las funciones electorales (incluido el escrutinio final) y el día siguiente a la elección.",
            normativeReference = "Código Electoral Art. 113",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 113",
            sourcePage = 44,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 8
        ExamQuestion(
            id = "q8",
            category = "Seguridad Electoral",
            questionText = "¿Quiénes son los únicos autorizados para portar armas dentro de un centro de votación en El Salvador?",
            situationContext = "Un vigilante o guardaespaldas privado desea ingresar armado al aula electoral.",
            options = listOf("Cualquier persona con matrícula y licencia de portación", "Los vigilantes de partidos políticos", "Únicamente los miembros de la Policía Nacional Civil (PNC) en servicio", "Los miembros de la JRV"),
            correctOptionIndex = 2,
            explanation = "El Art. 290 del Código Electoral prohíbe taxativamente la portación de armas de cualquier naturaleza, a excepción de los miembros de la PNC encargados del orden público.",
            normativeReference = "Código Electoral Art. 290",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 290",
            sourcePage = 108,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 9
        ExamQuestion(
            id = "q9",
            category = "Horarios y Procedimiento",
            questionText = "¿A qué hora concluye oficialmente la votación ciudadana según el Código Electoral salvadoreño?",
            situationContext = "Son las 17:00 horas (5:00 PM) y el Presidente de la JRV debe ordenar el cierre.",
            options = listOf("A las 16:00 horas (4:00 PM)", "A las 17:00 horas (5:00 PM)", "A las 18:00 horas (6:00 PM)", "Cuando se agote el padrón"),
            correctOptionIndex = 1,
            explanation = "El Art. 198 del Código Electoral establece que la votación será continua y terminará a las diecisiete horas (5:00 PM).",
            normativeReference = "Código Electoral Art. 198",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 198",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 10: Ballot Validity
        ExamQuestion(
            id = "q10",
            category = "Calificación de Votos",
            questionText = "¿Cómo se califica el voto si el elector marca dos banderas que conforman una COALICIÓN legalmente inscrita?",
            situationContext = "El Partido X y el Partido Y van en coalición oficial. El elector marcó ambas banderas en la misma papeleta.",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.VALID_COALITION_MARK,
            ballotVisualDescription = "Papeleta con dos banderas marcadas correspondientes a una misma coalición legal inscrita ante el TSE.",
            options = listOf("VOTO NULO", "VOTO VÁLIDO para la coalición", "VOTO IMPUGNADO", "ABSTENCIÓN"),
            correctOptionIndex = 1,
            explanation = "El Art. 207 inc. final del Código Electoral dispone expresamente que NO será nulo el voto cuando se hayan marcado dos o más banderas de partidos en coalición legal inscrita.",
            normativeReference = "Código Electoral Art. 207 inc. final",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 207 inc. final",
            sourcePage = 80,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 11
        ExamQuestion(
            id = "q11",
            category = "Escrutinio y Documentación",
            questionText = "¿Qué debe hacerse primero al cerrar la votación a las 5:00 PM antes de abrir la urna de votos?",
            situationContext = "La JRV inicia las operaciones preliminares del escrutinio (Art. 200).",
            options = listOf("Abrir la urna de inmediato", "Contar e inutilizar las papeletas sobrantes y las inutilizadas y guardarlas", "Firmar las actas en blanco", "Ingresar datos a la computadora"),
            correctOptionIndex = 1,
            explanation = "El Art. 200 lit. a del Código Electoral ordena que lo primero es contar las papeletas sobrantes e inutilizadas, consignar el número en el acta, inutilizarlas, empaquetarlas y guardarlas.",
            normativeReference = "Código Electoral Art. 200 lit. a",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 200 lit. a",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 12
        ExamQuestion(
            id = "q12",
            category = "Seguridad y Sanciones",
            questionText = "¿Qué período comprende la prohibición de venta y consumo de bebidas embriagantes (Ley Seca)?",
            situationContext = "Aplicación del Art. 284 del Código Electoral para eventos comiciales.",
            options = listOf("Solo el domingo de votación", "El día anterior a la elección, el de la votación y el día siguiente", "Una semana antes", "Desde el viernes hasta el lunes"),
            correctOptionIndex = 1,
            explanation = "El Art. 284 del Código Electoral prohíbe la venta, distribución y consumo de bebidas embriagantes el día anterior a la elección, el de la votación y el siguiente.",
            normativeReference = "Código Electoral Art. 284",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 284",
            sourcePage = 107,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 13
        ExamQuestion(
            id = "q13",
            category = "Fiscalización Partidaria",
            questionText = "¿Qué derecho tienen los vigilantes de partidos políticos acreditados ante una JRV?",
            situationContext = "Un vigilante exige manipular directamente las papeletas de la urna.",
            options = listOf("Voto en las decisiones de la mesa y conteo de votos", "Derecho únicamente a voz y fiscalización visual, sin manipular papeletas ni urnas", "Mando sobre la Policía Nacional Civil", "Llenado de las actas oficiales"),
            correctOptionIndex = 1,
            explanation = "Los Arts. 127 y 128 señalan que los vigilantes participan con derecho únicamente a voz y fiscalización, siendo potestad exclusiva de la JRV la conducción del acto.",
            normativeReference = "Código Electoral Arts. 127 y 128",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 127",
            sourcePage = 49,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 14
        ExamQuestion(
            id = "q14",
            category = "Votación y Sufragio",
            questionText = "Después de que el votante firma o pone su huella en el padrón de firma, ¿dónde se le coloca preferiblemente la marca de tinta indeleble?",
            situationContext = "El votante acaba de depositar sus papeletas y firmar el padrón de firma.",
            options = listOf("En el dedo meñique de la mano izquierda", "En el dedo pulgar de la mano derecha", "En el dorso de la mano", "En cualquier uña"),
            correctOptionIndex = 1,
            explanation = "El Art. 197 del Código Electoral ordena poner una marca visible e indeleble preferiblemente en el dedo pulgar de la mano derecha. A quien carezca de ambas manos se le marca en un lugar visible del cuerpo.",
            normativeReference = "Código Electoral Art. 197 inc. final",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 197 inc. final",
            sourcePage = 75,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 15
        ExamQuestion(
            id = "q15",
            category = "Organismos Electorales",
            questionText = "¿Cuál es la jerarquía correcta de los organismos electorales temporales en El Salvador?",
            situationContext = "Estructura establecida en el Art. 38 del Código Electoral.",
            options = listOf("JRV -> JEM -> JED -> TSE", "TSE -> JED -> JEM -> JRV", "JED -> TSE -> JRV -> JEM", "Alcaldías -> JEM -> JRV"),
            correctOptionIndex = 1,
            explanation = "El Art. 38 del Código Electoral establece la jerarquía descendente: a) TSE (permanente), b) JED (departamental), c) JEM (municipal) y d) JRV (mesas receptoras).",
            normativeReference = "Código Electoral Art. 38",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 38",
            sourcePage = 15,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 16: Ballot Validity
        ExamQuestion(
            id = "q16",
            category = "Calificación de Votos",
            questionText = "¿Cómo se califica una papeleta introducida en la urna totalmente en blanco (sin ninguna marca)?",
            situationContext = "Escrutinio preliminar de una urna con papeletas depositadas sin señal.",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.NULL_BLANK_BALLOT_WRITTEN,
            ballotVisualDescription = "Papeleta electoral limpia y sin ninguna marca sobre banderas ni nombres.",
            options = listOf("VOTO VÁLIDO para el partido oficialista", "ABSTENCIÓN (se anota en su casilla del acta)", "VOTO NULO", "VOTO IMPUGNADO"),
            correctOptionIndex = 1,
            explanation = "El Art. 203 del Código Electoral dice que se entienden como abstenciones las papeletas depositadas que no tengan marca alguna. Las papeletas sobrantes nunca se cuentan como abstenciones.",
            normativeReference = "Código Electoral Art. 203",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 203",
            sourcePage = 79,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 17
        ExamQuestion(
            id = "q17",
            category = "Procedimiento de Votación",
            questionText = "¿En qué momento se le debe aplicar la tinta indeleble al votante?",
            situationContext = "Procedimiento regular de la mesa de votación conforme al Art. 197.",
            options = listOf("Al llegar al centro escolar", "Antes de recibir las papeletas de votación", "Inmediatamente después de haber depositado el voto en la urna y firmado el padrón", "Al salir a la calle"),
            correctOptionIndex = 2,
            explanation = "El Art. 197 manda que, inmediatamente después de votar, el votante firme o ponga su huella en el padrón de firma y luego se le ponga la marca indeleble, preferiblemente en el pulgar derecho; después se le devuelve el DUI.",
            normativeReference = "Código Electoral Art. 197 inc. final",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 197 inc. final",
            sourcePage = 75,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 18
        ExamQuestion(
            id = "q18",
            category = "Sanciones Electorales",
            questionText = "¿Qué consecuencia legal tiene para un ciudadano no concurrir a desempeñar el cargo en JRV habiendo sido legalmente notificado y sin excusa legal comprobada?",
            situationContext = "Inasistencia injustificada de miembros seleccionados por el TSE.",
            options = listOf("Ninguna, el cargo es totalmente opcional", "Multa administrativa impuesta por el TSE y restricciones administrativas temporales", "Detención policial inmediata el lunes", "Inhabilitación de por vida"),
            correctOptionIndex = 1,
            explanation = "El Art. 242 del Código Electoral establece multa a quienes sin causa legal no concurran a desempeñar los cargos para los que fueron designados en organismos electorales.",
            normativeReference = "Código Electoral Art. 242",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 242",
            sourcePage = 94,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 19
        ExamQuestion(
            id = "q19",
            category = "Escrutinio y Calificación",
            questionText = "¿Quién tiene la facultad legal exclusiva de calificar los votos durante el escrutinio de la JRV?",
            situationContext = "Discusión en mesa entre miembros y vigilantes de partidos políticos.",
            options = listOf("Los vigilantes de los partidos políticos", "El delegado de la PNC", "Los miembros de la JRV, en presencia de los vigilantes", "El observador internacional"),
            correctOptionIndex = 2,
            explanation = "El Art. 200 del Código Electoral establece que los miembros de la JRV, con la presencia de los vigilantes, separan y cuentan los votos válidos, impugnados, nulos y las abstenciones. Los vigilantes solo tienen derecho a voz (Art. 127).",
            normativeReference = "Código Electoral Art. 200 lit. b",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 200 lit. b",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 20: Ballot Validity
        ExamQuestion(
            id = "q20",
            category = "Calificación de Votos",
            questionText = "¿Cómo se califica el voto si la marca del votante sobrepasa ligeramente el marco de la bandera pero sin tocar ninguna otra bandera vecina?",
            situationContext = "El elector marcó con una 'X' grande sobre la bandera del partido pero una esquina del trazo sale unos milímetros fuera del recuadro.",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.VALID_SLIGHT_OVERFLOW_CROSS,
            ballotVisualDescription = "Papeleta con trazo principal en la bandera deseada, sobresaliendo ligeramente al margen blanco sin invadir banderas colindantes.",
            options = listOf("VOTO NULO", "VOTO VÁLIDO (prevalece la intención indudable del elector)", "VOTO IMPUGNADO", "ABSTENCIÓN"),
            correctOptionIndex = 1,
            explanation = "El Art. 205 del Código Electoral considera válido el voto cuando la voluntad del votante está claramente determinada por cualquier marca sobre la bandera o la fotografía del candidato.",
            normativeReference = "Código Electoral Art. 205",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 205",
            sourcePage = 79,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 21
        ExamQuestion(
            id = "q21",
            category = "Voto Asistido",
            questionText = "¿En qué caso se permite el voto asistido para un ciudadano?",
            situationContext = "Un elector no vidente o con discapacidad motriz severa se presenta a votar a la JRV.",
            options = listOf("En ningún caso, el voto es estrictamente individual sin excepciones", "Cuando por su discapacidad necesita ayuda: puede acompañarlo un familiar o persona de confianza que se identifique con su DUI", "Para cualquier persona que lo solicite por prisa", "Solo si el Presidente de la JRV marca la papeleta"),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 (Caso 3) indica que la persona con discapacidad que necesite asistencia puede hacerse acompañar de un familiar o persona de confianza, quien debe pedir permiso a la JRV e identificarse con su DUI.",
            normativeReference = "Instructivo JRV 2027, Caso 3: atención a personas con discapacidad",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Caso 3: atención a personas con discapacidad",
            sourcePage = 25,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta 22
        ExamQuestion(
            id = "q22",
            category = "Funciones del Secretario",
            questionText = "¿Quién es la única persona encargada de firmar y sellar la papeleta de votación al reverso antes de entregarla al ciudadano?",
            situationContext = "Art. 196 del Código Electoral respecto a las formalidades esenciales de la papeleta.",
            options = listOf("El Presidente de JRV", "El Secretario de la JRV", "El 1er Vocal", "El Vigilante del partido que obtuvo más votos"),
            correctOptionIndex = 1,
            explanation = "El Art. 196 inc. 2° del Código Electoral establece que el Secretario de la JRV deberá firmar y sellar la papeleta de votación y desprender la esquina correlativa.",
            normativeReference = "Código Electoral Art. 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 23
        ExamQuestion(
            id = "q23",
            category = "Propaganda Electoral",
            questionText = "¿Qué prohíbe el Art. 177 del Código Electoral a los miembros propietarios y suplentes de las JRV el día de la elección?",
            situationContext = "Un miembro de mesa viste una camiseta con los colores y logos de su partido político.",
            options = listOf("Almorzar en el centro de votación", "Portar cualquier clase de símbolo o distintivo alusivo a cualquier partido político o coalición", "Hablar con los vigilantes", "Usar teléfono celular"),
            correctOptionIndex = 1,
            explanation = "El Art. 177 prohíbe terminantemente a los miembros de JRV portar cualquier símbolo o distintivo partidario en los centros de votación el día de la elección.",
            normativeReference = "Código Electoral Art. 177",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 177",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 24: Ballot Validity
        ExamQuestion(
            id = "q24",
            category = "Calificación de Votos",
            questionText = "¿Cómo se califica el voto en elecciones legislativas si el elector marca una bandera partidaria y además marca rostros de candidatos de ese mismo partido?",
            situationContext = "El elector marcó la bandera del Partido A y dos rostros de candidatos a diputados de la lista de ese mismo Partido A.",
            type = QuestionType.BALLOT_VALIDITY,
            ballotMarkType = BallotMarkType.VALID_PREFERENTIAL_CROSS_CANDIDATES,
            ballotVisualDescription = "Papeleta legislativa con marca en la bandera del Partido A y marcas preferenciales sobre 2 diputados del mismo Partido A.",
            options = listOf("VOTO NULO por doble marca", "VOTO VÁLIDO para el partido con marcas de preferencia para dichos candidatos", "VOTO IMPUGNADO", "ABSTENCIÓN"),
            correctOptionIndex = 1,
            explanation = "El Art. 185 lit. b.ii y Art. 205 lit. b y d del Código Electoral validan el voto entero para el partido y asignan las preferencias a los candidatos marcados.",
            normativeReference = "Código Electoral Arts. 185 y 205",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 205",
            sourcePage = 79,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta 25
        ExamQuestion(
            id = "q25",
            category = "Entrega y Clausura",
            questionText = "¿A quién entrega personalmente la JRV los paquetes y las actas de escrutinio al finalizar el conteo?",
            situationContext = "Cierre de la jornada electoral conforme al Art. 210 del Código Electoral.",
            options = listOf("A los vigilantes de partidos para que se los lleven a su sede", "A la Junta Electoral Municipal (JEM) mediante acta por duplicado", "A la Alcaldía Municipal", "A la Fiscalía General"),
            correctOptionIndex = 1,
            explanation = "El Art. 210 del Código Electoral manda que las papeletas y actas se empacan y entregan personalmente por la JRV a la Junta Electoral Municipal (JEM) con acta por duplicado.",
            normativeReference = "Código Electoral Art. 210",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 210",
            sourcePage = 82,
            sourceDocumentId = "codigo_electoral_decreto_413"
        )
    )

    // =========================================================================
    // 100 NUEVAS PREGUNTAS DEL BANCO JSON INTEGRADO (PREGUNTAS 1 A 100)
    // =========================================================================
    val json100Questions: List<ExamQuestion> = listOf(
        // Pregunta JSON 1
        ExamQuestion(
            id = "json_q1",
            category = "Miembros de la JRV",
            questionText = "¿Cuántos miembros propietarios integran como máximo una Junta Receptora de Votos (JRV)?",
            options = listOf("3 miembros propietarios.", "5 miembros propietarios.", "4 miembros propietarios.", "6 miembros propietarios."),
            correctOptionIndex = 1,
            explanation = "El Art. 100 del Código Electoral establece un máximo de cinco miembros propietarios (presidente, secretario, primer, segundo y tercer vocal) con sus suplentes. La JRV puede instalarse con un mínimo de tres.",
            normativeReference = "Código Electoral Art. 100",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 100",
            sourcePage = 41,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 2
        ExamQuestion(
            id = "json_q2",
            category = "Miembros de la JRV",
            questionText = "Después de constatar que el votante aparece en el padrón de búsqueda y no tiene marca de tinta, ¿qué hace el presidente de la JRV?",
            options = listOf("Le marca el dedo con tinta indeleble.", "Le entrega las papeletas.", "Sella el nombre del votante en el padrón de búsqueda.", "Le pide que firme el padrón de búsqueda."),
            correctOptionIndex = 2,
            explanation = "El Art. 196 del Código Electoral dice que, verificado lo anterior, se sella el nombre del votante en el padrón de búsqueda, sin que el sello abarque otros nombres.",
            normativeReference = "Código Electoral Art. 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 3
        ExamQuestion(
            id = "json_q3",
            category = "Miembros de la JRV",
            questionText = "¿Cuál es el rol principal del Secretario de la JRV durante la recepción de votos?",
            options = listOf("Vigilar la puerta de entrada.", "Contar el dinero de viáticos.", "Firmar y sellar las papeletas, mostrarlas y retirar la esquina desprendible antes de entregarlas.", "Aplicar la tinta indeleble al votante."),
            correctOptionIndex = 2,
            explanation = "Según el Art. 196 del Código Electoral, el secretario firma y sella la papeleta, muestra el reverso a la JRV, a los vigilantes y al votante, retira la esquina desprendible y la entrega.",
            normativeReference = "Código Electoral Art. 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 4
        ExamQuestion(
            id = "json_q4",
            category = "Miembros de la JRV",
            questionText = "¿A qué hora deben presentarse los miembros propietarios de la JRV para la fase de instalación?",
            options = listOf("A las 7:00 AM.", "A las 6:00 AM.", "A las 5:00 AM.", "A las 6:30 AM."),
            correctOptionIndex = 1,
            explanation = "El Código Electoral establece las 6:00 AM como la hora de convocatoria obligatoria para la instalación de las JRV y revisión del paquete electoral.",
            normativeReference = "Código Electoral Art. 190",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 190",
            sourcePage = 72,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 5
        ExamQuestion(
            id = "json_q5",
            category = "Miembros de la JRV",
            questionText = "Si falta el presidente propietario al momento de instalar la JRV, ¿cómo se cubre el cargo según el instructivo 2027?",
            options = listOf("Suspender la votación en esa mesa.", "Los cargos se asumen en forma ascendente, de las vocalías hacia la presidencia, con los integrantes y suplentes presentes.", "Esperar hasta las 9:00 a. m.", "Cerrar el centro de votación."),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 indica que, si faltan integrantes, los puestos se asumen de forma ascendente desde las vocalías hasta la presidencia, y que la JRV se integra con al menos 3 personas (presidente, secretario y primer vocal).",
            normativeReference = "Instructivo JRV 2027, Paso 1: Ingreso al centro de votación",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Paso 1: Ingreso al centro de votación",
            sourcePage = 13,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 6
        ExamQuestion(
            id = "json_q6",
            category = "Miembros de la JRV",
            questionText = "Según el instructivo 2027, ¿qué integrante de la JRV pide al votante que introduzca el dedo en la tinta indeleble?",
            options = listOf("El presidente.", "El segundo vocal.", "El secretario.", "El tercer vocal."),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 indica que, cuando el votante ya firmó o puso su huella en el padrón, el segundo vocal le pide que introduzca preferiblemente el pulgar derecho en el frasco de tinta indeleble.",
            normativeReference = "Instructivo JRV 2027, Procedimiento para la emisión del voto",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Procedimiento para la emisión del voto",
            sourcePage = 22,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 7
        ExamQuestion(
            id = "json_q7",
            category = "Miembros de la JRV",
            questionText = "¿Qué documento acredita formalmente a un ciudadano para desempeñarse como miembro de JRV?",
            options = listOf("El carné de afiliación a un partido.", "La credencial oficial emitida por el Tribunal Supremo Electoral (TSE).", "Una carta firmada por el alcalde municipal.", "El recibo de pago de viáticos."),
            correctOptionIndex = 1,
            explanation = "Solo la credencial oficial extendida y sellada por el TSE confiere la facultad legal para actuar como integrante de la JRV el día comicial.",
            normativeReference = "Código Electoral Arts. 101 y 191",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 191",
            sourcePage = 72,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 8
        ExamQuestion(
            id = "json_q8",
            category = "Miembros de la JRV",
            questionText = "¿Qué papel desempeñan los suplentes de la JRV el día de las elecciones?",
            options = listOf("No asisten a menos que se les llame por teléfono.", "Deben presentarse a las 6:00 AM para sustituir a cualquier propietario ausente y asumir su cargo en propiedad si no asiste.", "Solo van a almorzar.", "Se encargan del conteo externo de votos."),
            correctOptionIndex = 1,
            explanation = "Los miembros suplentes están legalmente obligados a presentarse a la hora de instalación (6:00 AM) para sustituir a los propietarios ausentes.",
            normativeReference = "Código Electoral Arts. 100 y 190",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 190",
            sourcePage = 72,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 9
        ExamQuestion(
            id = "json_q9",
            category = "Miembros de la JRV",
            questionText = "¿Qué ocurre si un miembro de JRV se abandona injustificadamente de la mesa antes del escrutinio?",
            options = listOf("No pasa nada.", "Incurre en infracción al Código Electoral, se llama al suplente y se deja constancia en el acta.", "Se anulan todos los votos de la mesa.", "La mesa se clausura de inmediato."),
            correctOptionIndex = 1,
            explanation = "El abandono de funciones constituye una falta sancionable por el TSE; la JRV debe asentar el incidente en el acta y llamar inmediatamente al suplente.",
            normativeReference = "Código Electoral Art. 242",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 242",
            sourcePage = 94,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 10
        ExamQuestion(
            id = "json_q10",
            category = "Miembros de la JRV",
            questionText = "Un vigilante de partido interrumpe gravemente, de palabra o de obra, el trabajo de la JRV. ¿Qué establece el Código Electoral?",
            options = listOf("Golpearlo físicamente.", "Renunciar a la mesa.", "Permitirle hacer lo que desee.", "Privarlo de su función, llamar a su suplente y hacerlo constar en el acta."),
            correctOptionIndex = 3,
            explanation = "El Art. 129 del Código Electoral dice que el vigilante que interrumpa gravemente será privado de su función sin trámite y sustituido por el suplente; todo se hace constar en acta y se informa al TSE y al fiscal electoral.",
            normativeReference = "Código Electoral Art. 129",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 129",
            sourcePage = 50,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 11
        ExamQuestion(
            id = "json_q11",
            category = "Miembros de la JRV",
            questionText = "¿Pueden los miembros de la JRV vestir ropa con banderas o símbolos partidarios?",
            options = listOf("Sí, es su derecho constitucional.", "No, está estrictamente prohibido usar simbología o propaganda partidaria durante el ejercicio de sus funciones.", "Solo si es del partido ganador.", "Solo si el Presidente lo autoriza."),
            correctOptionIndex = 1,
            explanation = "El Art. 177 del Código Electoral prohíbe taxativamente a los miembros de organismos electorales portar distintivos partidarios el día de los comicios.",
            normativeReference = "Código Electoral Art. 177",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 177",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 12
        ExamQuestion(
            id = "json_q12",
            category = "Miembros de la JRV",
            questionText = "Según el instructivo 2027, ¿quién entrega al votante las papeletas y el crayón?",
            options = listOf("El primer vocal.", "El secretario.", "El presidente.", "Un vigilante de partido."),
            correctOptionIndex = 1,
            explanation = "En el instructivo 2027 (paso 7), el secretario entrega al votante las papeletas ya firmadas, selladas y sin la esquina desprendible, junto con el crayón.",
            normativeReference = "Instructivo JRV 2027, Procedimiento para la emisión del voto",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Procedimiento para la emisión del voto",
            sourcePage = 22,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 13
        ExamQuestion(
            id = "json_q13",
            category = "Miembros de la JRV",
            questionText = "¿Quiénes firman las actas de instalación, cierre y escrutinio preliminar?",
            options = listOf("Solo el Presidente.", "Todos los miembros propietarios presentes de la JRV y opcionalmente los vigilantes acreditados.", "Únicamente el delegado del TSE.", "Los votantes de la fila."),
            correctOptionIndex = 1,
            explanation = "El acta de instalación la firman los miembros en funciones y los vigilantes (Art. 192); el acta de cierre y escrutinio la firman y sellan los miembros y la firman los vigilantes que quieran (Art. 200 lit. d). Firmar es obligatorio para los miembros (Art. 114).",
            normativeReference = "Código Electoral Arts. 114, 192 y 200",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 200 lit. d",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 14
        ExamQuestion(
            id = "json_q14",
            category = "Miembros de la JRV",
            questionText = "¿Qué sucede si un miembro propietario se niega a firmar el acta de escrutinio por desacuerdo?",
            options = listOf("Debe hacer constar su desacuerdo (voto negativo) y firmar de todos modos.", "El acta se anula automáticamente.", "Se repite la votación completa.", "Es arrestado de inmediato."),
            correctOptionIndex = 0,
            explanation = "El Art. 114 del Código Electoral obliga a los miembros de los organismos electorales a firmar todas sus actuaciones sin excusa; si no están de acuerdo, hacen constar su voto negativo y firman.",
            normativeReference = "Código Electoral Art. 114",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 114",
            sourcePage = 44,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 15
        ExamQuestion(
            id = "json_q15",
            category = "Miembros de la JRV",
            questionText = "¿A quién debe entregar obligatoriamente la JRV una copia del acta de escrutinio?",
            options = listOf("A cada vigilante de partido o coalición que asistió, firmada y sellada.", "Al conserje de la escuela.", "A la Policía Nacional Civil.", "A los observadores extranjeros."),
            correctOptionIndex = 0,
            explanation = "El Art. 211 del Código Electoral dice que la JRV dará obligatoriamente copia del acta a cada vigilante de los partidos o coaliciones que asistieron, firmada por sus miembros y sellada.",
            normativeReference = "Código Electoral Art. 211",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 211",
            sourcePage = 82,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 16
        ExamQuestion(
            id = "json_q16",
            category = "Miembros de la JRV",
            questionText = "¿Qué requisito de instrucción exige el TSE para ser miembro capacitado de JRV?",
            options = listOf("Tener título universitario obligatorio.", "Haber completado y aprobado las jornadas de capacitación y evaluación impartidas por el TSE.", "Pertenecer a una directiva partidaria.", "Saber manejar computadora."),
            correctOptionIndex = 1,
            explanation = "El Art. 101 del Código Electoral exige, entre otros requisitos, que los miembros de JRV sean previamente capacitados y acreditados por el Tribunal Supremo Electoral.",
            normativeReference = "Código Electoral Art. 101",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 101",
            sourcePage = 41,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 17
        ExamQuestion(
            id = "json_q17",
            category = "Miembros de la JRV",
            questionText = "Si a la hora de instalar no hay al menos 3 integrantes (propietarios o suplentes), ¿qué deben hacer las personas presentes?",
            options = listOf("Pedir a cualquier persona de la fila que se siente en la mesa.", "Comunicarlo a la JEM o a sus delegados (Art. 109 CE).", "Cerrar la mesa e irse.", "Rifar los cargos entre los vigilantes."),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 indica que, si la JRV no puede integrarse por no estar presentes al menos 3 integrantes, las personas presentes lo comunican a la JEM o sus delegados (Art. 109 CE).",
            normativeReference = "Instructivo JRV 2027, Paso 1: Ingreso al centro de votación",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Paso 1: Ingreso al centro de votación",
            sourcePage = 13,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 18
        ExamQuestion(
            id = "json_q18",
            category = "Miembros de la JRV",
            questionText = "¿Quién firma el acta de recepción del paquete electoral según el instructivo 2027?",
            options = listOf("El motorista del TSE.", "El secretario; si no está, el presidente verifica el contenido y firma.", "El vigilante del partido de gobierno.", "Nadie, no hay acta de recepción."),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 indica que el secretario firma el acta de recepción del paquete electoral; si no está disponible, el presidente verifica el contenido y firma de recibido.",
            normativeReference = "Instructivo JRV 2027, Paso 2: Recepción del paquete electoral",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Paso 2: Recepción del paquete electoral",
            sourcePage = 14,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 19
        ExamQuestion(
            id = "json_q19",
            category = "Miembros de la JRV",
            questionText = "¿Qué rol desempeña la Fiscalía General de la República (FGR) en relación a los miembros de JRV?",
            options = listOf("Velar por que el evento electoral se desarrolle conforme a la ley en el centro de votación.", "Dirigir el conteo de votos.", "Elegir al Presidente de la mesa.", "Votar dos veces."),
            correctOptionIndex = 0,
            explanation = "Según el instructivo 2027, en cada centro de votación hay al menos un Fiscal Electoral de la FGR, encargado de que el evento se desarrolle conforme a la ley (Art. 278 CE). La JRV puede acudir a él ante una ilegalidad, pero no debe permitir que intervenga en sus deliberaciones.",
            normativeReference = "Instructivo JRV 2027 (Fiscal electoral) y Código Electoral Art. 278",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Generalidades: Fiscal electoral",
            sourcePage = 12,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 20
        ExamQuestion(
            id = "json_q20",
            category = "Miembros de la JRV",
            questionText = "¿Qué sanción aplica a los ciudadanos nombrados miembros de JRV que no se presenten a cumplir su deber cívico sin justa causa?",
            options = listOf("Pena de muerte.", "Multa económica impuesta por el TSE e impedimento temporal para ciertos trámites administrativos.", "Expulsión del país.", "Ninguna sanción."),
            correctOptionIndex = 1,
            explanation = "El Art. 242 del Código Electoral fija una multa de 25 a 114.28 dólares. Quien no la pague en plazo puede tener restricciones migratorias, de antecedentes penales y policiales, de trámites del DUI y de licencia de conducir.",
            normativeReference = "Código Electoral Art. 242",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 242",
            sourcePage = 94,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 21
        ExamQuestion(
            id = "json_q21",
            category = "Código Electoral",
            questionText = "Según la Constitución de El Salvador, ¿cuáles son las características fundamentales del voto?",
            options = listOf("Público, obligatorio, delegado y transferible.", "Libre, directo, igualitario y secreto.", "Condicionado, secreto, censitario y partidario.", "Voluntario solo para empleados públicos."),
            correctOptionIndex = 1,
            explanation = "El Art. 78 de la Constitución y el Art. 3 del Código Electoral establecen que el sufragio es un derecho y un deber cívico, siendo libre, directo, igualitario y secreto.",
            normativeReference = "Constitución de la República Art. 78 / Código Electoral Art. 3",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Art. 78",
            sourcePage = 16,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 22
        ExamQuestion(
            id = "json_q22",
            category = "Código Electoral",
            questionText = "Según el Art. 3 del Código Electoral, ¿cómo es el ejercicio del sufragio?",
            options = listOf("Delegable en un familiar.", "Indelegable e irrenunciable.", "Opcional para los empleados públicos.", "Renunciable por escrito ante el TSE."),
            correctOptionIndex = 1,
            explanation = "El Art. 3 del Código Electoral establece que el sufragio es un derecho y un deber de los ciudadanos; su ejercicio es indelegable e irrenunciable, y el voto es libre, directo, igualitario y secreto.",
            normativeReference = "Código Electoral Art. 3",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 3",
            sourcePage = 4,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 23
        ExamQuestion(
            id = "json_q23",
            category = "Código Electoral",
            questionText = "¿Qué ciudadanías pierden o tienen suspendido el derecho al ejercicio del sufragio?",
            options = listOf("Quienes no paguen impuestos municipales.", "Aquellos contra quienes se dicte auto de prisión formal o condena penal ejecutoriada.", "Quienes vivan fuera de la capital.", "Los mayores de 70 años."),
            correctOptionIndex = 1,
            explanation = "El Art. 74 de la Constitución suspende los derechos de ciudadanía por auto de prisión formal, enajenación mental e interdicción judicial, entre otras causas; el Art. 7 del Código Electoral dice que esas personas no pueden ejercer el sufragio.",
            normativeReference = "Constitución de la República Art. 74 / Código Electoral Art. 7",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Art. 74",
            sourcePage = 15,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 24
        ExamQuestion(
            id = "json_q24",
            category = "Código Electoral",
            questionText = "¿Cuál es el organismo máximo con jurisdicción en materia electoral en El Salvador?",
            options = listOf("La Corte Suprema de Justicia.", "El Tribunal Supremo Electoral (TSE).", "El Ministerio de Gobernación.", "La Asamblea Legislativa."),
            correctOptionIndex = 1,
            explanation = "El Art. 208 de la Constitución de la República consagra al Tribunal Supremo Electoral como la máxima autoridad jurisdiccional y administrativa en materia comicial.",
            normativeReference = "Constitución de la República Art. 208 / Código Electoral Art. 38",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Art. 208",
            sourcePage = 47,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 25
        ExamQuestion(
            id = "json_q25",
            category = "Código Electoral",
            questionText = "¿Qué padrones se utilizan en la JRV el día de la elección?",
            options = listOf("El padrón de búsqueda, el padrón de firma y el padrón de exhibición.", "Una lista de candidatos inscritos.", "El registro de gastos de los partidos.", "El inventario de urnas de plástico."),
            correctOptionIndex = 0,
            explanation = "El paquete electoral trae el padrón de búsqueda (lo usa el presidente para ubicar y sellar al votante), el padrón de firma (donde el votante firma o pone su huella) y el padrón de exhibición.",
            normativeReference = "Instructivo JRV 2027, Padrón electoral (Art. 193 CE)",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Padrón electoral (Art. 193 CE)",
            sourcePage = 16,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 26
        ExamQuestion(
            id = "json_q26",
            category = "Código Electoral",
            questionText = "¿Dónde tienen su sede las Juntas Electorales Departamentales (JED)?",
            options = listOf("En la capital, para todo el país.", "En cada centro de votación.", "En la cabecera departamental, con jurisdicción en su departamento.", "En la alcaldía de cada municipio."),
            correctOptionIndex = 2,
            explanation = "El Art. 91 del Código Electoral dice que las JED tienen su sede en la cabecera departamental con jurisdicción en sus respectivos departamentos.",
            normativeReference = "Código Electoral Art. 91",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 91",
            sourcePage = 35,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 27
        ExamQuestion(
            id = "json_q27",
            category = "Código Electoral",
            questionText = "¿En qué consiste el principio de 'sufragio activo'?",
            options = listOf("Postularse a la presidencia.", "El derecho y deber de todo ciudadano habilitado para emitir su voto.", "Hacer campaña en redes sociales.", "Fiscalizar las urnas."),
            correctOptionIndex = 1,
            explanation = "El sufragio activo se refiere al derecho de los ciudadanos a votar (elegir), mientras que el pasivo es el derecho a ser votado (ser electo).",
            normativeReference = "Constitución de la República Arts. 72 y 73",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Arts. 72-73",
            sourcePage = 15,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 28
        ExamQuestion(
            id = "json_q28",
            category = "Código Electoral",
            questionText = "Según el Art. 75 de la Constitución, ¿qué consecuencia tiene comprar o vender votos en las elecciones?",
            options = listOf("Es una práctica legal aceptada.", "Se pierden los derechos de ciudadano.", "Solo se sanciona si supera los 100 dólares.", "Se resuelve con una disculpa pública."),
            correctOptionIndex = 1,
            explanation = "El Art. 75 de la Constitución dice que pierden los derechos de ciudadano, entre otros, los que compren o vendan votos en las elecciones. Además, el Código Penal lo sanciona como delito electoral.",
            normativeReference = "Constitución de la República Art. 75",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Art. 75",
            sourcePage = 16,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 29
        ExamQuestion(
            id = "json_q29",
            category = "Código Electoral",
            questionText = "Según el Art. 184 del Código Electoral, ¿qué está prohibido a funcionarios y empleados públicos?",
            options = listOf("Votar el día de la elección.", "Valerse de su cargo para hacer política partidista y usar vehículos oficiales en actividades partidistas.", "Trabajar como miembros de JRV.", "Informarse sobre los candidatos."),
            correctOptionIndex = 1,
            explanation = "El Art. 184 del Código Electoral prohíbe que funcionarios o empleados públicos se prevalgan de su cargo para hacer política partidista y prohíbe usar vehículos oficiales para actividades partidistas.",
            normativeReference = "Código Electoral Art. 184",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 184",
            sourcePage = 67,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 30
        ExamQuestion(
            id = "json_q30",
            category = "Código Electoral",
            questionText = "¿Qué organismo temporal electoral está entre la JED y las JRV a nivel de municipio?",
            options = listOf("La Junta Electoral Municipal (JEM).", "La Alcaldía.", "El Concejo Municipal.", "El Juzgado de Paz."),
            correctOptionIndex = 0,
            explanation = "La JEM es el organismo encargado de la logística, distribución de paquetes y supervisión directa de los centros de votación en cada municipio.",
            normativeReference = "Código Electoral Art. 38 lit. c",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 38 lit. c",
            sourcePage = 15,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 31
        ExamQuestion(
            id = "json_q31",
            category = "Código Electoral",
            questionText = "¿Qué es la 'papeleta de votación'?",
            options = listOf("Un volante publicitario.", "Un recibo de pago.", "Un acta provisional de escrutinio.", "La papeleta oficial que entrega la JRV; en el reverso lleva el sello del TSE, el escudo de la República y un número correlativo."),
            correctOptionIndex = 3,
            explanation = "El Art. 185 dice que se vota con papeletas oficiales que entrega la JRV, y el Art. 186 que en el reverso llevan impresos el sello del Tribunal, el escudo de la República y un número correlativo de orden.",
            normativeReference = "Código Electoral Arts. 185 y 186",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 186",
            sourcePage = 69,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 32
        ExamQuestion(
            id = "json_q32",
            category = "Código Electoral",
            questionText = "¿Qué estipula la ley respecto a la accesibilidad para personas con discapacidad o adultos mayores?",
            options = listOf("No pueden votar.", "Deben votar por internet obligatoriamente.", "Solo pueden votar después de las 5:00 PM.", "Darles prioridad en la fila y, si lo necesitan, permitir que los asista un familiar o persona de confianza."),
            correctOptionIndex = 3,
            explanation = "El instructivo 2027 manda dar prioridad en la fila a personas con discapacidad, adultos mayores, mujeres embarazadas y personas con bebé en brazos, y permite la asistencia de un acompañante identificado con su DUI.",
            normativeReference = "Instructivo JRV 2027, Caso 3: atención a personas con discapacidad",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Caso 3: atención a personas con discapacidad",
            sourcePage = 25,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 33
        ExamQuestion(
            id = "json_q33",
            category = "Código Electoral",
            questionText = "¿Está permitido tomar fotos a la papeleta de votación marcada dentro de la cabina?",
            options = listOf("Sí, para publicarla en redes sociales.", "Solo si el vigilante lo pide.", "Solo con celular de gama alta.", "No, está prohibido y viola el secreto del voto."),
            correctOptionIndex = 3,
            explanation = "El instructivo 2027 indica que la JRV informa a los votantes que está prohibido usar celulares o cámaras durante la emisión del voto; el voto es secreto (Art. 78 de la Constitución).",
            normativeReference = "Instructivo JRV 2027 / Constitución Art. 78",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Generalidades del evento electoral",
            sourcePage = 20,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 34
        ExamQuestion(
            id = "json_q34",
            category = "Código Electoral",
            questionText = "¿Para qué sirve la firma o huella del votante en el padrón de firma?",
            options = listOf("Ninguna, solo es decorativo.", "Solo sirven para cobrar viáticos.", "Son para el censo de población.", "Deja constancia de que votó: es obligatoria y el total de votantes se anota en el acta."),
            correctOptionIndex = 3,
            explanation = "El Art. 197 obliga a que el votante firme o ponga su huella en el padrón de firma bajo pena de sanción, y el Art. 202 lit. k manda anotar en el acta el número de votantes del padrón de firmas.",
            normativeReference = "Código Electoral Arts. 197 y 202 lit. k",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 197 inc. final",
            sourcePage = 75,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 35
        ExamQuestion(
            id = "json_q35",
            category = "Código Electoral",
            questionText = "¿Quiénes componen la Junta Electoral Departamental (JED)?",
            options = listOf("Hasta cinco integrantes: cuatro propuestos por los partidos más votados en la última elección legislativa y uno por sorteo.", "Por militares retirados.", "Por jueces de tránsito.", "Por observadores de la ONU."),
            correctOptionIndex = 0,
            explanation = "El Art. 91 del Código Electoral dice que las JED se conforman con un máximo de cinco integrantes propietarios: cuatro propuestos por los partidos con más votos en la última elección legislativa y el quinto por sorteo.",
            normativeReference = "Código Electoral Art. 91",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 91",
            sourcePage = 35,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 36
        ExamQuestion(
            id = "json_q36",
            category = "Código Electoral",
            questionText = "¿Qué es el Escrutinio Final?",
            options = listOf("El conteo que hace la JRV a las 5:00 PM.", "El cómputo oficial y definitivo realizado por el TSE en los días posteriores a la elección con las actas físicas.", "La encuesta que sacan los canales de televisión.", "La juramentación de los ganadores."),
            correctOptionIndex = 1,
            explanation = "El Escrutinio Final es la etapa jurídica culminante donde los Magistrados del TSE revisan acta por acta para declarar los resultados oficiales irrevocables.",
            normativeReference = "Código Electoral Arts. 214 y 215",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 214",
            sourcePage = 83,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 37
        ExamQuestion(
            id = "json_q37",
            category = "Código Electoral",
            questionText = "¿Qué autoridad resuelve en última instancia sobre las impugnaciones de votación en una JRV?",
            options = listOf("El Alcalde de la localidad.", "El Tribunal Supremo Electoral (TSE).", "La Policía Nacional Civil.", "La Asamblea General de las Naciones Unidas."),
            correctOptionIndex = 1,
            explanation = "El Art. 215 del Código Electoral dice que en el escrutinio final el Tribunal Supremo Electoral resuelve sobre la validez de los votos impugnados ante las JRV.",
            normativeReference = "Código Electoral Art. 215",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 215",
            sourcePage = 85,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 38
        ExamQuestion(
            id = "json_q38",
            category = "Código Electoral",
            questionText = "¿Puede un ciudadano votar si se presenta con una fotocopia certificada por notario de su DUI?",
            options = listOf("Sí, si está bien notariada.", "No, el votante debe identificarse obligatoriamente con el DUI físico original y vigente.", "Solo si el Presidente de la JRV lo conoce.", "Solo en horas de la tarde."),
            correctOptionIndex = 1,
            explanation = "El Art. 31 del Código Electoral exige estrictamente el Documento Único de Identidad en su formato original emitido por el RNPN.",
            normativeReference = "Código Electoral Art. 31",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 31",
            sourcePage = 13,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 39
        ExamQuestion(
            id = "json_q39",
            category = "Código Electoral",
            questionText = "Según el Art. 21 del Código Electoral, ¿qué inscripciones se excluyen del registro electoral?",
            options = listOf("Las de personas fallecidas o declaradas muertas presuntas, las inhabilitadas, las repetidas y las hechas en fraude.", "Las de miembros de mesa que faltaron.", "Las de candidatos no inscritos.", "Las de deudores de impuestos municipales."),
            correctOptionIndex = 0,
            explanation = "El Art. 21 del Código Electoral excluye del registro las inscripciones de fallecidos y declarados muertos presuntos, de los inhabilitados según el Art. 7, las repetidas y las hechas en fraude.",
            normativeReference = "Código Electoral Art. 21",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 21",
            sourcePage = 10,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 40
        ExamQuestion(
            id = "json_q40",
            category = "Código Electoral",
            questionText = "¿Qué prohibición constitucional existe sobre los ministros de cultos religiosos en relación a la política?",
            options = listOf("No pueden votar nunca.", "No pueden realizar propaganda política ni afiliarse a partidos ni postularse a cargos de elección popular.", "Solo pueden votar vestidos de civil.", "No tienen prohibiciones."),
            correctOptionIndex = 1,
            explanation = "El Art. 82 de la Constitución de la República prohíbe expresamente a los ministros de cultos religiosos hacer propaganda política y pertenecer a partidos políticos.",
            normativeReference = "Constitución de la República Art. 82 / Código Electoral Art. 184",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Art. 82",
            sourcePage = 17,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 41
        ExamQuestion(
            id = "json_q41",
            category = "Procesos Electorales",
            questionText = "¿A qué hora exacta se debe abrir el centro de votación para la entrada general de la ciudadanía?",
            options = listOf("A las 6:00 AM.", "A las 7:00 AM.", "A las 8:00 AM.", "A las 6:30 AM."),
            correctOptionIndex = 1,
            explanation = "El Art. 190 del Código Electoral dice que las JRV se instalan a las seis horas para que la votación comience a las siete horas (7:00 a. m.).",
            normativeReference = "Código Electoral Art. 190",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 190",
            sourcePage = 72,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 42
        ExamQuestion(
            id = "json_q42",
            category = "Procesos Electorales",
            questionText = "¿A qué hora se declara oficialmente cerrado el proceso de votación e ingreso de electores?",
            options = listOf("A las 4:00 PM.", "A las 5:00 PM.", "A las 6:00 PM.", "A las 7:00 PM."),
            correctOptionIndex = 1,
            explanation = "A las 17:00 horas (5:00 PM) se cierran las puertas del centro comicial, permitiendo el sufragio únicamente a quienes ya estén en la fila interna.",
            normativeReference = "Código Electoral Art. 198",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 198",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 43
        ExamQuestion(
            id = "json_q43",
            category = "Procesos Electorales",
            questionText = "Si a las 5:00 PM aún hay ciudadanos formados DENTRO de la fila del centro de votación, ¿qué se debe hacer?",
            options = listOf("Cerrarles la puerta y no dejarlos votar.", "Permitirles votar hasta que el último ciudadano que estaba dentro del centro a las 5:00 PM ejerza su derecho.", "Llamar a la PNC para desalojarlos.", "Hacer un sorteo."),
            correctOptionIndex = 1,
            explanation = "La votación termina a las 17:00 horas (Art. 198). Según el instructivo 2027, votan quienes ya estaban en la fila al anunciarse el cierre; quienes lleguen después ya no pueden votar.",
            normativeReference = "Código Electoral Art. 198 / Instructivo JRV 2027",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 198",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 44
        ExamQuestion(
            id = "json_q44",
            category = "Procesos Electorales",
            questionText = "Durante la fase de instalación (6:00 AM - 7:00 AM), ¿cuál es el primer paso operativo que realiza la JRV?",
            options = listOf("Contar los votos de la urna.", "Verificar el contenido del paquete electoral, contar papeletas en blanco y completar el Acta de Instalación.", "Abrir las urnas para el público.", "Comer desayuno."),
            correctOptionIndex = 1,
            explanation = "La JRV debe cotejar inventario, verificar sellos, contar papeletas asignadas y firmar el Acta de Instalación antes de recibir votos.",
            normativeReference = "Código Electoral Arts. 190 y 192",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 192",
            sourcePage = 73,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 45
        ExamQuestion(
            id = "json_q45",
            category = "Procesos Electorales",
            questionText = "¿Quién solicita el DUI al votante y verifica que su fotografía y datos coincidan con el padrón de búsqueda?",
            options = listOf("El secretario.", "El presidente de la JRV.", "El tercer vocal.", "Un vigilante de partido."),
            correctOptionIndex = 1,
            explanation = "Según el instructivo 2027 (pasos 1 a 3) y el Art. 196, el presidente solicita el DUI, verifica que la foto y los datos coincidan con el padrón de búsqueda y que no haya marca de tinta, y sella el nombre del votante.",
            normativeReference = "Instructivo JRV 2027 / Código Electoral Art. 196",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Procedimiento para la emisión del voto",
            sourcePage = 21,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 46
        ExamQuestion(
            id = "json_q46",
            category = "Procesos Electorales",
            questionText = "Antes de entregar las papeletas al ciudadano para que pase al estrado secreto, ¿qué firma/sello debe llevar la papeleta?",
            options = listOf("La firma del elector.", "El sello oficial de la JRV y la firma del miembro designado (Secretario) en el reverso.", "El sello de la alcaldía municipal.", "La firma del vigilante de partido."),
            correctOptionIndex = 1,
            explanation = "Sin la firma del Secretario y el sello reglamentario al reverso, la papeleta no posee validez legal al momento del escrutinio.",
            normativeReference = "Código Electoral Art. 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 47
        ExamQuestion(
            id = "json_q47",
            category = "Procesos Electorales",
            questionText = "Una vez que el elector deposita sus papeletas en las urnas correspondientes, ¿cuál es el último paso en la mesa?",
            options = listOf("Se le da un premio en efectivo.", "Se le hace una entrevista grabada.", "Se le acompaña hasta su casa.", "Firma o pone su huella en el padrón de firma, se le marca el dedo con tinta indeleble y se le devuelve el DUI."),
            correctOptionIndex = 3,
            explanation = "El Art. 197 dice que, después de votar, el votante firma o pone su huella en el padrón de firma, se le pone la marca indeleble (preferiblemente en el pulgar derecho) y se le devuelve su DUI.",
            normativeReference = "Código Electoral Art. 197 inc. final",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 197 inc. final",
            sourcePage = 75,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 48
        ExamQuestion(
            id = "json_q48",
            category = "Procesos Electorales",
            questionText = "¿En qué momento del día electoral se procede al inicio del Escrutinio de Mesa (conteo de votos)?",
            options = listOf("A las 12:00 del mediodía.", "Inmediatamente después de cerrar la votación a las 5:00 PM y atender al último votante de la fila.", "A las 8:00 PM.", "Al día siguiente por la mañana."),
            correctOptionIndex = 1,
            explanation = "El escrutinio preliminar es ininterrumpido y debe iniciar de inmediato tras declarar clausurada la fase de sufragio a las 17:00 horas.",
            normativeReference = "Código Electoral Arts. 198 y 200",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 200",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 49
        ExamQuestion(
            id = "json_q49",
            category = "Procesos Electorales",
            questionText = "Durante el conteo de votos en la mesa, ¿cuál es el orden correcto para clasificar las papeletas extraídas de la urna?",
            options = listOf("Votos válidos de cada contendiente, votos impugnados, votos nulos y abstenciones.", "Votos de amigos primero, los demás después.", "Solo se cuentan los votos del partido que preside la mesa.", "Se meten todos en una bolsa sin clasificar."),
            correctOptionIndex = 0,
            explanation = "El Art. 200 lit. b del Código Electoral manda abrir el depósito y separar y contar los votos a favor de cada contendiente, los impugnados, los nulos y las abstenciones.",
            normativeReference = "Código Electoral Art. 200 lit. b",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 200 lit. b",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 50
        ExamQuestion(
            id = "json_q50",
            category = "Procesos Electorales",
            questionText = "¿Qué define a un 'Voto Nulo' según la legislación electoral salvadoreña?",
            options = listOf("Cualquier voto a favor de la oposición.", "Por ejemplo, cuando se marcan dos o más banderas de partidos no coaligados, la papeleta está mutilada en lo esencial o tiene palabras o figuras obscenas.", "Un voto con tinta de color azul.", "Una papeleta doblada en cuatro partes."),
            correctOptionIndex = 1,
            explanation = "El Art. 207 del Código Electoral enumera las causas de nulidad, entre ellas marcar dos o más banderas de partidos no coaligados, la papeleta mutilada en lo esencial y la que contiene palabras o figuras obscenas.",
            normativeReference = "Código Electoral Art. 207",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 207",
            sourcePage = 80,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 51
        ExamQuestion(
            id = "json_q51",
            category = "Procesos Electorales",
            questionText = "¿Las papeletas sobrantes se cuentan como abstenciones?",
            options = listOf("Sí, todas las sobrantes son abstenciones.", "No: abstención es solo la papeleta depositada sin ninguna marca; las sobrantes nunca son abstenciones.", "Solo si sobran más de 100.", "Solo en la elección presidencial."),
            correctOptionIndex = 1,
            explanation = "El Art. 203 del Código Electoral dice que son abstenciones las papeletas depositadas sin marca alguna y que en ningún caso las sobrantes se tomarán como abstenciones.",
            normativeReference = "Código Electoral Art. 203",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 203",
            sourcePage = 79,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 52
        ExamQuestion(
            id = "json_q52",
            category = "Procesos Electorales",
            questionText = "¿Qué es un 'Voto Impugnado'?",
            options = listOf("Un voto cuya validez se reclama y en el que no se puede determinar con claridad la intención del votante; lo resuelve el TSE en el escrutinio final.", "Un voto comprado en la calle.", "Un voto de un ciudadano extranjero.", "Un voto con crayón rojo."),
            correctOptionIndex = 0,
            explanation = "El Art. 206 define el voto impugnado como aquel cuya validez se reclama y en el que no se puede determinar con claridad la intención del votante; el TSE resuelve su validez en el escrutinio final (Art. 215).",
            normativeReference = "Código Electoral Arts. 206 y 215",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 206",
            sourcePage = 80,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 53
        ExamQuestion(
            id = "json_q53",
            category = "Procesos Electorales",
            questionText = "¿Qué se hace con las papeletas inutilizadas o no utilizadas (sobrantes) al cerrar la votación a las 5:00 PM?",
            options = listOf("Se regalan a los observadores.", "Se cuentan, se inutilizan mediante el procedimiento oficial (trazo/corte) y se empacan en el sobre de papeletas no usadas.", "Se tiran a la basura escolar.", "Se queman en el patio."),
            correctOptionIndex = 1,
            explanation = "El primer paso del cierre es el recuento y anulación física de las papeletas sobrantes para evitar cualquier inserción fraudulenta en la urna.",
            normativeReference = "Código Electoral Art. 200 lit. a",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 200 lit. a",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 54
        ExamQuestion(
            id = "json_q54",
            category = "Procesos Electorales",
            questionText = "Según el Art. 209, ¿quién entrega el acta original de cierre y escrutinio y a quién?",
            options = listOf("Un vigilante, a la sede de su partido.", "El presidente de la JRV, a la persona designada por el TSE para transmitirla.", "El tercer vocal, a la PNC.", "Cualquier miembro, al día siguiente en la alcaldía."),
            correctOptionIndex = 1,
            explanation = "El Art. 209 del Código Electoral manda que el presidente de la JRV entregue de inmediato el acta original a la persona designada por el Tribunal, quien la transmite por los medios que el TSE establezca.",
            normativeReference = "Código Electoral Art. 209",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 209",
            sourcePage = 81,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 55
        ExamQuestion(
            id = "json_q55",
            category = "Procesos Electorales",
            questionText = "¿Qué procedimiento se realiza si el número de papeletas en la urna supera al número de electores que firmaron el padrón?",
            options = listOf("Recontar a la vista de los vigilantes y, si la diferencia persiste, hacerla constar exactamente en el acta como incidente.", "Se descartan papeletas al azar.", "Se anula la elección en todo el país.", "Se oculta la información a los fiscales."),
            correctOptionIndex = 0,
            explanation = "El Art. 202 manda anotar en el acta el número de votantes del padrón de firmas, las papeletas faltantes y los incidentes del conteo. Una diferencia nunca se corrige a la fuerza: se recuenta y se deja constancia.",
            normativeReference = "Código Electoral Art. 202",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 202 lit. l",
            sourcePage = 78,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 56
        ExamQuestion(
            id = "json_q56",
            category = "Procesos Electorales",
            questionText = "¿Qué contiene el Paquete Electoral que se devuelve al terminar el escrutinio?",
            options = listOf("Las papeletas ordenadas y separadas por elección, junto con todas las actas.", "Solo basura y vasos de café.", "Las pertenencias personales de los miembros.", "Piedras de contrapeso."),
            correctOptionIndex = 0,
            explanation = "El Art. 210 del Código Electoral dice que las papeletas, ordenadas y separadas según la elección, se empacan y se entregan personalmente a la JEM junto con todas las actas, con acta de entrega por duplicado.",
            normativeReference = "Código Electoral Art. 210",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 210",
            sourcePage = 82,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 57
        ExamQuestion(
            id = "json_q57",
            category = "Procesos Electorales",
            questionText = "Según el Art. 209 del Código Electoral, ¿a quién corresponde la primera copia del acta de cierre y escrutinio?",
            options = listOf("A la Junta Electoral Departamental.", "A la Fiscalía General de la República.", "Al partido con más votos.", "Al presidente de la JRV."),
            correctOptionIndex = 0,
            explanation = "El Art. 209 distribuye el acta así: el original para el TSE, la primera copia para la JED, la segunda para la FGR y las siguientes para los partidos, la JEM y la Junta de Vigilancia Electoral.",
            normativeReference = "Código Electoral Art. 209",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 209",
            sourcePage = 81,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 58
        ExamQuestion(
            id = "json_q58",
            category = "Procesos Electorales",
            questionText = "Según el instructivo 2027, ¿de qué color es la franja de la copia del acta para la Junta Electoral Municipal (JEM)?",
            options = listOf("Verde.", "Gris.", "Amarillo.", "Rosado."),
            correctOptionIndex = 2,
            explanation = "El instructivo 2027 asigna colores a las copias: JED rosado, FGR verde, partidos y JVE gris, y JEM amarillo.",
            normativeReference = "Instructivo JRV 2027, Copias del acta de cierre y escrutinio",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Copias del acta de cierre y escrutinio",
            sourcePage = 56,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 59
        ExamQuestion(
            id = "json_q59",
            category = "Procesos Electorales",
            questionText = "Según el instructivo 2027, ¿quién introduce la información en el Sistema de Escrutinio Preliminar (SEP) durante el escrutinio?",
            options = listOf("El presidente.", "Un vigilante de partido.", "El secretario.", "El delegado de la PNC."),
            correctOptionIndex = 2,
            explanation = "En la tabla de funciones del instructivo 2027, el secretario es quien introduce la información en el SEP durante el escrutinio preliminar.",
            normativeReference = "Instructivo JRV 2027, Función de cada integrante de la JRV",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Función de cada integrante de la JRV",
            sourcePage = 8,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 60
        ExamQuestion(
            id = "json_q60",
            category = "Procesos Electorales",
            questionText = "Según el Art. 202, ¿qué debe constar en el acta de cierre y escrutinio preliminar?",
            options = listOf("Solo el nombre del ganador.", "Entre otros: papeletas recibidas y entregadas, votos de cada partido, nulos, abstenciones, impugnados, inutilizadas, sobrantes, faltantes e incidentes.", "Solo las firmas de los vigilantes.", "El número de personas en la fila a las 5:00 p. m."),
            correctOptionIndex = 1,
            explanation = "El Art. 202 del Código Electoral enumera el contenido del acta: papeletas recibidas y entregadas, votos válidos por partido, nulos, abstenciones, impugnados, inutilizadas, sobrantes, faltantes, votantes del padrón de firmas e incidentes.",
            normativeReference = "Código Electoral Art. 202",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 202",
            sourcePage = 78,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 61
        ExamQuestion(
            id = "json_q61",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un votante se presenta con su DUI vencido. ¿Qué DEBE HACER la JRV según las disposiciones legales?",
            options = listOf("Aplicar la indicación oficial del TSE o la JEM para esa elección; si no hay disposición especial, rige la regla del DUI vigente.", "Dejarlo votar siempre sin importar la ley.", "Romperle el DUI.", "Pedirle dinero para dejarlo votar."),
            correctOptionIndex = 0,
            explanation = "El Art. 31 exige DUI vigente. Antes de cada elección el TSE indica cómo proceder con los DUI vencidos; la JRV consulta a la JEM y aplica la misma regla a todos los votantes.",
            normativeReference = "Código Electoral Art. 31",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 31",
            sourcePage = 13,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 62
        ExamQuestion(
            id = "json_q62",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un votante llega con camiseta de un partido político. ¿Qué debe hacer la JRV?",
            options = listOf("Negarle el voto hasta que se cambie.", "Obligarlo a quitarse la camiseta.", "Dejarlo votar: la ropa no es causa para negar el voto; solo se le pide que no haga propaganda dentro del centro.", "Retenerle el DUI hasta el cierre."),
            correctOptionIndex = 2,
            explanation = "Las causas para negar el voto son solo las del Art. 196. El Art. 177 prohíbe distintivos solo a los miembros de la JRV; al votante solo se le pide no hacer propaganda dentro del centro (Art. 175).",
            normativeReference = "Código Electoral Arts. 175, 177 y 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 63
        ExamQuestion(
            id = "json_q63",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: El nombre del elector no aparece en el padrón de la JRV pero insiste en votar en esa mesa. ¿Qué se debe hacer?",
            options = listOf("Anotarlo a mano al final del padrón y darle papeletas.", "Quitarle el DUI.", "Hacerlo votar en una hoja en blanco.", "No puede votar en esa JRV: se le orienta a verificar dónde le corresponde y se anota en «ciudadanos que no pudieron votar»."),
            correctOptionIndex = 3,
            explanation = "El Art. 196 lit. e permite denegar el voto cuando el nombre no está en el padrón; se hace constar y se informa a la JEM. El instructivo 2027 indica anotarlo en «ciudadanos que no pudieron votar».",
            normativeReference = "Código Electoral Art. 196 lit. e",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196 lit. e",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 64
        ExamQuestion(
            id = "json_q64",
            category = "Situaciones en Centro de Voto",
            questionText = "¿Puede un vigilante de partido pedir que el votante se identifique con su DUI?",
            options = listOf("No, nunca.", "Sí: el votante se identifica ante la JRV y ante los representantes de los partidos que lo exijan.", "Solo si el presidente lo autoriza por escrito.", "Solo después del mediodía."),
            correctOptionIndex = 1,
            explanation = "El Art. 196 del Código Electoral dice que todo votante se identifica con su DUI ante la JRV y ante los representantes de los partidos o coaliciones que lo exijan.",
            normativeReference = "Código Electoral Art. 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 65
        ExamQuestion(
            id = "json_q65",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un elector daña involuntariamente su papeleta al doblarla antes de marcarla y pide otra. ¿Qué debe hacer la JRV?",
            options = listOf("Negarle el voto y expulsarlo.", "Recibir la papeleta dañada, marcarla como 'Inutilizada por el elector', guardarla en el sobre respectivo y entregarle una nueva papeleta única.", "Cobrarle \$10 por la papeleta rota.", "Dejar que vote con dos papeletas a la vez."),
            correctOptionIndex = 1,
            explanation = "El Art. 196 dice que la papeleta que se dañe o inutilice en el proceso debe reponerse inmediatamente; las inutilizadas se cuentan y anotan en el acta (Arts. 200 y 204).",
            normativeReference = "Código Electoral Arts. 196 y 204",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 66
        ExamQuestion(
            id = "json_q66",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Se detecta que un elector intentó depositar dos papeletas en lugar de una. ¿Qué NO DEBE HACER la JRV ante este presunto fraude?",
            options = listOf("Ocultar la situación y dejar que introduzca ambas papeletas.", "Detener el depósito del voto anómalo.", "Retener el DUI y notificar de inmediato al delegado de la FGR y a la PNC.", "Asentar el hecho circunstanciado en el acta de incidentes."),
            correctOptionIndex = 0,
            explanation = "El Art. 197 dice que a cada ciudadano le corresponde únicamente un voto. Permitir un doble voto es ilegal; el hecho se detiene y se hace constar en el acta como incidente.",
            normativeReference = "Código Electoral Art. 197",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 197",
            sourcePage = 75,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 67
        ExamQuestion(
            id = "json_q67",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Llega a votar una persona en silla de ruedas. Según el instructivo 2027, ¿qué hace el tercer vocal?",
            options = listOf("Le pide que regrese más tarde.", "Le da prioridad en la fila y le indica el anaquel doble con repisa en dos niveles (o el anaquel de mesa).", "Le pide a un familiar que vote por ella.", "La envía a otra JRV del primer piso."),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 (Caso 4) indica que el tercer vocal da prioridad en la fila a la persona en silla de ruedas y le indica el anaquel doble con repisa en dos niveles; si no hay, se ofrece el anaquel de mesa.",
            normativeReference = "Instructivo JRV 2027, Caso 4: personas en silla de ruedas",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Caso 4: personas en silla de ruedas",
            sourcePage = 25,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 68
        ExamQuestion(
            id = "json_q68",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Se desata una discusión acalorada entre votantes en la fila fuera de la JRV. ¿Qué NO DEBE HACER el Presidente de la mesa?",
            options = listOf("Salir de la JRV con las papeletas y la urna para discutir en la fila.", "Solicitar el apoyo inmediato del personal de seguridad de la PNC destacado en el pasillo.", "Llamar a la calma y mantener la custodia permanente de los materiales electorales.", "Continuar atendiendo a los votantes en la mesa si el ambiente lo permite."),
            correctOptionIndex = 0,
            explanation = "La JRV nunca abandona ni saca el material electoral. Si hay desorden, pide apoyo a la PNC, que concurre cuando la requieren los organismos electorales (Art. 290), e informa a la JEM.",
            normativeReference = "Código Electoral Art. 290",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 290",
            sourcePage = 108,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 69
        ExamQuestion(
            id = "json_q69",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: A las 12:00 PM se acaba la tinta indeleble en la mesa. ¿Qué procede?",
            options = listOf("Usar marcador permanente común de oficina.", "Notificar inmediatamente a la Junta Electoral Municipal (JEM) / TSE para que provean un frasco oficial de repuesto antes de seguir entintando.", "Dejar de poner tinta a los siguientes 100 votantes.", "Usar café soluble."),
            correctOptionIndex = 1,
            explanation = "La marca de tinta es obligatoria (Art. 197). Si se acaba, se avisa de inmediato a la JEM o sus delegados para que repongan el material y se anota en el acta.",
            normativeReference = "Código Electoral Arts. 98 y 197",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 98 lit. f",
            sourcePage = 39,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 70
        ExamQuestion(
            id = "json_q70",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un votante se niega a mancharse el dedo con tinta indeleble tras haber votado. ¿Qué NO DEBE HACER la JRV?",
            options = listOf("Explicarle que la marca de tinta es obligatoria.", "Hacer constar la negativa en el acta.", "Consultar de inmediato a la JEM o sus delegados.", "Devolverle el DUI y dejarlo marchar sin registrar el suceso en ninguna parte."),
            correctOptionIndex = 3,
            explanation = "La ley ordena poner la marca indeleble a todo votante (Art. 197). Si se niega, no se le fuerza: se explica, se hace constar en el acta y se consulta a la JEM, que puede sancionar (Art. 243).",
            normativeReference = "Código Electoral Arts. 197 y 243",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 197",
            sourcePage = 75,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 71
        ExamQuestion(
            id = "json_q71",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Se descubre a una persona fotografiando su papeleta marcada dentro de la cabina de votación. ¿Qué procede?",
            options = listOf("Felicitarlo y pedirle que comparta la foto.", "Borrarle todas las fotos familiares del teléfono.", "Quitarle el teléfono y quedárselo.", "Indicarle que está prohibido y que guarde el teléfono; si se sospecha compra o coacción del voto, informar a la JEM y a la FGR."),
            correctOptionIndex = 3,
            explanation = "Está prohibido usar celulares o cámaras al votar (instructivo 2027). La JRV no puede retener ni revisar el teléfono; si sospecha un voto comprado o coaccionado, informa a la JEM y a la FGR.",
            normativeReference = "Instructivo JRV 2027 / Constitución Art. 78",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Generalidades del evento electoral",
            sourcePage = 20,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 72
        ExamQuestion(
            id = "json_q72",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un vigilante de partido quiere revisar por la fuerza el reverso de las papeletas mientras el ciudadano está marcando. ¿Qué NO DEBE HACER la JRV?",
            options = listOf("Permitirle al vigilante invadir la privacidad o acercarse al estrado secreto.", "Ordenar al vigilante que permanezca en su asiento asignado.", "Hacer respetar la distancia mínima de secrecía del voto.", "Llamar a la seguridad si el vigilante desobedece."),
            correctOptionIndex = 0,
            explanation = "El voto es secreto (Art. 78 de la Constitución) y la JRV debe velar por que se emita de forma secreta (Art. 196). Nadie puede acercarse al anaquel mientras el votante marca.",
            normativeReference = "Constitución Art. 78 / Código Electoral Art. 196",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 73
        ExamQuestion(
            id = "json_q73",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Durante el escrutinio se va la luz o falla el internet del kit de transmisión (SEP). ¿Qué debe hacer la JRV?",
            options = listOf("Detener el conteo y llevarse las actas a otro lugar con señal.", "Seguir contando voto por voto, pedir asistencia al técnico de transmisión del TSE o a la JEM y anotar la falla.", "Repetir el conteo desde cero.", "Declarar desierta la mesa electoral."),
            correctOptionIndex = 1,
            explanation = "El escrutinio no se detiene. El kit trae una UPS para mantener el equipo encendido y, si falla el internet, el SEP habilita el envío al terminar. Ante fallas se pide asistencia al técnico del TSE o a la JEM.",
            normativeReference = "Instructivo JRV 2027 (SEP) / Código Electoral Art. 200",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Escrutinio preliminar: Sistema de Escrutinio Preliminar (SEP)",
            sourcePage = 33,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 74
        ExamQuestion(
            id = "json_q74",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Hay un error en la suma de votos en la borrador de escrutinio al finalizar la noche. ¿Qué NO DEBE HACER la JRV?",
            options = listOf("Alterar o inventar números al azar en el Acta Definitiva para que 'cuadre' de cualquier forma.", "Volver a contar físicamente las papeletas agrupadas por montones.", "Verificar las operaciones aritméticas en la hoja auxiliar con calma.", "Pedir asesoría al facilitador del TSE si hay dudas de sumatoria."),
            correctOptionIndex = 0,
            explanation = "Falsificar datos en el acta de escrutinio constituye delito electoral de falsedad documental; la sumatoria debe reflejar exactamente el recuento físico real.",
            normativeReference = "Código Electoral Art. 202",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 202",
            sourcePage = 78,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 75
        ExamQuestion(
            id = "json_q75",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Llega a votar una persona en evidente estado de ebriedad, pero se identifica y no altera el orden. ¿Qué hace la JRV?",
            options = listOf("Le niega el voto por la Ley Seca.", "Llama a la PNC para que la saque.", "La atiende con calma: la ebriedad ya no es causa para negar el voto; solo se niega por las causas del Art. 196.", "Le retiene el DUI hasta el lunes."),
            correctOptionIndex = 2,
            explanation = "El instructivo 2027 ya no incluye la ebriedad entre las causas para denegar el voto. Si la persona altera el orden, se pide apoyo a la JEM y, si es necesario, a la PNC.",
            normativeReference = "Código Electoral Art. 196 / Instructivo JRV 2027",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Denegación de voto",
            sourcePage = 27,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 76
        ExamQuestion(
            id = "json_q76",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Falta el sello oficial de la JRV en el paquete entregado a las 6:00 AM. ¿Qué debe hacer la mesa?",
            options = listOf("Fabricar un sello con una papa o borrador.", "Reportar el hallazgo de inmediato a la JEM para que suministren el sello oficial correspondiente antes de las 7:00 AM.", "Empezar a votar sin sellar ninguna papeleta.", "Irse a casa."),
            correctOptionIndex = 1,
            explanation = "El secretario verifica el paquete con la hoja de contenido. Si falta material, se informa de inmediato a la JEM o sus delegados y se hace constar en el acta de instalación.",
            normativeReference = "Instructivo JRV 2027, Paso 3: Verificación del contenido del paquete",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Paso 3: Verificación del contenido del paquete",
            sourcePage = 15,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 77
        ExamQuestion(
            id = "json_q77",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un observador internacional solicita ver el padrón electoral de la mesa. ¿Cuál es el procedimiento adecuado?",
            options = listOf("Agredirlo verbalmente.", "Permitirle la observación visual a una distancia adecuada sin interrumpir la fluidez del flujo de electores ni manipular los documentos originales.", "Entregarle el padrón original para que se lo lleve.", "Prohibirle la entrada al centro de votación."),
            correctOptionIndex = 1,
            explanation = "Según el instructivo 2027, los observadores electorales acreditados por el TSE únicamente observan y documentan el proceso; no pueden intervenir ni tomar decisiones dentro de la elección.",
            normativeReference = "Instructivo JRV 2027, Generalidades: Observador electoral",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Generalidades: Observador electoral",
            sourcePage = 12,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 78
        ExamQuestion(
            id = "json_q78",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Se presenta un elector que ya tiene un dedo manchado con tinta indeleble. ¿Qué NO DEBE HACER la JRV?",
            options = listOf("Permitirle emitir un segundo voto.", "Revisar cuidadosamente el dedo y corroborar en el padrón.", "Negarle la entrega de papeletas por presentar marca de votación previa.", "Llamar a la FGR para que investigue posible intento de doble voto."),
            correctOptionIndex = 0,
            explanation = "El Art. 196 lit. d permite denegar el voto a quien tenga los dedos u otra parte del cuerpo manchados con la marca del proceso electoral, informando a la JEM y a la FGR.",
            normativeReference = "Código Electoral Art. 196 lit. d",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 196 lit. d",
            sourcePage = 74,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 79
        ExamQuestion(
            id = "json_q79",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un miembro de la JRV sufre un quebranto grave de salud a las 2:00 PM. ¿Cómo debe proceder la mesa?",
            options = listOf("Obligarlo a quedarse desmayado en la mesa.", "Brindarle asistencia médica, tramitar su retiro, incorporar al suplente acreditado y asentarlo en la hoja de incidentes.", "Clausurar definitivamente la JRV.", "Llamar a un familiar del enfermo sin credencial."),
            correctOptionIndex = 1,
            explanation = "Por razones de fuerza mayor o salud, el miembro es relevado por el suplente oficial, registrando la hora y motivo exacto en el acta de incidencias.",
            normativeReference = "Código Electoral Arts. 100 y 198",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 100",
            sourcePage = 41,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 80
        ExamQuestion(
            id = "json_q80",
            category = "Situaciones en Centro de Voto",
            questionText = "SITUACIÓN: Un medio de comunicación intenta transmitir en vivo enfocado de cerca la marca que hace un ciudadano dentro de la cabina. ¿Qué NO DEBE HACER la JRV?",
            options = listOf("Permitir que la prensa filme dentro del estrado violando el secreto del voto.", "Hacer respetar el perímetro de secrecía garantizado por la Constitución.", "Permitir tomas generales del recinto sin enfocar papeletas marcadas.", "Pedir amablemente a los camarógrafos que retrocedan."),
            correctOptionIndex = 0,
            explanation = "La libertad de prensa no puede sobrepasar la garantía constitucional de secrecía del voto del ciudadano.",
            normativeReference = "Constitución de la República Art. 78 / Código Electoral Art. 196",
            sourceDocument = "Constitución de la República de El Salvador (1983)",
            sourceArticle = "Art. 78",
            sourcePage = 16,
            sourceDocumentId = "constitucion_republica_1983"
        ),
        // Pregunta JSON 81
        ExamQuestion(
            id = "json_q81",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Cuál es la duración exacta de la conocida 'Ley Seca' durante los procesos electorales en El Salvador?",
            options = listOf("Solo 12 horas.", "Tres días consecutivamente: el día anterior a la elección, el día de la votación y el día siguiente a la elección.", "Una semana completa.", "Solo el domingo durante las horas de votación."),
            correctOptionIndex = 1,
            explanation = "El Art. 284 del Código Electoral fija la prohibición de venta y consumo de licor durante 3 días completos (víspera, día de comicios y día posterior).",
            normativeReference = "Código Electoral Art. 284",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 284",
            sourcePage = 107,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 82
        ExamQuestion(
            id = "json_q82",
            category = "Ley Seca y Reglamentos",
            questionText = "¿A qué hora entra en vigor la Ley Seca previa al domingo de elecciones (suponiendo domingo de votación)?",
            options = listOf("A las 00:00 horas (medianoche) del día sábado.", "A las 6:00 PM del viernes.", "A las 7:00 AM del domingo.", "A las 12:00 PM del sábado."),
            correctOptionIndex = 0,
            explanation = "El Art. 284 prohíbe la venta, distribución y consumo de bebidas embriagantes durante todo el día anterior a la elección, el día de la votación y el siguiente.",
            normativeReference = "Código Electoral Art. 284",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 284",
            sourcePage = 107,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 83
        ExamQuestion(
            id = "json_q83",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Qué sanciones contempla el Código Electoral para los establecimientos o personas que violen la Ley Seca?",
            options = listOf("Cadena perpetua.", "Trabajo comunitario en la mesa electoral.", "Una multa, según el Art. 253 del Código Electoral.", "Ninguna penalización legal."),
            correctOptionIndex = 2,
            explanation = "El Art. 284 dice que los infractores de la Ley Seca serán sancionados de conformidad al Art. 253, que establece multas.",
            normativeReference = "Código Electoral Arts. 284 y 253",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 284",
            sourcePage = 107,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 84
        ExamQuestion(
            id = "json_q84",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Qué es el período de 'Silencio Electoral'?",
            options = listOf("Un período de 3 días antes de las elecciones donde queda totalmente prohibida la propaganda partidaria en medios y lugares públicos.", "Un minuto de silencio por los héroes patrios.", "La hora en que no se puede hablar en la JRV.", "El tiempo en que se cuentan los votos."),
            correctOptionIndex = 0,
            explanation = "El Art. 175 del Código Electoral manda el cese de toda campaña o propaganda proselitista 3 días antes de la fecha fijada para las elecciones.",
            normativeReference = "Código Electoral Art. 175",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 175",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 85
        ExamQuestion(
            id = "json_q85",
            category = "Ley Seca y Reglamentos",
            questionText = "Durante los días de Silencio Electoral, ¿está permitido realizar mítines, manifestaciones o perifoneo partidario?",
            options = listOf("Sí, si es en colonias privadas.", "No, queda absolutamente vedada toda actividad proselitista en cualquier espacio público o medio masivo.", "Solo los partidos pequeños pueden.", "Solo de noche."),
            correctOptionIndex = 1,
            explanation = "La veda electoral rige con carácter general en todo el territorio nacional para permitir la reflexión libre de la ciudadanía.",
            normativeReference = "Código Electoral Art. 175",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 175",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 86
        ExamQuestion(
            id = "json_q86",
            category = "Ley Seca y Reglamentos",
            questionText = "¿A qué hora deben estar constituidos los miembros de JRV en el recinto el día de la elección?",
            options = listOf("A las 5:00 AM.", "A las 6:00 AM.", "A las 7:00 AM.", "A las 6:45 AM."),
            correctOptionIndex = 1,
            explanation = "La hora reglamentaria establecida en el Art. 190 del Código Electoral son las 6:00 horas.",
            normativeReference = "Código Electoral Art. 190",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 190",
            sourcePage = 72,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 87
        ExamQuestion(
            id = "json_q87",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Cuál es el horario legal de atención al público para la emisión del voto presencial en los centros?",
            options = listOf("De 8:00 AM a 4:00 PM.", "De 7:00 AM a 5:00 PM.", "De 6:00 AM a 6:00 PM.", "De 7:00 AM a 7:00 PM."),
            correctOptionIndex = 1,
            explanation = "El horario oficial e improrrogable de apertura y cierre de urnas es de siete a diecisiete horas (7:00 AM a 5:00 PM).",
            normativeReference = "Código Electoral Arts. 190 y 198",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 198",
            sourcePage = 76,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 88
        ExamQuestion(
            id = "json_q88",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Qué sucede si un medio de televisión difunde encuestas o proyecciones a 'boca de urna' a la 1:00 PM del día de comicios?",
            options = listOf("Recibe un premio periodístico.", "No pasa nada.", "Infringe el Art. 176: desde 15 días antes y hasta que los resultados queden firmes no se pueden difundir encuestas ni proyecciones.", "Le dan una felicitación del TSE."),
            correctOptionIndex = 2,
            explanation = "El Art. 176 del Código Electoral prohíbe publicar o difundir encuestas o proyecciones desde quince días antes de la elección hasta que se declaren firmes los resultados; se sanciona según el Art. 245.",
            normativeReference = "Código Electoral Art. 176",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 176",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 89
        ExamQuestion(
            id = "json_q89",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Se permite la venta de bebidas alcohólicas en hoteles o restaurantes turísticos durante la Ley Seca?",
            options = listOf("Sí, si pagan un impuesto especial.", "No, la prohibición de venta y consumo aplica de forma pareja en todo el territorio nacional sin excepciones.", "Solo a turistas con pasaporte extranjero.", "Solo después de las 8:00 PM."),
            correctOptionIndex = 1,
            explanation = "La Ley Seca no contempla fueros ni excepciones para comercios turísticos, restaurantes o clubes privados.",
            normativeReference = "Código Electoral Art. 284",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 284",
            sourcePage = 107,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 90
        ExamQuestion(
            id = "json_q90",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Cuántos votos corresponden a cada ciudadano por cada tipo de elección?",
            options = listOf("Uno.", "Dos, si vive en otro municipio.", "Tres.", "Los que quiera, si llega temprano."),
            correctOptionIndex = 0,
            explanation = "El Art. 197 del Código Electoral y el instructivo 2027 indican que a cada ciudadano le corresponde únicamente un voto por cada tipo de elección.",
            normativeReference = "Código Electoral Art. 197 / Instructivo JRV 2027",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Generalidades del evento electoral",
            sourcePage = 20,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 91
        ExamQuestion(
            id = "json_q91",
            category = "Ley Seca y Reglamentos",
            questionText = "Según el Art. 179 del Código Electoral, ¿dónde NO se puede colocar ni pintar propaganda política?",
            options = listOf("En las sedes de los partidos.", "En edificios y monumentos públicos, árboles, obras de arte, señales de tránsito y casas sin permiso del dueño.", "En los medios de comunicación durante la campaña.", "En ningún lugar del país."),
            correctOptionIndex = 1,
            explanation = "El Art. 179 prohíbe colocar o pintar propaganda política en edificios y monumentos públicos, árboles, obras de arte, señales de tránsito y en paredes de casas particulares sin autorización del propietario.",
            normativeReference = "Código Electoral Art. 179",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 179",
            sourcePage = 66,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 92
        ExamQuestion(
            id = "json_q92",
            category = "Ley Seca y Reglamentos",
            questionText = "Durante los treinta días anteriores a las elecciones, ¿qué no pueden publicar el Gobierno y los concejos municipales?",
            options = listOf("Avisos de emergencia.", "Contrataciones e inauguraciones de obras que hayan realizado o proyecten realizar.", "El horario de los centros de votación.", "Información sobre el DUI."),
            correctOptionIndex = 1,
            explanation = "El Art. 178 del Código Electoral prohíbe al Gobierno, los concejos municipales y las autónomas publicar contrataciones o inauguraciones de obras durante los treinta días anteriores a la elección.",
            normativeReference = "Código Electoral Art. 178",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 178",
            sourcePage = 66,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 93
        ExamQuestion(
            id = "json_q93",
            category = "Ley Seca y Reglamentos",
            questionText = "Si las elecciones son el domingo 4 de febrero, ¿cuándo finaliza formalmente la Ley Seca?",
            options = listOf("El domingo a las 5:00 PM.", "El lunes 5 de febrero a las 23:59 horas (11:59 PM).", "El martes a mediodía.", "El domingo a la medianoche."),
            correctOptionIndex = 1,
            explanation = "La prohibición abarca todo el día hábil siguiente a la votación, culminando a la medianoche del lunes.",
            normativeReference = "Código Electoral Art. 284",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 284",
            sourcePage = 107,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 94
        ExamQuestion(
            id = "json_q94",
            category = "Ley Seca y Reglamentos",
            questionText = "¿A quiénes se aplica la prohibición del Art. 177 de portar distintivos partidarios en el centro de votación?",
            options = listOf("A todos los votantes.", "Solo a los miembros propietarios y suplentes de la JRV.", "Solo a los vigilantes de partido.", "A los agentes de la PNC."),
            correctOptionIndex = 1,
            explanation = "El Art. 177 aclara que la prohibición aplica única y exclusivamente a los miembros propietarios y suplentes de las JRV (presidente, secretario y vocales).",
            normativeReference = "Código Electoral Art. 177",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 177",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 95
        ExamQuestion(
            id = "json_q95",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Puede la Policía Nacional Civil ingresar armada a un aula de votación de una JRV sin llamamiento previo?",
            options = listOf("Sí, en cualquier momento que deseen.", "Solo si hay cámaras de TV.", "Tienen prohibido entrar a los centros de votación.", "Los agentes de la PNC concurren cuando los requieren los organismos electorales."),
            correctOptionIndex = 3,
            explanation = "El Art. 290 prohíbe portar armas donde se vota, salvo a los agentes de la PNC encargados del orden, que concurren cuando los requieren los organismos electorales.",
            normativeReference = "Código Electoral Art. 290",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 290",
            sourcePage = 108,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 96
        ExamQuestion(
            id = "json_q96",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Qué vigencia debe tener el Documento Único de Identidad (DUI) para votar, salvo decreto legislativo en contrario?",
            options = listOf("Puede tener 20 años de vencido.", "Debe estar vigente a la fecha del evento electoral, salvo norma especial de prórroga aprobada por la Asamblea Legislativa.", "Solo importa que se vea la foto.", "No se necesita DUI."),
            correctOptionIndex = 1,
            explanation = "La regla general del Art. 31 del Código Electoral exige DUI vigente; solo decretos legislativos de excepción habilitan DUIs vencidos para comicios puntuales.",
            normativeReference = "Código Electoral Art. 31",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 31",
            sourcePage = 13,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 97
        ExamQuestion(
            id = "json_q97",
            category = "Ley Seca y Reglamentos",
            questionText = "Según el instructivo 2027, ¿quiénes tienen prioridad en la fila para votar?",
            options = listOf("Solo los candidatos.", "Personas con discapacidad, adultos mayores, mujeres embarazadas y personas con bebé en brazos.", "Quienes lleguen en vehículo oficial.", "Nadie: todos hacen fila igual."),
            correctOptionIndex = 1,
            explanation = "El instructivo 2027 manda dar prioridad en la fila a personas con discapacidad, adultos mayores, personas con bebé en brazos y mujeres en evidente estado de embarazo.",
            normativeReference = "Instructivo JRV 2027, Caso 3: atención a personas con discapacidad",
            sourceDocument = "Instructivo para JRV · Elecciones 2027 (TSE)",
            sourceArticle = "Caso 3: atención a personas con discapacidad",
            sourcePage = 25,
            sourceDocumentId = "instructivo_jrv_tse"
        ),
        // Pregunta JSON 98
        ExamQuestion(
            id = "json_q98",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Con cuánto tiempo de antelación al día de las elecciones inicia el periodo del Silencio Electoral?",
            options = listOf("24 horas antes.", "72 horas antes (3 días completos antes del domingo).", "1 hora antes.", "1 mes antes."),
            correctOptionIndex = 1,
            explanation = "El Art. 175 del Código Electoral estipula taxativamente que la propaganda electoral se suspende 3 días (72 horas) antes del evento de votación.",
            normativeReference = "Código Electoral Art. 175",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 175",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 99
        ExamQuestion(
            id = "json_q99",
            category = "Ley Seca y Reglamentos",
            questionText = "¿Qué tipo de propaganda está prohibida el propio día de las elecciones?",
            options = listOf("Solo la propaganda radial.", "Toda forma de propaganda: vallas, altoparlantes, entrega de hojas volantes, banderas o movilizaciones de persuasión.", "Solo la de candidatos independientes.", "Ninguna."),
            correctOptionIndex = 1,
            explanation = "El día de la elección está prohibida toda manifestación, sonido o difusión de propaganda política electoral en todo el territorio de la República.",
            normativeReference = "Código Electoral Art. 175",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 175",
            sourcePage = 65,
            sourceDocumentId = "codigo_electoral_decreto_413"
        ),
        // Pregunta JSON 100
        ExamQuestion(
            id = "json_q100",
            category = "Ley Seca y Reglamentos",
            questionText = "A las 7:00 a. m., ¿quiénes votan primero en la JRV?",
            options = listOf("Los primeros ciudadanos de la fila.", "Los miembros de la JRV y sus vigilantes; se les retiene el DUI hasta el cierre.", "Los candidatos del municipio.", "Los observadores internacionales."),
            correctOptionIndex = 1,
            explanation = "El Art. 195 dice que a las siete horas la presidencia llama a los miembros y vigilantes para que voten y les retiene el DUI hasta el cierre; después anuncia el inicio de la votación.",
            normativeReference = "Código Electoral Art. 195",
            sourceDocument = "Código Electoral de El Salvador",
            sourceArticle = "Art. 195",
            sourcePage = 73,
            sourceDocumentId = "codigo_electoral_decreto_413"
        )
    )

    // =========================================================================
    // BANCO TOTAL INTEGRADO (125 PREGUNTAS = 25 PREVIAS + 100 NUEVAS)
    // =========================================================================
    val all125Questions: List<ExamQuestion> = initial25Questions + json100Questions

    /**
     * Selecciona 25 preguntas aleatorias del banco de 125 preguntas asegurando
     * no repetición y una distribución equilibrada de categorías temáticas.
     */
    fun getRandom25ExamQuestions(): List<ExamQuestion> {
        val grouped = all125Questions.groupBy { it.category }
        val selected = mutableListOf<ExamQuestion>()

        // Tomar de manera balanceada de cada categoría disponible
        val categories = grouped.keys.shuffled()
        val perCategoryTarget = (25 / categories.size.coerceAtLeast(1)).coerceAtLeast(1)

        for (cat in categories) {
            val list = grouped[cat]?.shuffled() ?: emptyList()
            selected.addAll(list.take(perCategoryTarget))
        }

        // Si faltan para llegar a 25, rellenar del resto no seleccionado
        if (selected.size < 25) {
            val remaining = (all125Questions - selected.toSet()).shuffled()
            selected.addAll(remaining.take(25 - selected.size))
        }

        // Si excede 25, recortar a exactamente 25
        return selected.shuffled().take(25)
    }
}
