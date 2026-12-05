package com.example.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

internal data class PlaylistCapacitacion(
    val id: String,
    val descripcionAccesible: String,
    @param:DrawableRes val miniaturaRes: Int,
    val enlaceUrl: String
)

internal val playlistsVideoteca: List<PlaylistCapacitacion> = listOf(
    PlaylistCapacitacion(
        id = "1",
        descripcionAccesible = "Capacitación con Urnita",
        miniaturaRes = R.drawable.miniatura_playlist_1,
        enlaceUrl = "https://youtube.com/playlist?list=PLQZGClhm5yY8&si=_x8t8IPOLROHQljv"
    ),
    PlaylistCapacitacion(
        id = "2",
        descripcionAccesible = "La JRV y sus funciones",
        miniaturaRes = R.drawable.miniatura_playlist_2,
        enlaceUrl = "https://youtube.com/playlist?list=PLNA_zzZUoI8U&si=3lbqwdM40l2ERCjZ"
    ),
    PlaylistCapacitacion(
        id = "3",
        descripcionAccesible = "Programa Nacional de Formación Electoral 2027",
        miniaturaRes = R.drawable.miniatura_playlist_3,
        enlaceUrl = "https://youtube.com/playlist?list=PLREz8jO0H5U8&si=oudGvkRXXoaeKx1n"
    )
)

@Composable
fun VideotecaScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("videoteca_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        // Espacio inferior reservado para que la burbuja de Urnita no cubra la tercera miniatura.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "titulo_videoteca") {
            Text(
                text = "Capacitaciones Electorales",
                fontSize = 24.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("videoteca_titulo_seccion")
            )
        }

        items(playlistsVideoteca, key = { it.id }) { playlist ->
            TarjetaMiniaturaPlaylist(
                playlist = playlist,
                onClick = { abrirPlaylistEnYoutube(context, playlist.enlaceUrl) }
            )
        }
    }
}

@Composable
private fun TarjetaMiniaturaPlaylist(
    playlist: PlaylistCapacitacion,
    onClick: () -> Unit
) {
    val painter = painterResource(id = playlist.miniaturaRes)
    val intrinsic = painter.intrinsicSize
    val aspectRatio = if (intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f) {
        intrinsic.width / intrinsic.height
    } else {
        16f / 9f
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("videoteca_playlist_${playlist.id}")
    ) {
        Image(
            painter = painter,
            contentDescription = playlist.descripcionAccesible,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
        )
    }
}

private fun abrirPlaylistEnYoutube(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No se encontró una aplicación para abrir YouTube.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
