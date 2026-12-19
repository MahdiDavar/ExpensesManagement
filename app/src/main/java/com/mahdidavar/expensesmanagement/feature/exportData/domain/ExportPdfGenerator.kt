package com.mahdidavar.expensesmanagement.feature.exportData.domain

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.text.BidiFormatter
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale
import javax.inject.Inject

class ExportPdfGenerator @Inject constructor() {

    fun generate(
        data: ExportData,
        outputDirectory: File
    ): File {

        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            throw IOException("امکان ایجاد پوشه خروجی وجود ندارد.")
        }

        if (!outputDirectory.isDirectory) {
            throw IOException("مسیر خروجی پوشه معتبر نیست.")
        }

        val outputFile = File(
            outputDirectory,
            "ExpensesManagement_${System.currentTimeMillis()}.pdf"
        )

        val document = PdfDocument()

        try {

            val writer = PdfReportWriter(document)

            writer.start()

            // خلاصه گزارش
            writer.drawSectionTitle("خلاصه گزارش")

            writer.drawParagraph(
                text = "تعداد فاکتورها: ${formatNumber(data.invoices.size)}",
                bold = true
            )

            writer.drawParagraph(
                text = "تعداد بودجه‌های ثبت‌شده: ${formatNumber(data.budget.size)}",
                bold = true
            )

            writer.drawDivider()

            // بخش فاکتورها
            writer.drawSectionTitle("گزارش فاکتورها")

            if (data.invoices.isEmpty()) {

                writer.drawParagraph(
                    text = "هیچ فاکتوری برای نمایش وجود ندارد."
                )

            } else {

                data.invoices.forEachIndexed { index, invoice ->

                    writer.drawParagraph(
                        text = "فاکتور شماره ${formatNumber(index + 1)}",
                        fontSize = 15f,
                        bold = true,
                        color = COLOR_PRIMARY
                    )

                    writer.drawParagraph(
                        text = "شناسه: ${formatNumber(invoice.id)}"
                    )

                    // نمایش تاریخ شمسی
                    writer.drawParagraph(
                        text = "تاریخ: ${invoice.persianDate}"
                    )
                    // جلوگیری از جابه‌جایی ساعت در متن RTL
                    val formattedTime = BidiFormatter
                        .getInstance(true)
                        .unicodeWrap(invoice.time)
                    // نمایش ساعت با حفظ ترتیب چپ به راست
                    writer.drawParagraph(
                        text = "ساعت: $formattedTime"
                    )

                    writer.drawParagraph(
                        text = "دسته‌بندی: ${invoice.category}     زیردسته: ${invoice.subCategory}"
                    )

                    writer.drawParagraph(
                        text = "مبلغ: ${formatAmount(invoice.price)} تومان",
                        bold = true,
                        color = COLOR_PRIMARY
                    )

                    invoice.des
                        ?.takeIf { it.isNotBlank() }
                        ?.let { description ->

                            writer.drawParagraph(
                                text = "توضیحات: $description"
                            )
                        }

                    writer.drawDivider()
                }
            }

            // بخش بودجه‌ها
            writer.drawSectionTitle("گزارش بودجه‌های ماهانه")

            if (data.budget.isEmpty()) {

                writer.drawParagraph(
                    text = "هیچ بودجه‌ای برای نمایش وجود ندارد."
                )

            } else {

                data.budget.forEachIndexed { index, budget ->

                    writer.drawParagraph(
                        text = "بودجه شماره ${formatNumber(index + 1)}",
                        fontSize = 15f,
                        bold = true,
                        color = COLOR_PRIMARY
                    )

                    writer.drawParagraph(
                        text = "ماه: ${persianMonthName(budget.month)} ${formatNumber(budget.year)}"
                    )

                    writer.drawParagraph(
                        text = "مبلغ بودجه: ${formatAmount(budget.amount)} تومان",
                        bold = true,
                        color = COLOR_PRIMARY
                    )

                    writer.drawDivider()
                }
            }

            writer.finish()

            FileOutputStream(outputFile).use { output ->
                document.writeTo(output)
            }

            check(outputFile.exists() && outputFile.length() > 0L) {
                "فایل PDF به‌درستی تولید نشد."
            }

            return outputFile

        } catch (exception: Exception) {

            outputFile.delete()
            throw exception

        } finally {

            document.close()
        }
    }

    private class PdfReportWriter(
        private val document: PdfDocument
    ) {

        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas? = null

        private var cursorY = 0f

        fun start() {
            startPage()
        }

        private fun startPage() {

            pageNumber++

            val pageInfo = PdfDocument.PageInfo.Builder(
                PAGE_WIDTH,
                PAGE_HEIGHT,
                pageNumber
            ).create()

            currentPage = document.startPage(pageInfo)
            canvas = currentPage?.canvas

            canvas?.drawColor(COLOR_WHITE)

            drawHeader()

            cursorY = CONTENT_TOP
        }

        private fun finishPage() {

            val pageCanvas = canvas ?: return

            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_SECONDARY
                textSize = 9f
                textAlign = Paint.Align.CENTER
            }

            pageCanvas.drawText(
                "ExpensesManagement  |  ${formatNumber(pageNumber)}",
                PAGE_WIDTH / 2f,
                PAGE_HEIGHT - 22f,
                footerPaint
            )

            currentPage?.let {
                document.finishPage(it)
            }

            currentPage = null
            canvas = null
        }

        fun finish() {
            finishPage()
        }

        private fun drawHeader() {

            val pageCanvas = canvas ?: return

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_PRIMARY
                style = Paint.Style.FILL
            }

            pageCanvas.drawRoundRect(
                RectF(
                    MARGIN.toFloat(),
                    28f,
                    PAGE_WIDTH - MARGIN.toFloat(),
                    112f
                ),
                16f,
                16f,
                headerPaint
            )

            drawLayoutAt(
                pageCanvas = pageCanvas,
                text = "گزارش اطلاعات مالی",
                x = MARGIN + 16f,
                y = 43f,
                width = CONTENT_WIDTH - 32,
                fontSize = 21f,
                bold = true,
                color = COLOR_WHITE
            )

            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_WHITE
                textSize = 10f
                typeface = Typeface.create(
                    "sans-serif",
                    Typeface.NORMAL
                )
            }

            pageCanvas.drawText(
                "ExpensesManagement",
                MARGIN + 18f,
                96f,
                brandPaint
            )
        }

        fun drawSectionTitle(title: String) {

            ensureSpace(48f)

            val pageCanvas = canvas ?: return

            val rectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_LIGHT_GREEN
                style = Paint.Style.FILL
            }

            pageCanvas.drawRoundRect(
                RectF(
                    MARGIN.toFloat(),
                    cursorY,
                    PAGE_WIDTH - MARGIN.toFloat(),
                    cursorY + 34f
                ),
                9f,
                9f,
                rectPaint
            )

            drawLayoutAt(
                pageCanvas = pageCanvas,
                text = title,
                x = MARGIN + 12f,
                y = cursorY + 7f,
                width = CONTENT_WIDTH - 24,
                fontSize = 13f,
                bold = true,
                color = COLOR_PRIMARY
            )

            cursorY += 46f
        }

        fun drawParagraph(
            text: String,
            fontSize: Float = 11f,
            bold: Boolean = false,
            color: Int = COLOR_TEXT
        ) {

            val layout = createLayout(
                text = text,
                width = CONTENT_WIDTH,
                fontSize = fontSize,
                bold = bold,
                color = color
            )

            // رسم خط به خط برای جلوگیری از قطع شدن متن
            // در انتهای صفحات
            for (lineIndex in 0 until layout.lineCount) {

                val lineTop = layout.getLineTop(lineIndex)
                val lineBottom = layout.getLineBottom(lineIndex)

                val lineHeight = (
                        lineBottom - lineTop
                        ).toFloat().coerceAtLeast(1f)

                ensureSpace(lineHeight)

                val pageCanvas = canvas ?: return

                pageCanvas.save()

                pageCanvas.translate(
                    MARGIN.toFloat(),
                    cursorY - lineTop
                )

                pageCanvas.clipRect(
                    0f,
                    lineTop.toFloat(),
                    CONTENT_WIDTH.toFloat(),
                    lineBottom.toFloat()
                )

                layout.draw(pageCanvas)

                pageCanvas.restore()

                cursorY += lineHeight
            }

            cursorY += 5f
        }

        fun drawDivider() {

            ensureSpace(12f)

            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_DIVIDER
                strokeWidth = 1f
            }

            canvas?.drawLine(
                MARGIN.toFloat(),
                cursorY + 3f,
                PAGE_WIDTH - MARGIN.toFloat(),
                cursorY + 3f,
                dividerPaint
            )

            cursorY += 13f
        }

        private fun ensureSpace(requiredHeight: Float) {

            if (cursorY + requiredHeight > PAGE_HEIGHT - BOTTOM_MARGIN) {

                finishPage()

                startPage()
            }
        }

        private fun createLayout(
            text: String,
            width: Int,
            fontSize: Float,
            bold: Boolean,
            color: Int
        ): StaticLayout {

            val paint = TextPaint(
                Paint.ANTI_ALIAS_FLAG
            ).apply {

                textSize = fontSize
                this.color = color

                typeface = Typeface.create(
                    "sans-serif",
                    if (bold) Typeface.BOLD else Typeface.NORMAL
                )
            }

            return StaticLayout.Builder.obtain(
                text,
                0,
                text.length,
                paint,
                width
            )
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(false)
                .setLineSpacing(2f, 1.15f)
                .build()
        }

        private fun drawLayoutAt(
            pageCanvas: Canvas,
            text: String,
            x: Float,
            y: Float,
            width: Int,
            fontSize: Float,
            bold: Boolean,
            color: Int
        ) {

            val layout = createLayout(
                text = text,
                width = width,
                fontSize = fontSize,
                bold = bold,
                color = color
            )

            pageCanvas.save()

            pageCanvas.translate(x, y)
            layout.draw(pageCanvas)

            pageCanvas.restore()
        }
    }

    companion object {

        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842

        private const val MARGIN = 36
        private const val BOTTOM_MARGIN = 48

        private const val CONTENT_WIDTH =
            PAGE_WIDTH - (MARGIN * 2)

        private const val CONTENT_TOP = 132f

        private const val COLOR_PRIMARY = 0xFF19C49A.toInt()
        private const val COLOR_LIGHT_GREEN = 0xFFE8F8F3.toInt()
        private const val COLOR_WHITE = 0xFFFFFFFF.toInt()
        private const val COLOR_TEXT = 0xFF273746.toInt()
        private const val COLOR_SECONDARY = 0xFF83919B.toInt()
        private const val COLOR_DIVIDER = 0xFFE2EAE7.toInt()

        private fun formatAmount(amount: Long): String {
            return formatNumber(
                String.format(Locale.US, "%,d", amount)
            )
        }

        private fun formatNumber(value: Int): String {
            return formatNumber(value.toString())
        }

        private fun formatNumber(value: String): String {

            return buildString {

                value.forEach { char ->

                    append(
                        if (char in '0'..'9') {
                            ('۰'.code + char.code - '0'.code).toChar()
                        } else {
                            char
                        }
                    )
                }
            }
        }

        private fun persianMonthName(month: Int): String {

            val months = listOf(
                "فروردین",
                "اردیبهشت",
                "خرداد",
                "تیر",
                "مرداد",
                "شهریور",
                "مهر",
                "آبان",
                "آذر",
                "دی",
                "بهمن",
                "اسفند"
            )

            return months.getOrNull(month - 1) ?: "نامشخص"
        }
    }
}
