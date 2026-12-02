package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.VoiceConversationState
import kotlinx.coroutines.delay

/**
 * Panel del dictado por voz, encima del campo de la consulta:
 * • PREPARING: «Preparando el micrófono…» (todavía no graba) + Cancelar.
 * • LISTENING: punto rojo + «Grabando» + tiempo + DETENER y CANCELAR. Las pausas no cortan la grabación.
 * • READY: el texto quedó en el campo para revisarlo + SEGUIR GRABANDO, ENVIAR y BORRAR.
 */
@Composable
fun PanelDictado(
    estado: VoiceConversationState,
    mensaje: String,
    onDetener: () -> Unit,
    onCancelar: () -> Unit,
    onSeguirGrabando: () -> Unit,
    onEnviar: () -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rojo = if (esTemaOscuro()) Color(0xFFFF8A80) else Color(0xFFB3261E)
    val acento = colorAcento()
    val fondoRojo = if (esTemaOscuro()) Color(0xFF3D1620) else Color(0xFFFDE7EA)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (estado == VoiceConversationState.LISTENING) fondoRojo else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (estado == VoiceConversationState.LISTENING) rojo.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth().padding(bottom = 6.dp).testTag("panel_dictado")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (estado) {
                VoiceConversationState.PREPARING -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Preparando el micrófono… espere un momento",
                            fontSize = 13.5.sp, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onCancelar, colors = ButtonDefaults.textButtonColors(contentColor = acento), modifier = Modifier.testTag("boton_cancelar_grabacion")) { Text("Cancelar", fontWeight = FontWeight.Bold) }
                    }
                }
                VoiceConversationState.LISTENING -> {
                    var segundos by remember { mutableIntStateOf(0) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(1000)
                            segundos++
                        }
                    }
                    val pulso = rememberInfiniteTransition(label = "grabando")
                    val opacidad by pulso.animateFloat(1f, 0.25f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "punto")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).alpha(opacidad).background(rojo, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text("Grabando", fontSize = 14.sp, fontWeight = FontWeight.Black, color = rojo)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "%d:%02d".format(segundos / 60, segundos % 60),
                            fontSize = 13.sp, fontWeight = FontWeight.Bold, color = rojo,
                            modifier = Modifier.testTag("tiempo_grabacion")
                        )
                    }
                    Text(mensaje, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onDetener,
                            colors = ButtonDefaults.buttonColors(containerColor = rojo, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("boton_detener")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Detener", fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                        OutlinedButton(
                            onClick = onCancelar,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = acento),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("boton_cancelar_grabacion")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cancelar")
                        }
                    }
                }
                VoiceConversationState.READY -> {
                    Text(
                        "Revise su pregunta en el campo (puede corregirla) y toque Enviar.",
                        fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onSeguirGrabando,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = acento),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("boton_seguir_grabando")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Seguir grabando", fontSize = 13.sp)
                        }
                        Button(
                            onClick = onEnviar,
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("boton_enviar_voz")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Enviar", fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                        TextButton(onClick = onBorrar, colors = ButtonDefaults.textButtonColors(contentColor = acento), modifier = Modifier.heightIn(min = 48.dp).testTag("boton_borrar_voz")) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Borrar lo grabado", modifier = Modifier.size(20.dp))
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}
