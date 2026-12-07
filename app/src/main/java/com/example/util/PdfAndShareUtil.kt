package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.ExamResult
import com.example.model.StudyMaterial
import java.io.File
import java.io.FileOutputStream

object PdfAndShareUtil {

    fun openWebUrl(context: Context, rawUrl: String): Result<Unit> {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("URL is empty"))
        val safeUrl = if (trimmed.startsWith("https://", true) || trimmed.startsWith("http://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openAcademyLocationInMaps(context: Context): Result<Unit> {
        val query = Uri.encode("Lakshya Academy, B-Block, House No. 164, Shakurpur, Delhi 110034")
        val uri = Uri.parse("geo:0,0?q=$query")
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (_: Exception) {
            openWebUrl(context, "https://www.google.com/maps/search/?api=1&query=$query")
        }
    }

    fun dialPhone(context: Context, phone: String): Result<Unit> {
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportStudyMaterialPdf(context: Context, material: StudyMaterial): Result<Uri> {
        return createAndSharePdf(
            context = context,
            fileName = "Lakshya_${material.subject}_${material.title}".replace(Regex("[^a-zA-Z0-9_]"), "_").take(45) + ".pdf",
            heading = material.title,
            subtitle = "${material.subject}  |  Class: ${material.classId.ifBlank { "General" }}  |  By ${material.uploadedByName}",
            bodyText = buildString {
                append(material.contentText)
                if (material.pdfUrl.isNotBlank()) {
                    append("\n\nReference PDF / Link:\n")
                    append(material.pdfUrl)
                }
            }
        )
    }

    fun exportProgressReportPdf(
        context: Context,
        studentName: String,
        classId: String,
        attendancePercent: Int,
        results: List<ExamResult>
    ): Result<Uri> {
        val body = buildString {
            append("Student: $studentName\n")
            append("Class / Batch: ${classId.ifBlank { "Assigned Batch" }}\n")
            append("Attendance Rate: $attendancePercent%\n\n")
            append("EXAM RESULTS SUMMARY\n")
            append("--------------------------------------------\n")
            if (results.isEmpty()) {
                append("No exam results recorded yet.\n")
            } else {
                var totalObtained = 0L
                var totalMax = 0L
                results.forEach { r ->
                    totalObtained += r.marksObtained
                    totalMax += r.maxMarks
                    append("${r.examTitle} - ${r.subject}: ${r.marksObtained}/${r.maxMarks} (Grade ${r.grade})\n")
                    if (r.remarks.isNotBlank()) {
                        append("   Remarks: ${r.remarks}\n")
                    }
                }
                val pct = if (totalMax > 0) ((totalObtained * 100) / totalMax) else 0
                append("\nOverall Total: $totalObtained / $totalMax ($pct%)\n")
            }
        }
        return createAndSharePdf(
            context = context,
            fileName = "Lakshya_Progress_${studentName.replace(Regex("[^a-zA-Z0-9]"), "_")}.pdf",
            heading = "Student Progress Report",
            subtitle = "Lakshya Academy — Shakurpur, Delhi – 110034",
            bodyText = body
        )
    }

    private fun createAndSharePdf(
        context: Context,
        fileName: String,
        heading: String,
        subtitle: String,
        bodyText: String
    ): Result<Uri> {
        return try {
            val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val pdfFile = File(pdfDir, fileName)

            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 44

            val headerBgPaint = Paint().apply { color = Color.rgb(21, 59, 158) }
            val academyPaint = Paint().apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val addressPaint = Paint().apply {
                color = Color.rgb(219, 234, 254)
                textSize = 10f
            }
            val titlePaint = Paint().apply {
                color = Color.rgb(15, 27, 51)
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subtitlePaint = Paint().apply {
                color = Color.rgb(71, 85, 105)
                textSize = 11f
            }
            val bodyPaint = TextPaint().apply {
                color = Color.rgb(30, 41, 59)
                textSize = 12f
                isAntiAlias = true
            }

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            // Royal Blue Brand Header
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 92f, headerBgPaint)
            canvas.drawText("LAKSHYA ACADEMY", margin.toFloat(), 44f, academyPaint)
            canvas.drawText("B-Block, House No. 164, Shakurpur, Delhi – 110034", margin.toFloat(), 66f, addressPaint)

            // Document Title & Subtitle
            canvas.drawText(heading.take(70), margin.toFloat(), 132f, titlePaint)
            canvas.drawText(subtitle.take(90), margin.toFloat(), 154f, subtitlePaint)

            // Wrapped Body Content
            val contentWidth = pageWidth - (margin * 2)
            val layout = StaticLayout.Builder
                .obtain(bodyText, 0, bodyText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.15f)
                .build()

            canvas.save()
            canvas.translate(margin.toFloat(), 182f)
            layout.draw(canvas)
            canvas.restore()

            doc.finishPage(page)
            FileOutputStream(pdfFile).use { out -> doc.writeTo(out) }
            doc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, heading)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Save or Share PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareGeneratedBitmap(context: Context, bitmap: Bitmap, title: String): Result<Uri> {
        return try {
            val imgDir = File(context.cacheDir, "images").apply { mkdirs() }
            val file = File(imgDir, "lakshya_visual_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, "Share Study Visual").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
