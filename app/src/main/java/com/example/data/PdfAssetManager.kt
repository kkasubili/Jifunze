package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedPdfInfo(
    val fileName: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val pageCount: Int
)

class PdfAssetManager(private val context: Context) {

    private val pdfDirectory: File by lazy {
        File(context.filesDir, "msomaji_pdfs").apply { mkdirs() }
    }

    suspend fun importPdfFromUri(uri: Uri): Result<ImportedPdfInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val originalName = queryDisplayName(uri) ?: "document_${System.currentTimeMillis()}.pdf"
            val sanitizedName = originalName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val targetName = "${System.currentTimeMillis()}_$sanitizedName"
                .let { if (it.endsWith(".pdf", ignoreCase = true)) it else "$it.pdf" }
            val destFile = File(pdfDirectory, targetName)

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected file")

            if (destFile.length() < 5) {
                destFile.delete()
                error("Selected file is empty or unreadable.")
            }

            // Validate PDF magic bytes (%PDF-)
            val header = ByteArray(5)
            destFile.inputStream().use { it.read(header) }
            if (String(header, Charsets.US_ASCII) != "%PDF-") {
                destFile.delete()
                error("Selected file is not a valid PDF document.")
            }

            val pages = countPdfPages(destFile)
            if (pages <= 0) {
                destFile.delete()
                error("PDF document contains no readable pages.")
            }

            ImportedPdfInfo(
                fileName = originalName,
                filePath = destFile.absolutePath,
                fileSizeBytes = destFile.length(),
                pageCount = pages
            )
        }
    }

    suspend fun exportPdfToUri(sourcePath: String, destUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceFile = File(sourcePath)
            require(sourceFile.exists()) { "PDF file not found on device." }
            context.contentResolver.openOutputStream(destUri)?.use { output ->
                sourceFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            } ?: error("Unable to write to destination file.")
            Unit
        }
    }

    fun getShareUri(filePath: String): Uri? {
        val file = File(filePath)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun renderPdfPage(filePath: String, pageIndex: Int, targetWidthPx: Int = 1080): Bitmap? =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) return@withContext null
            var pfd: ParcelFileDescriptor? = null
            var renderer: PdfRenderer? = null
            try {
                pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                renderer = PdfRenderer(pfd)
                if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withContext null
                renderer.openPage(pageIndex).use { page ->
                    val aspect = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                    val width = targetWidthPx.coerceIn(480, 1800)
                    val height = (width * aspect).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            } catch (_: Exception) {
                null
            } finally {
                try {
                    renderer?.close()
                } catch (_: Exception) {
                }
                try {
                    pfd?.close()
                } catch (_: Exception) {
                }
            }
        }

    fun countPdfPages(file: File): Int {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        return try {
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd)
            renderer.pageCount
        } catch (_: Exception) {
            0
        } finally {
            try {
                renderer?.close()
            } catch (_: Exception) {
            }
            try {
                pfd?.close()
            } catch (_: Exception) {
            }
        }
    }

    fun deleteFileIfOwned(filePath: String) {
        val file = File(filePath)
        if (file.exists() && file.parentFile?.absolutePath == pdfDirectory.absolutePath) {
            file.delete()
        }
    }

    suspend fun generateEducationalPdf(
        fileName: String,
        title: String,
        subtitle: String,
        level: EducationLevel,
        type: ResourceType,
        subject: String,
        classGrade: String,
        author: String,
        sections: List<Pair<String, List<String>>>
    ): ImportedPdfInfo = withContext(Dispatchers.IO) {
        val destFile = File(pdfDirectory, fileName)
        if (!destFile.exists()) {
            val document = PdfDocument()
            val pageWidth = 595 // A4 width in points
            val pageHeight = 842 // A4 height in points

            val headerBgPaint = Paint().apply {
                color = Color.rgb(13, 91, 217)
                style = Paint.Style.FILL
            }
            val greenAccentPaint = Paint().apply {
                color = Color.rgb(17, 138, 83)
                style = Paint.Style.FILL
            }
            val softBoxPaint = Paint().apply {
                color = Color.rgb(238, 244, 252)
                style = Paint.Style.FILL
            }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val metaWhitePaint = Paint().apply {
                color = Color.rgb(220, 232, 255)
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                isAntiAlias = true
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(13, 91, 217)
                textSize = 14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(25, 38, 56)
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                isAntiAlias = true
            }
            val footerPaint = Paint().apply {
                color = Color.rgb(95, 112, 135)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                isAntiAlias = true
            }

            sections.forEachIndexed { index, (sectionTitle, lines) ->
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // Top Brand Header
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 108f, headerBgPaint)
                canvas.drawRect(0f, 108f, pageWidth.toFloat(), 114f, greenAccentPaint)
                canvas.drawText("MSOMAJI EDUCATIONAL LIBRARY", 36f, 34f, metaWhitePaint)
                canvas.drawText(title.take(46), 36f, 62f, titlePaint)
                canvas.drawText(
                    "${level.label}  •  ${type.label}  •  $subject ($classGrade)",
                    36f,
                    88f,
                    metaWhitePaint
                )

                // Subtitle / Author summary box on page 1
                var y = 145f
                if (index == 0) {
                    canvas.drawRoundRect(
                        RectF(36f, 130f, pageWidth - 36f, 195f),
                        10f,
                        10f,
                        softBoxPaint
                    )
                    canvas.drawText(subtitle.take(78), 50f, 155f, bodyPaint)
                    canvas.drawText("Prepared by: $author", 50f, 178f, footerPaint)
                    y = 228f
                }

                canvas.drawText(sectionTitle, 36f, y, sectionPaint)
                y += 24f

                lines.forEach { rawLine ->
                    val wrappedLines = wrapText(rawLine, 76)
                    wrappedLines.forEach { line ->
                        if (y < pageHeight - 60f) {
                            canvas.drawText(line, 40f, y, bodyPaint)
                            y += 19f
                        }
                    }
                    y += 6f
                }

                // Footer
                canvas.drawText(
                    "MSOMAJI Open Learning Platform  |  Page ${index + 1} of ${sections.size}",
                    36f,
                    pageHeight - 28f,
                    footerPaint
                )
                document.finishPage(page)
            }

            FileOutputStream(destFile).use { output ->
                document.writeTo(output)
            }
            document.close()
        }

        val pageCount = countPdfPages(destFile).coerceAtLeast(1)
        ImportedPdfInfo(
            fileName = fileName,
            filePath = destFile.absolutePath,
            fileSizeBytes = destFile.length(),
            pageCount = pageCount
        )
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        if (text.length <= maxChars) return listOf(text)
        val result = mutableListOf<String>()
        var current = StringBuilder()
        text.split(" ").forEach { word ->
            if (current.length + word.length + 1 > maxChars) {
                result.add(current.toString().trim())
                current = StringBuilder(word)
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(word)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString().trim())
        return result
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }
}
