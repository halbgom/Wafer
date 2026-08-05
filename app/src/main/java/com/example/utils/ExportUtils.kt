package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    suspend fun generateAndShareExcelReport(
        context: Context,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        currencySymbol: String = "JOD",
        currentLanguage: String = "ar"
    ) = withContext(Dispatchers.IO) {
        try {
            val catMap = categories.associateBy { it.id }
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val netBalance = totalIncome - totalExpense

            val xmlBuilder = StringBuilder()
            xmlBuilder.append("""<?xml version="1.0" encoding="UTF-8"?>""").append("\n")
            xmlBuilder.append("""<?mso-application progid="Excel.Sheet"?>""").append("\n")
            xmlBuilder.append("""<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" """)
            xmlBuilder.append("""xmlns:o="urn:schemas-microsoft-com:office:office" """)
            xmlBuilder.append("""xmlns:x="urn:schemas-microsoft-com:office:excel" """)
            xmlBuilder.append("""xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet" """)
            xmlBuilder.append("""xmlns:html="http://www.w3.org/TR/REC-html40">""").append("\n")

            xmlBuilder.append("""  <Styles>""").append("\n")
            xmlBuilder.append("""    <Style ss:ID="Header">""").append("\n")
            xmlBuilder.append("""      <Font ss:Bold="1" ss:Color="#FFFFFF" ss:Size="11"/>""").append("\n")
            xmlBuilder.append("""      <Interior ss:Color="#10B981" ss:Pattern="Solid"/>""").append("\n")
            xmlBuilder.append("""      <Alignment ss:Horizontal="Center" ss:Vertical="Center"/>""").append("\n")
            xmlBuilder.append("""    </Style>""").append("\n")
            xmlBuilder.append("""    <Style ss:ID="Title">""").append("\n")
            xmlBuilder.append("""      <Font ss:Bold="1" ss:Size="16" ss:Color="#0F766E"/>""").append("\n")
            xmlBuilder.append("""      <Alignment ss:Horizontal="Center"/>""").append("\n")
            xmlBuilder.append("""    </Style>""").append("\n")
            xmlBuilder.append("""    <Style ss:ID="Summary">""").append("\n")
            xmlBuilder.append("""      <Font ss:Bold="1" ss:Size="11" ss:Color="#1F2937"/>""").append("\n")
            xmlBuilder.append("""      <Interior ss:Color="#F3F4F6" ss:Pattern="Solid"/>""").append("\n")
            xmlBuilder.append("""    </Style>""").append("\n")
            xmlBuilder.append("""    <Style ss:ID="Income">""").append("\n")
            xmlBuilder.append("""      <Font ss:Color="#059669" ss:Bold="1"/>""").append("\n")
            xmlBuilder.append("""    </Style>""").append("\n")
            xmlBuilder.append("""    <Style ss:ID="Expense">""").append("\n")
            xmlBuilder.append("""      <Font ss:Color="#DC2626" ss:Bold="1"/>""").append("\n")
            xmlBuilder.append("""    </Style>""").append("\n")
            xmlBuilder.append("""  </Styles>""").append("\n")

            xmlBuilder.append("""  <Worksheet ss:Name="تقرير المعاملات">""").append("\n")
            xmlBuilder.append("""    <Table>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="120"/>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="180"/>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="120"/>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="100"/>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="90"/>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="120"/>""").append("\n")
            xmlBuilder.append("""      <Column ss:Width="160"/>""").append("\n")

            xmlBuilder.append("""      <Row ss:Height="30">""").append("\n")
            xmlBuilder.append("""        <Cell ss:MergeAcross="6" ss:StyleID="Title"><Data ss:Type="String">تقرير الميزانية والمعاملات المالية - تطبيق وَفِّر</Data></Cell>""").append("\n")
            xmlBuilder.append("""      </Row>""").append("\n")

            xmlBuilder.append("""      <Row ss:Height="22">""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Summary"><Data ss:Type="String">إجمالي الدخل:</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Income"><Data ss:Type="String">$totalIncome $currencySymbol</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Summary"><Data ss:Type="String">إجمالي المصروفات:</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Expense"><Data ss:Type="String">$totalExpense $currencySymbol</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Summary"><Data ss:Type="String">الصافي:</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Summary"><Data ss:Type="String">$netBalance $currencySymbol</Data></Cell>""").append("\n")
            xmlBuilder.append("""      </Row>""").append("\n")

            xmlBuilder.append("""      <Row><Cell><Data ss:Type="String"></Data></Cell></Row>""").append("\n")

            xmlBuilder.append("""      <Row ss:Height="25">""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">التاريخ</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">الوصف / التاجر</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">الفئة</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">المبلغ ($currencySymbol)</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">نوع العملية</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">طريقة الدفع</Data></Cell>""").append("\n")
            xmlBuilder.append("""        <Cell ss:StyleID="Header"><Data ss:Type="String">الملاحظات</Data></Cell>""").append("\n")
            xmlBuilder.append("""      </Row>""").append("\n")

            for (tx in transactions) {
                val cat = catMap[tx.categoryId]
                val catName = cat?.getLocalizedName(currentLanguage) ?: "عام"
                val typeName = if (tx.type == TransactionType.INCOME) "دخل" else "مصروف"
                val styleId = if (tx.type == TransactionType.INCOME) "Income" else "Expense"
                val methodStr = when (tx.paymentMethod) {
                    PaymentMethod.CASH -> "نقداً"
                    PaymentMethod.CREDIT_CARD -> "بطاقة ائتمان"
                    PaymentMethod.BANK_TRANSFER -> "تحويل بنكي"
                    PaymentMethod.SMS_BANK -> "رسالة بنكية"
                }

                xmlBuilder.append("""      <Row ss:Height="20">""").append("\n")
                xmlBuilder.append("""        <Cell><Data ss:Type="String">${escapeXml(dateFormat.format(Date(tx.dateEpochMs)))}</Data></Cell>""").append("\n")
                xmlBuilder.append("""        <Cell><Data ss:Type="String">${escapeXml(tx.title)}</Data></Cell>""").append("\n")
                xmlBuilder.append("""        <Cell><Data ss:Type="String">${escapeXml(catName)}</Data></Cell>""").append("\n")
                xmlBuilder.append("""        <Cell ss:StyleID="$styleId"><Data ss:Type="Number">${tx.amount}</Data></Cell>""").append("\n")
                xmlBuilder.append("""        <Cell><Data ss:Type="String">${escapeXml(typeName)}</Data></Cell>""").append("\n")
                xmlBuilder.append("""        <Cell><Data ss:Type="String">${escapeXml(methodStr)}</Data></Cell>""").append("\n")
                xmlBuilder.append("""        <Cell><Data ss:Type="String">${escapeXml(tx.notes)}</Data></Cell>""").append("\n")
                xmlBuilder.append("""      </Row>""").append("\n")
            }

            xmlBuilder.append("""    </Table>""").append("\n")
            xmlBuilder.append("""  </Worksheet>""").append("\n")
            xmlBuilder.append("""</Workbook>""").append("\n")

            val fileName = "wafer_financial_report_${System.currentTimeMillis()}.xlsx"
            val file = File(getExportDir(context), fileName)
            FileOutputStream(file).use { out ->
                out.write(xmlBuilder.toString().toByteArray(Charsets.UTF_8))
            }

            shareFile(context, file, "application/vnd.ms-excel", "تقرير المعاملات المالية Excel")
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "خطأ أثناء إنشاء ملف Excel: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    suspend fun generateAndSharePdfReport(
        context: Context,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        currencySymbol: String = "JOD",
        currentLanguage: String = "ar"
    ) = withContext(Dispatchers.IO) {
        try {
            val catMap = categories.associateBy { it.id }
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val netBalance = totalIncome - totalExpense

            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            val paint = Paint()
            val textPaint = Paint().apply {
                isAntiAlias = true
                textSize = 10f
                color = Color.BLACK
            }

            fun drawHeader(canvas: Canvas) {
                paint.color = Color.parseColor("#0F766E")
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 100f, paint)

                textPaint.color = Color.WHITE
                textPaint.textSize = 20f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("وَفِّر - WAFER", 30f, 40f, textPaint)

                textPaint.textSize = 11f
                textPaint.typeface = Typeface.DEFAULT
                canvas.drawText("تقرير الميزانية والمعاملات المالية", 30f, 62f, textPaint)
                canvas.drawText("تاريخ التقرير: ${dateFormat.format(Date())}", 30f, 82f, textPaint)

                paint.color = Color.parseColor("#F3F4F6")
                val summaryRect = RectF(30f, 115f, (pageWidth - 30).toFloat(), 165f)
                canvas.drawRoundRect(summaryRect, 10f, 10f, paint)

                textPaint.color = Color.parseColor("#1F2937")
                textPaint.textSize = 10f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

                val summaryText = "إجمالي الدخل: ${String.format("%.1f", totalIncome)} $currencySymbol  |  إجمالي المصروفات: ${String.format("%.1f", totalExpense)} $currencySymbol  |  الصافي: ${String.format("%.1f", netBalance)} $currencySymbol"
                canvas.drawText(summaryText, 45f, 142f, textPaint)
            }

            fun drawTableHeader(canvas: Canvas, yPos: Float) {
                paint.color = Color.parseColor("#10B981")
                canvas.drawRect(30f, yPos, (pageWidth - 30).toFloat(), yPos + 25f, paint)

                textPaint.color = Color.WHITE
                textPaint.textSize = 10f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

                canvas.drawText("التاريخ", 40f, yPos + 16f, textPaint)
                canvas.drawText("الوصف / التاجر", 140f, yPos + 16f, textPaint)
                canvas.drawText("الفئة", 290f, yPos + 16f, textPaint)
                canvas.drawText("المبلغ ($currencySymbol)", 380f, yPos + 16f, textPaint)
                canvas.drawText("النوع", 470f, yPos + 16f, textPaint)
                canvas.drawText("طريقة الدفع", 520f, yPos + 16f, textPaint)
            }

            fun drawFooter(canvas: Canvas, pNum: Int) {
                textPaint.color = Color.GRAY
                textPaint.textSize = 9f
                textPaint.typeface = Typeface.DEFAULT
                canvas.drawText("صفحة $pNum - تم استخراج التقرير آلياً عبر تطبيق وَفِّر لإدارة الراتب", 30f, pageHeight - 20f, textPaint)
            }

            drawHeader(canvas)
            var currentY = 180f
            drawTableHeader(canvas, currentY)
            currentY += 25f

            textPaint.typeface = Typeface.DEFAULT
            var rowIndex = 0

            for (tx in transactions) {
                if (currentY > pageHeight - 60f) {
                    drawFooter(canvas, pageNumber)
                    pdfDocument.finishPage(page)

                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas

                    drawHeader(canvas)
                    currentY = 180f
                    drawTableHeader(canvas, currentY)
                    currentY += 25f
                }

                if (rowIndex % 2 == 1) {
                    paint.color = Color.parseColor("#F9FAFB")
                    canvas.drawRect(30f, currentY, (pageWidth - 30).toFloat(), currentY + 22f, paint)
                }

                textPaint.color = Color.parseColor("#374151")
                textPaint.textSize = 9f

                val catName = catMap[tx.categoryId]?.getLocalizedName(currentLanguage) ?: "عام"
                val methodStr = when (tx.paymentMethod) {
                    PaymentMethod.CASH -> "نقداً"
                    PaymentMethod.CREDIT_CARD -> "فيزا"
                    PaymentMethod.BANK_TRANSFER -> "بنكي"
                    PaymentMethod.SMS_BANK -> "SMS"
                }

                canvas.drawText(SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date(tx.dateEpochMs)), 40f, currentY + 14f, textPaint)
                canvas.drawText(tx.title.take(20), 140f, currentY + 14f, textPaint)
                canvas.drawText(catName.take(14), 290f, currentY + 14f, textPaint)

                if (tx.type == TransactionType.INCOME) {
                    textPaint.color = Color.parseColor("#059669")
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText("+${String.format("%.1f", tx.amount)}", 380f, currentY + 14f, textPaint)
                    canvas.drawText("دخل", 470f, currentY + 14f, textPaint)
                } else {
                    textPaint.color = Color.parseColor("#DC2626")
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText("-${String.format("%.1f", tx.amount)}", 380f, currentY + 14f, textPaint)
                    canvas.drawText("مصروف", 470f, currentY + 14f, textPaint)
                }

                textPaint.color = Color.parseColor("#374151")
                textPaint.typeface = Typeface.DEFAULT
                canvas.drawText(methodStr, 520f, currentY + 14f, textPaint)

                currentY += 22f
                rowIndex++
            }

            drawFooter(canvas, pageNumber)
            pdfDocument.finishPage(page)

            val fileName = "wafer_financial_report_${System.currentTimeMillis()}.pdf"
            val file = File(getExportDir(context), fileName)
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            shareFile(context, file, "application/pdf", "تقرير المصروفات PDF")
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "خطأ أثناء إنشاء ملف PDF: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun getExportDir(context: Context): File {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return if (downloadsDir != null && downloadsDir.exists()) downloadsDir else context.cacheDir
    }

    private suspend fun shareFile(context: Context, file: File, mimeType: String, subject: String) {
        withContext(Dispatchers.Main) {
            try {
                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )

                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    putExtra(Intent.EXTRA_TEXT, "تم تصدير التقرير المالي بنجاح من تطبيق وَفِّر.")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(sendIntent, "مشاركة التقرير عبر")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)

                Toast.makeText(context, "تم حفظ الملف بنجاح: ${file.name}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "تم إنشاء الملف (${file.name})", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun escapeXml(input: String): String {
        return input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    fun shareBackupJson(context: Context, jsonContent: String) {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, jsonContent)
            putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية مشفرة - تطبيق وفر WAFER")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "تصدير النسخة الاحتياطية عبر")
        context.startActivity(shareIntent)
    }

    fun exportAndShareCsvExcel(context: Context, csvContent: String) {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, csvContent)
            putExtra(Intent.EXTRA_SUBJECT, "تقرير المصروفات - صيغة Excel/CSV")
            type = "text/csv"
        }
        try {
            val shareIntent = Intent.createChooser(sendIntent, "مشاركة تقرير Excel/CSV")
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "تم تجهيز التقرير بنجاح", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportAndSharePdfReport(context: Context, reportContent: String) {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, reportContent)
            putExtra(Intent.EXTRA_SUBJECT, "تقرير المصروفات PDF - تطبيق وفر")
            type = "text/plain"
        }
        try {
            val shareIntent = Intent.createChooser(sendIntent, "مشاركة التقرير PDF")
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "تم تجهيز التقرير PDF بنجاح", Toast.LENGTH_SHORT).show()
        }
    }
}
