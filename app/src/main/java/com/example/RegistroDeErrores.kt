package com.example

import android.content.Context
import android.os.Build
import com.example.data.LegalConsentManager
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * «Caja negra» de la app: si la app se cierra por un error inesperado, guarda el informe del error
 * (qué falló y en qué parte del código) en el teléfono. Al abrir la app otra vez se muestra para copiarlo y enviarlo.
 * No usa internet: el informe solo se guarda en la memoria interna de la app.
 */
object RegistroDeErrores {
    private const val ARCHIVO = "ultimo_error.txt"

    fun instalar(context: Context) {
        val app = context.applicationContext
        val anterior = Thread.getDefaultUncaughtExceptionHandler()
        if (anterior is Manejador) return
        Thread.setDefaultUncaughtExceptionHandler(Manejador(app, anterior))
    }

    fun leer(context: Context): String? = try {
        File(context.filesDir, ARCHIVO).takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        null
    }

    fun borrar(context: Context) {
        try { File(context.filesDir, ARCHIVO).delete() } catch (_: Exception) {}
    }

    private class Manejador(
        private val app: Context,
        private val anterior: Thread.UncaughtExceptionHandler?
    ) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(hilo: Thread, error: Throwable) {
            try {
                val pila = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString()
                val informe = buildString {
                    appendLine("Fecha: " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
                    appendLine("Versión de la app: " + LegalConsentManager.APP_VERSION)
                    appendLine("Teléfono: ${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    appendLine("Hilo: " + hilo.name)
                    append(pila.take(12_000))
                }
                File(app.filesDir, ARCHIVO).writeText(informe)
            } catch (_: Throwable) {
            }
            anterior?.uncaughtException(hilo, error)
        }
    }
}
