package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import androidx.core.content.FileProvider
import com.example.R
import java.io.File
import java.io.FileOutputStream

private data class CertificatePalette(
    val bgTop: Int,
    val bgBottom: Int,
    val outerBorder: Int,
    val innerBorder: Int,
    val foilLight: Int,
    val foilDark: Int,
    val accentBanner: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val badgeSymbol: String
)

private fun paletteForPosition(position: Int): CertificatePalette = when (position) {
    1 -> CertificatePalette(
        bgTop = Color.parseColor("#FFFCF2"),
        bgBottom = Color.parseColor("#F5E8C7"),
        outerBorder = Color.parseColor("#B8860B"),
        innerBorder = Color.parseColor("#D4AF37"),
        foilLight = Color.parseColor("#F7DC79"),
        foilDark = Color.parseColor("#9A6B06"),
        accentBanner = Color.parseColor("#0B4F3A"),
        textPrimary = Color.parseColor("#0B3B2B"),
        textSecondary = Color.parseColor("#4F4428"),
        badgeSymbol = "1ST"
    )
    2 -> CertificatePalette(
        bgTop = Color.parseColor("#FAFCFF"),
        bgBottom = Color.parseColor("#E6ECF2"),
        outerBorder = Color.parseColor("#6E7B8B"),
        innerBorder = Color.parseColor("#A8B4C2"),
        foilLight = Color.parseColor("#E3E8EE"),
        foilDark = Color.parseColor("#546273"),
        accentBanner = Color.parseColor("#1D3B4A"),
        textPrimary = Color.parseColor("#162933"),
        textSecondary = Color.parseColor("#475561"),
        badgeSymbol = "2ND"
    )
    else -> CertificatePalette(
        bgTop = Color.parseColor("#FDF7F2"),
        bgBottom = Color.parseColor("#EED9C4"),
        outerBorder = Color.parseColor("#8B4513"),
        innerBorder = Color.parseColor("#CD7F32"),
        foilLight = Color.parseColor("#E3A66F"),
        foilDark = Color.parseColor("#6E330D"),
        accentBanner = Color.parseColor("#5D2E17"),
        textPrimary = Color.parseColor("#3B1F11"),
        textSecondary = Color.parseColor("#5C4030"),
        badgeSymbol = "3RD"
    )
}

/**
 * Renders crisp, print-ready landscape certificates (1600x1131 px, A4 aspect)
 * with 3 distinct metallic themes for 1st (Gold), 2nd (Silver), and 3rd (Bronze) winners.
 * Zero storage permissions required — exports via SAF CreateDocument or shares via FileProvider.
 */
object CertificateExporter {
    const val CERT_WIDTH = 1600
    const val CERT_HEIGHT = 1131

    fun renderCertificateBitmap(
        context: Context,
        record: WinnerCertificateRecord,
        appNameOverride: String? = null
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CERT_WIDTH, CERT_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawCertificate(context, canvas, CERT_WIDTH.toFloat(), CERT_HEIGHT.toFloat(), record, appNameOverride)
        return bitmap
    }

    private fun drawCertificate(
        context: Context,
        canvas: Canvas,
        w: Float,
        h: Float,
        record: WinnerCertificateRecord,
        appNameOverride: String?
    ) {
        val palette = paletteForPosition(record.position)
        val appName = appNameOverride?.takeIf { it.isNotBlank() }
            ?: try {
                context.getString(R.string.app_name)
            } catch (_: Exception) {
                "Smart Sindh"
            }

        // Paper gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, palette.bgTop, palette.bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Subtle watermark diamonds
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.innerBorder
            alpha = 18
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val step = 120f
        var x = -step
        while (x < w + step) {
            var y = -step
            while (y < h + step) {
                val p = Path().apply {
                    moveTo(x, y - 34f)
                    lineTo(x + 34f, y)
                    lineTo(x, y + 34f)
                    lineTo(x - 34f, y)
                    close()
                }
                canvas.drawPath(p, wmPaint)
                y += step
            }
            x += step
        }

        // Outer metallic foil border
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 22f
            shader = LinearGradient(0f, 0f, w, h, palette.foilDark, palette.foilLight, Shader.TileMode.MIRROR)
        }
        canvas.drawRect(36f, 36f, w - 36f, h - 36f, outerBorderPaint)

        // Thin inner accent frame
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = palette.innerBorder
        }
        canvas.drawRect(64f, 64f, w - 64f, h - 64f, innerBorderPaint)

        val microBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = palette.outerBorder
            alpha = 160
        }
        canvas.drawRect(78f, 78f, w - 78f, h - 78f, microBorderPaint)

        // Corner flourishes (4 distinct geometric triangles + dots)
        drawCornerFlourish(canvas, 64f, 64f, 1f, 1f, palette)
        drawCornerFlourish(canvas, w - 64f, 64f, -1f, 1f, palette)
        drawCornerFlourish(canvas, 64f, h - 64f, 1f, -1f, palette)
        drawCornerFlourish(canvas, w - 64f, h - 64f, -1f, -1f, palette)

        // Top ribbon banner with subtle curve
        val bannerRect = RectF(160f, 94f, w - 160f, 200f)
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accentBanner }
        canvas.drawRoundRect(bannerRect, 22f, 22f, bannerPaint)
        val bannerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = palette.foilLight
        }
        canvas.drawRoundRect(bannerRect, 22f, 22f, bannerStroke)

        // Draw dynamic app icon on the left side of the header banner
        val logoBitmap = loadAppLogoBitmap(context)
        if (logoBitmap != null) {
            val iconSize = 78f
            val iconRect = RectF(192f, 108f, 192f + iconSize, 108f + iconSize)
            val clipPath = Path().apply { addOval(iconRect, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(logoBitmap, null, iconRect, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
            canvas.restore()
            canvas.drawOval(iconRect, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = palette.foilLight
            })
        }

        // App name & official subtitle inside header banner
        val appTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(appName.uppercase(), w / 2f, 146f, appTitlePaint)

        val officialSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.foilLight
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.14f
        }
        canvas.drawText("OFFICIAL SCHEDULED MOCK TEST AWARD", w / 2f, 180f, officialSubPaint)

        // Medal / Crown emblem on right side of banner + central medallion
        drawPositionMedallion(canvas, w / 2f, 294f, 66f, record.position, palette)

        // Certificate Title (position-specific & editable)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.outerBorder
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(record.title.take(56), w / 2f, 412f, titlePaint)

        // Divider under title
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.innerBorder
            strokeWidth = 3f
        }
        canvas.drawLine(w / 2f - 280f, 434f, w / 2f + 280f, 434f, divPaint)

        // "This is proudly presented to"
        val presentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondary
            textSize = 26f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("This certificate is proudly presented to", w / 2f, 488f, presentPaint)

        // Candidate Full Name
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textPrimary
            textSize = if (record.candidateName.length > 26) 54f else 66f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(record.candidateName.take(40), w / 2f, 572f, namePaint)

        // Underline flourish beneath candidate name
        val nameLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                w / 2f - 360f, 594f, w / 2f + 360f, 594f,
                intArrayOf(Color.TRANSPARENT, palette.outerBorder, palette.foilLight, palette.outerBorder, Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
            strokeWidth = 4f
        }
        canvas.drawLine(w / 2f - 360f, 594f, w / 2f + 360f, 594f, nameLinePaint)

        // Editable congratulatory message (wrapped)
        val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondary
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val msgWidth = (w - 380f).toInt()
        val msgLayout = StaticLayout.Builder.obtain(
            record.message.take(260),
            0,
            record.message.take(260).length,
            msgPaint,
            msgWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1.15f)
            .setMaxLines(3)
            .build()
        canvas.save()
        canvas.translate((w - msgWidth) / 2f, 622f)
        msgLayout.draw(canvas)
        canvas.restore()

        // Test & Score pill box
        val pillRect = RectF(220f, 756f, w - 220f, 858f)
        val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 215
        }
        canvas.drawRoundRect(pillRect, 18f, 18f, pillFill)
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = palette.outerBorder
        }
        canvas.drawRoundRect(pillRect, 18f, 18f, pillStroke)

        val testLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondary
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(record.mockTitle.take(64), w / 2f, 796f, testLabelPaint)

        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accentBanner
            textSize = 31f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "${record.positionLabel}   •   Score: ${record.score} / ${record.totalQuestions} — ${record.percentage}%",
            w / 2f,
            838f,
            scorePaint
        )

        // Footer row: Issue Date (left), Certificate ID seal (center), Signatory (right)
        val footerLineY = 978f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.outerBorder
            strokeWidth = 2.5f
        }
        val footerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondary
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val footerValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textPrimary
            textSize = 26f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        // Left: Issue Date
        canvas.drawLine(170f, footerLineY, 470f, footerLineY, linePaint)
        canvas.drawText(record.issueDateLabel, 320f, footerLineY - 16f, footerValuePaint)
        canvas.drawText("ISSUE DATE", 320f, footerLineY + 32f, footerTitlePaint)

        // Center: Certificate ID badge
        val idBadgeRect = RectF(w / 2f - 210f, footerLineY - 46f, w / 2f + 210f, footerLineY + 26f)
        canvas.drawRoundRect(idBadgeRect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accentBanner
        })
        canvas.drawRoundRect(idBadgeRect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = palette.foilLight
        })
        val idPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.foilLight
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ID: ${record.certificateId}", w / 2f, footerLineY - 2f, idPaint)

        // Right: Signatory
        canvas.drawLine(w - 470f, footerLineY, w - 170f, footerLineY, linePaint)
        canvas.drawText(record.signatoryName.take(30), w - 320f, footerLineY - 16f, footerValuePaint)
        canvas.drawText("AUTHORIZED SIGNATORY", w - 320f, footerLineY + 32f, footerTitlePaint)
    }

    private fun drawCornerFlourish(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        dx: Float,
        dy: Float,
        palette: CertificatePalette
    ) {
        val tri = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + dx * 68f, cy)
            lineTo(cx, cy + dy * 68f)
            close()
        }
        canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.outerBorder })
        val innerTri = Path().apply {
            moveTo(cx + dx * 8f, cy + dy * 8f)
            lineTo(cx + dx * 48f, cy + dy * 8f)
            lineTo(cx + dx * 8f, cy + dy * 48f)
            close()
        }
        canvas.drawPath(innerTri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.foilLight })
    }

    private fun drawPositionMedallion(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        position: Int,
        palette: CertificatePalette
    ) {
        // Ribbons trailing downward
        val leftRibbon = Path().apply {
            moveTo(cx - 28f, cy + radius - 14f)
            lineTo(cx - 52f, cy + radius + 34f)
            lineTo(cx - 24f, cy + radius + 20f)
            lineTo(cx - 4f, cy + radius + 36f)
            lineTo(cx - 2f, cy + radius - 10f)
            close()
        }
        val rightRibbon = Path().apply {
            moveTo(cx + 28f, cy + radius - 14f)
            lineTo(cx + 52f, cy + radius + 34f)
            lineTo(cx + 24f, cy + radius + 20f)
            lineTo(cx + 4f, cy + radius + 36f)
            lineTo(cx + 2f, cy + radius - 10f)
            close()
        }
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accentBanner }
        canvas.drawPath(leftRibbon, ribbonPaint)
        canvas.drawPath(rightRibbon, ribbonPaint)

        // Outer metallic ring
        val medalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                palette.foilLight, palette.foilDark, Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, medalPaint)

        // Inner dark ring
        canvas.drawCircle(cx, cy, radius - 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.WHITE
            alpha = 200
        })

        // Crown motif specifically for 1st position gold winner
        if (position == 1) {
            val crown = Path().apply {
                moveTo(cx - 24f, cy - 10f)
                lineTo(cx - 26f, cy - 30f)
                lineTo(cx - 10f, cy - 18f)
                lineTo(cx, cy - 36f)
                lineTo(cx + 10f, cy - 18f)
                lineTo(cx + 26f, cy - 30f)
                lineTo(cx + 24f, cy - 10f)
                close()
            }
            canvas.drawPath(crown, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accentBanner })
        } else {
            // Star accent for 2nd & 3rd medals
            val star = Path().apply {
                moveTo(cx, cy - 34f)
                lineTo(cx + 7f, cy - 18f)
                lineTo(cx + 22f, cy - 18f)
                lineTo(cx + 10f, cy - 9f)
                lineTo(cx + 14f, cy + 5f)
                lineTo(cx, cy - 4f)
                lineTo(cx - 14f, cy + 5f)
                lineTo(cx - 10f, cy - 9f)
                lineTo(cx - 22f, cy - 18f)
                lineTo(cx - 7f, cy - 18f)
                close()
            }
            canvas.drawPath(star, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accentBanner
                alpha = 200
            })
        }

        val rankTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accentBanner
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(palette.badgeSymbol, cx, cy + 30f, rankTextPaint)
    }

    private fun loadAppLogoBitmap(context: Context): Bitmap? {
        return try {
            BitmapFactory.decodeResource(context.resources, R.drawable.smart_sindh_icon)
        } catch (_: Exception) {
            null
        }
    }

    fun exportPngToUri(context: Context, uri: Uri, record: WinnerCertificateRecord): Boolean {
        return try {
            val bitmap = renderCertificateBitmap(context, record)
            val ok = context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } == true
            bitmap.recycle()
            ok
        } catch (e: Exception) {
            Log.w("CertificateExporter", "PNG export failed: ${e.message}")
            false
        }
    }

    fun exportPdfToUri(context: Context, uri: Uri, record: WinnerCertificateRecord): Boolean {
        val doc = PdfDocument()
        return try {
            val pageInfo = PdfDocument.PageInfo.Builder(CERT_WIDTH, CERT_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            val bitmap = renderCertificateBitmap(context, record)
            page.canvas.drawBitmap(bitmap, 0f, 0f, null)
            bitmap.recycle()
            doc.finishPage(page)
            val ok = context.contentResolver.openOutputStream(uri)?.use { out ->
                doc.writeTo(out)
                true
            } == true
            ok
        } catch (e: Exception) {
            Log.w("CertificateExporter", "PDF export failed: ${e.message}")
            false
        } finally {
            try {
                doc.close()
            } catch (_: Exception) {
            }
        }
    }

    fun shareCertificate(
        context: Context,
        record: WinnerCertificateRecord,
        asPdf: Boolean
    ): Boolean {
        return try {
            val cacheDir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val ext = if (asPdf) "pdf" else "png"
            val mime = if (asPdf) "application/pdf" else "image/png"
            val safeId = record.certificateId.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
                .ifBlank { "smart_sindh_cert" }
            val outFile = File(cacheDir, "$safeId.$ext")

            if (asPdf) {
                val doc = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(CERT_WIDTH, CERT_HEIGHT, 1).create()
                    val page = doc.startPage(pageInfo)
                    val bmp = renderCertificateBitmap(context, record)
                    page.canvas.drawBitmap(bmp, 0f, 0f, null)
                    bmp.recycle()
                    doc.finishPage(page)
                    FileOutputStream(outFile).use { doc.writeTo(it) }
                } finally {
                    try {
                        doc.close()
                    } catch (_: Exception) {
                    }
                }
            } else {
                val bmp = renderCertificateBitmap(context, record)
                FileOutputStream(outFile).use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                bmp.recycle()
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "${record.title} — ${record.candidateName}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Official ${record.positionLabel} Certificate for ${record.candidateName} (${record.score}/${record.totalQuestions} — ${record.percentage}%). Certificate ID: ${record.certificateId}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Certificate"))
            true
        } catch (e: Exception) {
            Log.w("CertificateExporter", "Share failed: ${e.message}")
            false
        }
    }
}
