package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    /**
     * Generates a clean A4-sized PDF file in app cache (`pdfs/`) using Android's built-in PdfDocument.
     * Requires zero storage permissions and works 100% offline.
     */
    fun exportBudgetPdf(
        context: Context,
        budget: BudgetEntity,
        items: List<BudgetItemEntity>
    ): File {
        val summary = BudgetCalculator.summarize(budget, items)
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D2137") }
        val orangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EA580C") }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11f
            isFakeBoldText = true
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            isFakeBoldText = true
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 10f
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        // Top banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 86f, navyPaint)
        canvas.drawRect(0f, 82f, pageWidth.toFloat(), 88f, orangePaint)
        canvas.drawText("ConstruyeIA", margin, 38f, headerTextPaint)
        canvas.drawText("Presupuesto de construcción (estimación offline)", margin, 58f, headerSubPaint)

        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(budget.updatedAt))
        canvas.drawText("Fecha: $dateStr", pageWidth - margin - 135f, 58f, headerSubPaint)

        var y = 122f
        boldPaint.textSize = 15f
        canvas.drawText(budget.title, margin, y, boldPaint)
        boldPaint.textSize = 11f
        y += 18f
        if (budget.note.isNotBlank()) {
            canvas.drawText("Nota: ${budget.note}", margin, y, mutedPaint)
            y += 16f
        }
        canvas.drawText("Moneda: ${budget.currency}", margin, y, mutedPaint)
        y += 22f

        // Table header
        val tableHeaderBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EEF3F8") }
        canvas.drawRect(margin, y - 14f, pageWidth - margin, y + 10f, tableHeaderBg)
        canvas.drawText("Material / Concepto", margin + 6f, y, boldPaint)
        canvas.drawText("Cant.", 310f, y, boldPaint)
        canvas.drawText("P. Unit.", 375f, y, boldPaint)
        canvas.drawText("Importe", 465f, y, boldPaint)
        y += 22f

        fun startNextPage() {
            doc.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = doc.startPage(pageInfo)
            canvas = page.canvas
            y = 54f
        }

        if (items.isEmpty()) {
            canvas.drawText("Sin materiales añadidos.", margin + 6f, y, mutedPaint)
            y += 20f
        } else {
            items.forEach { item ->
                if (y > pageHeight - 130f) startNextPage()
                val label = if (item.name.length > 38) item.name.take(35) + "..." else item.name
                val lineTotal = NumberFmt.round2(item.quantity * item.unitPrice)
                canvas.drawText(label, margin + 6f, y, textPaint)
                canvas.drawText("${NumberFmt.format(item.quantity)} ${item.unit}", 310f, y, textPaint)
                canvas.drawText(NumberFmt.format(item.unitPrice, 2), 375f, y, textPaint)
                canvas.drawText(NumberFmt.format(lineTotal, 2), 465f, y, textPaint)
                y += 10f
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 16f
            }
        }

        y += 12f
        if (y > pageHeight - 150f) startNextPage()

        // Totals box
        val rightX = 340f
        canvas.drawText("Subtotal materiales:", rightX, y, textPaint)
        canvas.drawText(NumberFmt.money(summary.materialsSubtotal, budget.currency), 460f, y, textPaint)
        y += 18f
        if (summary.laborCost > 0) {
            canvas.drawText("Mano de obra:", rightX, y, textPaint)
            canvas.drawText(NumberFmt.money(summary.laborCost, budget.currency), 460f, y, textPaint)
            y += 18f
        }
        if (summary.extraCost > 0) {
            canvas.drawText("Gastos adicionales:", rightX, y, textPaint)
            canvas.drawText(NumberFmt.money(summary.extraCost, budget.currency), 460f, y, textPaint)
            y += 18f
        }
        if (summary.discountAmount > 0) {
            canvas.drawText("Descuento (${NumberFmt.format(budget.discountPercent, 1)}%):", rightX, y, textPaint)
            canvas.drawText("-${NumberFmt.money(summary.discountAmount, budget.currency)}", 460f, y, textPaint)
            y += 18f
        }

        y += 4f
        canvas.drawRect(rightX - 10f, y - 15f, pageWidth - margin, y + 12f, navyPaint)
        val totalTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            isFakeBoldText = true
        }
        canvas.drawText("TOTAL ESTIMADO:", rightX, y + 3f, totalTextPaint)
        canvas.drawText(NumberFmt.money(summary.total, budget.currency), 455f, y + 3f, totalTextPaint)

        // Footer disclaimer
        val footerY = pageHeight - 48f
        canvas.drawLine(margin, footerY - 12f, pageWidth - margin, footerY - 12f, linePaint)
        canvas.drawText(
            "Aviso: Este presupuesto es una estimación basada en datos introducidos manualmente.",
            margin,
            footerY,
            mutedPaint
        )
        canvas.drawText(
            "No constituye diseño estructural ni sustituye la evaluación de un profesional cualificado.",
            margin,
            footerY + 13f,
            mutedPaint
        )

        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeName = budget.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifEmpty { "presupuesto" }
        val file = File(dir, "ConstruyeIA_${safeName}_${budget.id}.pdf")
        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()
        return file
    }

    fun shareFile(context: Context, file: File, subject: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir presupuesto PDF"))
    }

    fun shareText(context: Context, text: String, subject: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir"))
    }
}
