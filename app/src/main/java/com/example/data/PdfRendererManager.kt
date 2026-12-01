package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Log
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.Normalizer

/**
 * Manages native rendering of PDF pages from assets using Android's PdfRenderer.
 */
class PdfRenderSession(
    private val parcelFileDescriptor: ParcelFileDescriptor,
    private val pdfRenderer: PdfRenderer,
    val totalPages: Int,
    val fileName: String
) {
    private val bitmapCache = LruCache<Int, Bitmap>(10)

    suspend fun renderPage(pageIndex: Int, scaleFactor: Float = 2.0f): Bitmap? = withContext(Dispatchers.IO) {
        if (pageIndex < 0 || pageIndex >= totalPages) return@withContext null

        synchronized(bitmapCache) {
            val cached = bitmapCache.get(pageIndex)
            if (cached != null && !cached.isRecycled) {
                return@withContext cached
            }
        }

        try {
            val page = synchronized(pdfRenderer) {
                pdfRenderer.openPage(pageIndex)
            }

            val targetWidth = (page.width * scaleFactor).toInt().coerceIn(400, 2400)
            val targetHeight = (page.height * scaleFactor).toInt().coerceIn(600, 3600)

            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            synchronized(pdfRenderer) {
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
            }

            synchronized(bitmapCache) {
                bitmapCache.put(pageIndex, bitmap)
            }

            bitmap
        } catch (e: Exception) {
            Log.e("PdfRenderSession", "Error rendering page $pageIndex", e)
            null
        }
    }

    fun close() {
        try {
            synchronized(bitmapCache) {
                bitmapCache.evictAll()
            }
            pdfRenderer.close()
            parcelFileDescriptor.close()
        } catch (e: Exception) {
            Log.e("PdfRenderSession", "Error closing session", e)
        }
    }
}

object PdfRendererManager {
    private const val TAG = "PdfRendererManager"

    private fun normalizeAssetKey(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase()

    private fun resolveActualAssetPath(context: Context, requestedPath: String): String {
        val dir = requestedPath.substringBeforeLast("/", "")
        val targetName = normalizeAssetKey(requestedPath.substringAfterLast("/"))
        val entries = try {
            context.assets.list(dir) ?: emptyArray()
        } catch (_: Exception) {
            emptyArray()
        }
        val matched = entries.firstOrNull { normalizeAssetKey(it) == targetName }
        return if (matched != null) {
            if (dir.isEmpty()) matched else "$dir/$matched"
        } else {
            requestedPath
        }
    }

    /**
     * Attempts to open an asset PDF file and prepare a render session.
     */
    suspend fun openAssetPdf(context: Context, assetPath: String): PdfRenderSession? = withContext(Dispatchers.IO) {
        try {
            val resolvedPath = try {
                context.assets.open(assetPath).close()
                assetPath
            } catch (_: Exception) {
                resolveActualAssetPath(context, assetPath)
            }

            val safeName = normalizeAssetKey(resolvedPath)
                .replace(Regex("[^a-z0-9._-]"), "_")
            // La copia en caché se hace UNA sola vez por versión instalada de la app (el Código Electoral 2027 pesa 27 MB):
            // copiarlo cada vez que se abre hacía lenta la apertura y podía pisar un archivo que otro visor estaba leyendo.
            val versionApp = try {
                context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
            } catch (_: Exception) {
                0L
            }
            val cacheFile = File(context.cacheDir, "pdf_cache_${versionApp}_$safeName")
            if (!cacheFile.exists() || cacheFile.length() == 0L) {
                // Borra copias de versiones anteriores de este mismo libro
                context.cacheDir.listFiles()
                    ?.filter { it.name.startsWith("pdf_cache_") && it.name.endsWith("_$safeName") && it.name != cacheFile.name }
                    ?.forEach { it.delete() }
                val temporal = File(context.cacheDir, cacheFile.name + ".tmp")
                context.assets.open(resolvedPath).use { input ->
                    FileOutputStream(temporal).use { output ->
                        input.copyTo(output)
                    }
                }
                if (!temporal.renameTo(cacheFile)) {
                    temporal.copyTo(cacheFile, overwrite = true)
                    temporal.delete()
                }
            }

            val pfd = ParcelFileDescriptor.open(cacheFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val pageCount = renderer.pageCount

            Log.i(TAG, "Successfully loaded asset PDF: $resolvedPath with $pageCount pages")
            PdfRenderSession(
                parcelFileDescriptor = pfd,
                pdfRenderer = renderer,
                totalPages = pageCount,
                fileName = File(resolvedPath).name
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open asset PDF: $assetPath", e)
            null
        }
    }

    /**
     * Lists all PDF files located in assets, including the 'libros', 'PDF LIBROS', and root assets folders.
     */
    fun discoverAssetPdfs(context: Context): List<String> {
        val list = mutableListOf<String>()
        try {
            // Check in 'libros'
            val libros = context.assets.list("libros") ?: emptyArray()
            for (f in libros) {
                if (f.endsWith(".pdf", ignoreCase = true)) {
                    list.add("libros/$f")
                }
            }

            // Check in 'PDF LIBROS'
            val pdfLibros = context.assets.list("PDF LIBROS") ?: emptyArray()
            for (f in pdfLibros) {
                if (f.endsWith(".pdf", ignoreCase = true) && !list.contains("PDF LIBROS/$f")) {
                    list.add("PDF LIBROS/$f")
                }
            }

            // Check in root assets
            val rootAssets = context.assets.list("") ?: emptyArray()
            for (f in rootAssets) {
                if (f.endsWith(".pdf", ignoreCase = true) && !list.contains(f)) {
                    list.add(f)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error discovering asset PDFs", e)
        }
        return list
    }
}
