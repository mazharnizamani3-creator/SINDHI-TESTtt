package com.example.teachersstudio.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.teachersstudio.data.SlideDeck
import com.example.teachersstudio.data.StudioLanguage
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object TeacherPdfExporter {
    private const val PAGE_WIDTH = 595 // A4 @ 72dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    private val EMERALD = Color.parseColor("#0B4F3A")
    private val GOLD = Color.parseColor("#D4AF37")
    private val CREAM = Color.parseColor("#F7F3E9")
    private val CHARCOAL = Color.parseColor("#202B27")
    private val MUTED = Color.parseColor("#53635D")
    private val AJRAK = Color.parseColor("#A94339")

    private fun exportDir(context: Context): File =
        File(context.cacheDir, "teacher_exports").apply { mkdirs() }

    private fun safeFileName(raw: String, ext: String): String {
        val clean = raw.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(48)
        return "${clean.ifBlank { "smart_sindh_doc" }}_${System.currentTimeMillis()}.$ext"
    }

    fun exportTextDocumentPdf(
        context: Context,
        title: String,
        subtitle: String,
        body: String,
        language: StudioLanguage,
        answerKey: String = ""
    ): Result<File> {
        return try {
            val doc = PdfDocument()
            val contentWidth = (PAGE_WIDTH - MARGIN * 2).toInt()
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = CHARCOAL
                textSize = if (language.isRtl) 12.5f else 11f
            }
            val dir = if (language.isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
            val align = if (language.isRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL

            var pageNum = 1
            writePaginatedTextSection(
                doc = doc,
                sectionTitle = title,
                sectionSubtitle = subtitle,
                text = body,
                bodyPaint = bodyPaint,
                contentWidth = contentWidth,
                dir = dir,
                align = align,
                startPageNum = pageNum,
                isAnswerKey = false
            ).also { pageNum = it }

            if (answerKey.isNotBlank()) {
                writePaginatedTextSection(
                    doc = doc,
                    sectionTitle = "$title — Answer Key & Marking Scheme",
                    sectionSubtitle = "Confidential Teacher Copy",
                    text = answerKey,
                    bodyPaint = bodyPaint,
                    contentWidth = contentWidth,
                    dir = dir,
                    align = align,
                    startPageNum = pageNum,
                    isAnswerKey = true
                )
            }

            val file = File(exportDir(context), safeFileName(title, "pdf"))
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportSlideDeckPdf(context: Context, deck: SlideDeck): Result<File> {
        return try {
            val lang = StudioLanguage.fromCode(deck.languageCode)
            val doc = PdfDocument()
            val slideW = 842 // A4 landscape
            val slideH = 595
            val dir = if (lang.isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
            val align = if (lang.isRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL

            // Cover slide
            val coverInfo = PdfDocument.PageInfo.Builder(slideW, slideH, 1).create()
            val cover = doc.startPage(coverInfo)
            val cCanvas = cover.canvas
            cCanvas.drawColor(EMERALD)
            val goldPaint = Paint().apply { color = GOLD }
            cCanvas.drawRect(0f, slideH - 22f, slideW.toFloat(), slideH.toFloat(), goldPaint)
            cCanvas.drawRect(0f, 0f, 18f, slideH.toFloat(), goldPaint)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 30f
                isFakeBoldText = true
            }
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EBD06B")
                textSize = 18f
            }
            drawLayout(cCanvas, deck.title, titlePaint, slideW - 120, 64f, 175f, dir, Layout.Alignment.ALIGN_CENTER)
            drawLayout(cCanvas, deck.subtitle, subPaint, slideW - 160, 84f, 290f, dir, Layout.Alignment.ALIGN_CENTER)
            val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D6EDE4"); textSize = 13f }
            cCanvas.drawText("Smart Sindh • AI Teachers Studio", 64f, slideH - 50f, brandPaint)
            doc.finishPage(cover)

            deck.slides.forEachIndexed { idx, slide ->
                val info = PdfDocument.PageInfo.Builder(slideW, slideH, idx + 2).create()
                val page = doc.startPage(info)
                val canvas = page.canvas
                canvas.drawColor(CREAM)
                val barPaint = Paint().apply { color = EMERALD }
                canvas.drawRect(0f, 0f, slideW.toFloat(), 76f, barPaint)
                canvas.drawRect(0f, 76f, slideW.toFloat(), 82f, goldPaint)

                val stPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 20f
                    isFakeBoldText = true
                }
                drawLayout(canvas, "${idx + 1}. ${slide.title}", stPaint, slideW - 80, 40f, 22f, dir, align)

                val bulletPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = CHARCOAL
                    textSize = 16f
                }
                val bulletsText = slide.bullets.joinToString("\n\n") { "• $it" }
                val bulletsBottom = drawLayout(canvas, bulletsText, bulletPaint, slideW - 96, 48f, 114f, dir, align)

                if (slide.diagramSuggestion.isNotBlank()) {
                    val diagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AJRAK
                        textSize = 12.5f
                        isFakeBoldText = true
                    }
                    val dy = maxOf(bulletsBottom + 24f, 395f).coerceAtMost(450f)
                    drawLayout(
                        canvas,
                        "Visual / Diagram Suggestion: ${slide.diagramSuggestion}",
                        diagPaint,
                        slideW - 96,
                        48f,
                        dy,
                        dir,
                        align
                    )
                }

                if (slide.speakerNotes.isNotBlank()) {
                    val noteBg = Paint().apply { color = Color.parseColor("#EDE6D6") }
                    canvas.drawRect(0f, slideH - 96f, slideW.toFloat(), slideH.toFloat(), noteBg)
                    val nPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = MUTED
                        textSize = 11f
                    }
                    drawLayout(
                        canvas,
                        "Speaker Notes: ${slide.speakerNotes}",
                        nPaint,
                        slideW - 80,
                        40f,
                        slideH - 82f,
                        dir,
                        align
                    )
                }
                doc.finishPage(page)
            }

            val file = File(exportDir(context), safeFileName(deck.title + "_slides", "pdf"))
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun writePaginatedTextSection(
        doc: PdfDocument,
        sectionTitle: String,
        sectionSubtitle: String,
        text: String,
        bodyPaint: TextPaint,
        contentWidth: Int,
        dir: android.text.TextDirectionHeuristic,
        align: Layout.Alignment,
        startPageNum: Int,
        isAnswerKey: Boolean
    ): Int {
        val fullLayout = StaticLayout.Builder.obtain(text, 0, text.length, bodyPaint, contentWidth)
            .setAlignment(align)
            .setTextDirection(dir)
            .setLineSpacing(4f, 1.18f)
            .build()

        var pageNum = startPageNum
        var lineIndex = 0
        val totalLines = fullLayout.lineCount.coerceAtLeast(1)

        while (lineIndex < totalLines) {
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            val page = doc.startPage(info)
            val canvas = page.canvas
            val headerBottom = drawPageChrome(canvas, sectionTitle, sectionSubtitle, pageNum, isAnswerKey)
            val topY = headerBottom + 16f
            val availableHeight = (PAGE_HEIGHT - 46f) - topY

            val startOffset = fullLayout.getLineStart(lineIndex)
            var endLine = lineIndex
            val startTop = fullLayout.getLineTop(lineIndex)
            while (endLine < totalLines && (fullLayout.getLineBottom(endLine) - startTop) <= availableHeight) {
                endLine++
            }
            if (endLine == lineIndex) endLine++
            val endOffset = fullLayout.getLineEnd((endLine - 1).coerceAtMost(totalLines - 1))

            val chunk = text.substring(startOffset, endOffset)
            val pageLayout = StaticLayout.Builder.obtain(chunk, 0, chunk.length, bodyPaint, contentWidth)
                .setAlignment(align)
                .setTextDirection(dir)
                .setLineSpacing(4f, 1.18f)
                .build()

            canvas.save()
            canvas.translate(MARGIN, topY)
            pageLayout.draw(canvas)
            canvas.restore()

            doc.finishPage(page)
            lineIndex = endLine
            pageNum++
        }
        return pageNum
    }

    private fun drawPageChrome(
        canvas: Canvas,
        title: String,
        subtitle: String,
        pageNum: Int,
        isAnswerKey: Boolean
    ): Float {
        canvas.drawColor(Color.WHITE)
        val bannerPaint = Paint().apply { color = if (isAnswerKey) AJRAK else EMERALD }
        val goldPaint = Paint().apply { color = GOLD }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 66f, bannerPaint)
        canvas.drawRect(0f, 66f, PAGE_WIDTH.toFloat(), 70f, goldPaint)

        val tPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f
            isFakeBoldText = true
        }
        val sPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EBD06B")
            textSize = 10.5f
        }
        val safeTitle = if (title.length > 58) title.take(55) + "..." else title
        canvas.drawText(safeTitle, MARGIN, 30f, tPaint)
        if (subtitle.isNotBlank()) {
            val safeSub = if (subtitle.length > 82) subtitle.take(79) + "..." else subtitle
            canvas.drawText(safeSub, MARGIN, 50f, sPaint)
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = MUTED
            textSize = 9.5f
        }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 34f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 34f, Paint().apply {
            color = Color.parseColor("#DCD3BE")
            strokeWidth = 1f
        })
        canvas.drawText("Smart Sindh • AI Teachers Studio", MARGIN, PAGE_HEIGHT - 18f, footerPaint)
        val pLabel = "Page $pageNum"
        canvas.drawText(pLabel, PAGE_WIDTH - MARGIN - footerPaint.measureText(pLabel), PAGE_HEIGHT - 18f, footerPaint)
        return 74f
    }

    private fun drawLayout(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        width: Int,
        x: Float,
        y: Float,
        dir: android.text.TextDirectionHeuristic,
        align: Layout.Alignment
    ): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setAlignment(align)
            .setTextDirection(dir)
            .setLineSpacing(3f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    fun getFileUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = getFileUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share $title"))
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$text\n\n— Smart Sindh AI Teachers Studio")
        }
        context.startActivity(Intent.createChooser(intent, "Share $title"))
    }

    fun printPdfFile(context: Context, file: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage ?: "Print failed")
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }
}
