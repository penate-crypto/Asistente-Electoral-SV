package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.VoiceConversationState

/**
 * Barra de la consulta del asistente (campo de texto + botones), con dictado por voz como el de un dictador:
 *
 * • Normal: campo de texto, botón del MICRÓFONO y botón ENVIAR.
 * • Al tocar el micrófono se cierra el teclado, se ocultan el micrófono y Enviar, y queda UN SOLO botón:
 *   «Detener y enviar». Lo que se va diciendo aparece en el campo; las pausas no cortan.
 *   Al tocarlo se apaga el micrófono y la pregunta se envía sola.
 * • Mientras se prepara el micrófono, el mismo botón muestra un círculo de carga y al tocarlo se cancela.
 */
@Composable
fun BarraDeConsulta(
    texto: String,
    onTextoChange: (String) -> Unit,
    estadoVoz: VoiceConversationState,
    buscando: Boolean,
    onMicrofono: () -> Unit,
    onDetenerYEnviar: () -> Unit,
    onEnviarTexto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val teclado = LocalSoftwareKeyboardController.current
    val preparando = estadoVoz == VoiceConversationState.PREPARING
    val escuchando = estadoVoz == VoiceConversationState.LISTENING
    val enDictado = preparando || escuchando
    val rojo = if (esTemaOscuro()) Color(0xFFFF8A80) else Color(0xFFB3261E)
    val puedeEnviar = texto.isNotEmpty() && !buscando

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (escuchando) rojo.copy(alpha = 0.35f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Punto rojo pequeño que late mientras el micrófono escucha (única señal de que está grabando)
            if (escuchando) {
                val pulso = rememberInfiniteTransition(label = "escuchando")
                val opacidad by pulso.animateFloat(1f, 0.25f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "punto")
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(9.dp)
                        .alpha(opacidad)
                        .background(rojo, CircleShape)
                        .testTag("punto_escuchando")
                )
            }

            TextField(
                value = texto,
                onValueChange = { if (!enDictado) onTextoChange(it) },
                // Mientras se dicta, el campo solo muestra lo que se va entendiendo (no abre el teclado)
                readOnly = enDictado,
                placeholder = {
                    Text(
                        when {
                            preparando -> "Preparando el micrófono…"
                            escuchando -> "Escuchando… hable ahora"
                            else -> "Escribe tu consulta…"
                        },
                        fontSize = 13.sp
                    )
                },
                // Teclado normal de texto: permite el dictado por voz de Gboard (micrófono del teclado)
                // y la tecla «Enviar» del teclado envía la consulta.
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { if (!enDictado && puedeEnviar) onEnviarTexto() }
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 38.dp, max = 100.dp)
                    .testTag("query_input_field"),
                maxLines = 3,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = if (escuchando) rojo.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    unfocusedPlaceholderColor = if (escuchando) rojo.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            if (enDictado) {
                // UN SOLO BOTÓN mientras se dicta: «Detener y enviar» (o cancelar si el micrófono aún se prepara)
                IconButton(
                    onClick = onDetenerYEnviar,
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .testTag("boton_detener_y_enviar")
                ) {
                    if (preparando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Detener y enviar",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            } else {
                // Botón del MICRÓFONO
                IconButton(
                    onClick = {
                        // Al empezar a dictar se cierra el teclado
                        focusManager.clearFocus()
                        teclado?.hide()
                        onMicrofono()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = when (estadoVoz) {
                                VoiceConversationState.SPEAKING -> MaterialTheme.colorScheme.primaryContainer
                                VoiceConversationState.PROCESSING -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            },
                            shape = CircleShape
                        )
                        .testTag("microphone_button")
                ) {
                    Icon(
                        imageVector = when (estadoVoz) {
                            VoiceConversationState.SPEAKING -> Icons.Default.VolumeUp
                            VoiceConversationState.PROCESSING -> Icons.Default.HourglassEmpty
                            else -> Icons.Default.Mic
                        },
                        contentDescription = "Dictar pregunta por voz",
                        tint = when (estadoVoz) {
                            VoiceConversationState.SPEAKING -> MaterialTheme.colorScheme.primary
                            VoiceConversationState.PROCESSING -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Botón ENVIAR (consultas escritas)
                IconButton(
                    onClick = onEnviarTexto,
                    enabled = puedeEnviar,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = if (puedeEnviar) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            shape = CircleShape
                        )
                        .testTag("send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar consulta",
                        tint = if (puedeEnviar) MaterialTheme.colorScheme.onPrimary
                               else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
