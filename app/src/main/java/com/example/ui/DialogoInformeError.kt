package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Muestra el informe de la «caja negra» cuando la app se cerró por un error la vez anterior. */
@Composable
fun DialogoInformeError(informe: String, onCopiar: () -> Unit, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("La app se cerró por un error") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Copia este informe y envíalo para corregir el error. No contiene contraseñas ni datos personales.")
                SelectionContainer { Text(informe, fontSize = 11.sp, lineHeight = 15.sp) }
            }
        },
        confirmButton = { TextButton(onClick = onCopiar) { Text("Copiar informe") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}
