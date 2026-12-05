package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private data class VideoCapacitacion(
    val id: String,
    val titulo: String,
    val subtitulo: String? = null,
    val duracion: String? = null,
    @DrawableRes val miniaturaRes: Int,
    val enlaceUrl: String
)

private data class CategoriaVideoteca(
    val id: String,
    val titulo: String,
    val videos: List<VideoCapacitacion>
)

private val categoriasVideoteca = listOf(
    CategoriaVideoteca(
        id = "cat_introduccion",
        titulo = "Sesión Introductoria",
        videos = listOf(
            VideoCapacitacion(
                id = "sesion_introductoria_jefes_supervisores",
                titulo = "Sesión Introductoria para Jefes de Centro y Supervisores",
                duracion = "16:18",
                miniaturaRes = R.drawable.miniatura_sesion_introductoria,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=1DfToCXaNsl6K8aYYlTA2YusyJmte1CJ4"
            )
        )
    ),
    CategoriaVideoteca(
        id = "cat_capacitacion_urnita",
        titulo = "Capacitación con Urnita",
        videos = listOf(
            VideoCapacitacion(
                id = "urnita_tutorial",
                titulo = "Tutorial",
                subtitulo = "Capacitación con Urnita",
                miniaturaRes = R.drawable.miniatura_tutorial_asistente_electoral,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=11DSvUft0C9BIPPu0BNNdj8sdhHtka5Po"
            ),
            VideoCapacitacion(
                id = "urnita_instalacion_jrv",
                titulo = "Instalación de la JRV",
                subtitulo = "Capacitación con Urnita",
                miniaturaRes = R.drawable.miniatura_instalacion_jrv,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=1KJ58IUuKPZtZdYZA_hqxLL99M_kIwPh7"
            ),
            VideoCapacitacion(
                id = "urnita_quien_es_quien",
                titulo = "Quién es quién",
                subtitulo = "Capacitación con Urnita",
                miniaturaRes = R.drawable.miniatura_quien_es_quien,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=1v3bzv-zX5ive8DT_q-AFUUGQavxUaBy-"
            ),
            VideoCapacitacion(
                id = "urnita_incidencias",
                titulo = "Incidencias",
                subtitulo = "Capacitación con Urnita",
                miniaturaRes = R.drawable.miniatura_incidencias,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=1xJHGtIVB911uRlR-3PvGg03QAequCq72"
            )
        )
    ),
    CategoriaVideoteca(
        id = "cat_funciones_jrv",
        titulo = "La JRV y sus funciones",
        videos = listOf(
            VideoCapacitacion(
                id = "jrv_presidente",
                titulo = "Presidente",
                subtitulo = "La JRV y sus funciones",
                miniaturaRes = R.drawable.miniatura_jrv_presidente,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=15XeZbmubYzab-viE9Se2FMGOO1iat7Ga"
            ),
            VideoCapacitacion(
                id = "jrv_secretario",
                titulo = "Secretario",
                subtitulo = "La JRV y sus funciones",
                miniaturaRes = R.drawable.miniatura_jrv_secretario,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=1nP_oxqCT_hwAwpR6f4QoyK8goqWu7m8-"
            ),
            VideoCapacitacion(
                id = "jrv_vocal_1",
                titulo = "Vocal 1",
                subtitulo = "La JRV y sus funciones",
                miniaturaRes = R.drawable.miniatura_jrv_vocal_1,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=18jlNC4poiVWv4HbpmngwE-206iwlRlTL"
            ),
            VideoCapacitacion(
                id = "jrv_vocal_2",
                titulo = "Vocal 2",
                subtitulo = "La JRV y sus funciones",
                miniaturaRes = R.drawable.miniatura_jrv_vocal_2,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=18KRrBGtuFDuPHgEuy0oAtTu84WxcsC22"
            ),
            VideoCapacitacion(
                id = "jrv_vocal_3",
                titulo = "Vocal 3",
                subtitulo = "La JRV y sus funciones",
                miniaturaRes = R.drawable.miniatura_jrv_vocal_3,
                enlaceUrl = "https://drive.google.com/uc?export=download&id=1DXP-1Aci6OL4Y2Kb6BPQfFmIbyNxJKtx"
            )
        )
    )
)

@Composable
fun VideotecaScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var videoSeleccionado by remember { mutableStateOf<VideoCapacitacion?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("videoteca_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        val anchoDisponible = minOf(maxWidth, 1120.dp)
        val anchoTarjetaCarrusel = if (anchoDisponible < 600.dp) {
            (anchoDisponible * 0.80f).coerceIn(256.dp, 336.dp)
        } else {
            328.dp
        }
        val anchoTarjetaUnica = (anchoDisponible - 32.dp).coerceAtMost(480.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item(key = "titulo_capacitaciones") {
                Text(
                    text = "Capacitaciones Electorales",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .testTag("videoteca_titulo_seccion")
                )
            }

            items(categoriasVideoteca, key = { it.id }) { categoria ->
                SeccionCarruselCategoria(
                    categoria = categoria,
                    anchoTarjeta = if (categoria.videos.size > 1) anchoTarjetaCarrusel else anchoTarjetaUnica,
                    onVideoClick = { videoSeleccionado = it }
                )
            }
        }
    }

    val videoActual = videoSeleccionado
    if (videoActual != null) {
        DialogoSalidaVideoExterno(
            video = videoActual,
            onDismiss = { videoSeleccionado = null },
            onConfirm = {
                val url = videoActual.enlaceUrl.trim()
                videoSeleccionado = null
                val abierto = runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }.isSuccess
                if (!abierto) {
                    Toast.makeText(
                        context,
                        "No se encontró una aplicación para abrir el enlace del video.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }
}

@Composable
private fun SeccionCarruselCategoria(
    categoria: CategoriaVideoteca,
    anchoTarjeta: Dp,
    onVideoClick: (VideoCapacitacion) -> Unit
) {
    val listState = rememberLazyListState()
    val snapFling = rememberSnapFlingBehavior(lazyListState = listState)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("videoteca_categoria_${categoria.id}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = categoria.titulo,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .testTag("videoteca_titulo_${categoria.id}")
            )

            if (categoria.videos.size > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${categoria.videos.size} videos · Desliza",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        LazyRow(
            state = listState,
            flingBehavior = snapFling,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("videoteca_carrusel_${categoria.id}")
        ) {
            items(categoria.videos, key = { it.id }) { video ->
                TarjetaVideoLimpia(
                    video = video,
                    modifier = Modifier.width(anchoTarjeta),
                    onClick = { onVideoClick(video) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaVideoLimpia(
    video: VideoCapacitacion,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val oscuro = esTemaOscuro()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (oscuro) 2.dp else 4.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (oscuro) 0.65f else 0.9f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = "Ver video ${video.titulo}",
                onClick = onClick
            )
            .testTag("videoteca_video_${video.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color(0xFFF4F7FA))
            ) {
                Image(
                    painter = painterResource(id = video.miniaturaRes),
                    contentDescription = "Miniatura de ${video.titulo}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.28f)
                                )
                            )
                        )
                )

                if (!video.duracion.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.78f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = video.duracion,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF14223D).copy(alpha = 0.88f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.92f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproducir video ${video.titulo}",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!video.subtitulo.isNullOrBlank()) {
                    Text(
                        text = video.subtitulo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = video.titulo,
                    fontSize = 16.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DialogoSalidaVideoExterno(
    video: VideoCapacitacion,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val tituloCompleto = if (!video.subtitulo.isNullOrBlank()) {
        "${video.subtitulo}: ${video.titulo}"
    } else {
        video.titulo
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colorAcento().copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Abrir enlace externo",
                    tint = colorAcento(),
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = "Saldrás de la app",
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Saldrás de la app para ver el video de \"$tituloCompleto\". Recuerda que fuera de la app sí ocuparás internet.",
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = null,
                            tint = colorAcento(),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "El video se abrirá en tu navegador o reproductor externo.",
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("videoteca_dialog_cancelar")
            ) {
                Text(
                    text = "Cancelar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("videoteca_dialog_aceptar")
            ) {
                Text(
                    text = "Aceptar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
