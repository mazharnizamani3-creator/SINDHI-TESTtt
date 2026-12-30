package com.example.teachersstudio.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

data class CompressedImagePayload(
    val bytes: ByteArray,
    val mimeType: String = "image/jpeg",
    val bitmap: Bitmap,
    val width: Int,
    val height: Int
)

data class RenderedPdfPage(
    val pageNumber: Int, // 1-based
    val jpegBytes: ByteArray,
    val thumbnail: Bitmap
)

object TeacherMediaCompressor {
    private const val MAX_INLINE_BUDGET_BYTES = 18 * 1024 * 1024 // keep safely under 20 MB

    suspend fun compressImageUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1440,
        quality: Int = 78
    ): Result<CompressedImagePayload> = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return@withContext Result.failure(IllegalStateException("Unable to open image file."))

            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) {
                return@withContext Result.failure(IllegalArgumentException("Unsupported or corrupted image."))
            }

            var inSampleSize = 1
            while (max(srcW, srcH) / inSampleSize > maxDimension * 1.5) {
                inSampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext Result.failure(IllegalStateException("Failed to decode image."))

            val scaled = scaleBitmapDown(decoded, maxDimension)
            if (scaled !== decoded) decoded.recycle()

            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(50, 92), baos)
            val bytes = baos.toByteArray()
            if (bytes.size > MAX_INLINE_BUDGET_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("Image is too large even after compression."))
            }
            Result.success(
                CompressedImagePayload(
                    bytes = bytes,
                    mimeType = "image/jpeg",
                    bitmap = scaled,
                    width = scaled.width,
                    height = scaled.height
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPdfPageCount(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: return@withContext Result.failure(IllegalStateException("Unable to open PDF file."))
            renderer = PdfRenderer(pfd)
            Result.success(renderer.pageCount)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not read PDF: ${e.localizedMessage ?: "invalid file"}", e))
        } finally {
            try { renderer?.close() } catch (_: Exception) {}
            try { pfd?.close() } catch (_: Exception) {}
        }
    }

    suspend fun renderPdfPages(
        context: Context,
        uri: Uri,
        startPage1Based: Int = 1,
        endPage1Based: Int = 4,
        maxPages: Int = 6,
        maxDimension: Int = 1280,
        jpegQuality: Int = 72
    ): Result<List<RenderedPdfPage>> = withContext(Dispatchers.IO) {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: return@withContext Result.failure(IllegalStateException("Unable to open PDF file."))
            renderer = PdfRenderer(pfd)
            val total = renderer.pageCount
            if (total <= 0) {
                return@withContext Result.failure(IllegalStateException("PDF has no readable pages."))
            }
            val startIdx = (startPage1Based - 1).coerceIn(0, total - 1)
            val endIdx = (endPage1Based - 1).coerceIn(startIdx, total - 1)
            val finalEndIdx = minOf(endIdx, startIdx + maxPages - 1)

            val rendered = mutableListOf<RenderedPdfPage>()
            var totalBytes = 0
            for (idx in startIdx..finalEndIdx) {
                val page = renderer.openPage(idx)
                try {
                    val scale = minOf(
                        maxDimension.toFloat() / page.width.coerceAtLeast(1),
                        maxDimension.toFloat() / page.height.coerceAtLeast(1),
                        2.0f
                    ).coerceAtLeast(0.5f)
                    val w = (page.width * scale).toInt().coerceAtLeast(1)
                    val h = (page.height * scale).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                    val baos = ByteArrayOutputStream()
                    bmp.compress(Bitmap.CompressFormat.JPEG, jpegQuality, baos)
                    val bytes = baos.toByteArray()
                    totalBytes += bytes.size
                    if (totalBytes > MAX_INLINE_BUDGET_BYTES) {
                        bmp.recycle()
                        break
                    }
                    val thumb = scaleBitmapDown(bmp, 320)
                    if (thumb !== bmp) bmp.recycle()
                    rendered.add(RenderedPdfPage(pageNumber = idx + 1, jpegBytes = bytes, thumbnail = thumb))
                } finally {
                    page.close()
                }
            }
            if (rendered.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Selected PDF pages exceed the AI size limit. Pick fewer pages."))
            }
            Result.success(rendered)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("PDF rendering failed: ${e.localizedMessage ?: "unknown error"}", e))
        } finally {
            try { renderer?.close() } catch (_: Exception) {}
            try { pfd?.close() } catch (_: Exception) {}
        }
    }

    private fun scaleBitmapDown(src: Bitmap, maxDimension: Int): Bitmap {
        val w = src.width
        val h = src.height
        val longest = max(w, h)
        if (longest <= maxDimension) return src
        val ratio = maxDimension.toFloat() / longest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}
