package com.mahdidavar.expensesmanagement.feature.exportData.domain


import javax.inject.Inject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ExportExcelGenerator @Inject constructor() {

    fun generate(
        data: ExportData,
        outputDirectory: File
    ): File {

        // بررسی پوشه خروجی
        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            throw IOException("امکان ایجاد پوشه خروجی وجود ندارد.")
        }

        if (!outputDirectory.isDirectory) {
            throw IOException("مسیر انتخاب‌شده یک پوشه نیست.")
        }

        val outputFile = File(
            outputDirectory,
            "ExpensesManagement_${System.currentTimeMillis()}.xlsx"
        )

        // ساخت اطلاعات شیت فاکتورها
        val invoiceRows = buildList<List<Any?>> {

            add(
                listOf(
                    "ردیف",
                    "شناسه",
                    "تاریخ شمسی",
                    "ساعت",
                    "دسته‌بندی",
                    "زیردسته‌بندی",
                    "توضیحات",
                    "مبلغ (تومان)"
                )
            )

            data.invoices.forEachIndexed { index, invoice ->

                add(
                    listOf(
                        index + 1,
                        invoice.id,
                        invoice.persianDate,
                        invoice.time,
                        invoice.category,
                        invoice.subCategory,
                        invoice.des.orEmpty(),
                        invoice.price
                    )
                )
            }
        }

        // ساخت اطلاعات شیت بودجه‌ها
        val budgetRows = buildList<List<Any?>> {

            add(
                listOf(
                    "ردیف",
                    "سال شمسی",
                    "ماه",
                    "مبلغ (تومان)"
                )
            )

            data.budget.forEachIndexed { index, budget ->

                add(
                    listOf(
                        index + 1,
                        budget.year,
                        budget.month,
                        budget.amount
                    )
                )
            }
        }

        try {

            ZipOutputStream(
                BufferedOutputStream(
                    FileOutputStream(outputFile)
                )
            ).use { zip ->

                addEntry(
                    zip,
                    "[Content_Types].xml",
                    contentTypesXml
                )

                addEntry(
                    zip,
                    "_rels/.rels",
                    rootRelationshipsXml
                )

                addEntry(
                    zip,
                    "xl/workbook.xml",
                    workbookXml
                )

                addEntry(
                    zip,
                    "xl/_rels/workbook.xml.rels",
                    workbookRelationshipsXml
                )

                addEntry(
                    zip,
                    "xl/styles.xml",
                    stylesXml
                )

                // شیت اول: فاکتورها
                addEntry(
                    zip,
                    "xl/worksheets/sheet1.xml",
                    createWorksheet(
                        rows = invoiceRows,
                        columnWidths = listOf(
                            8, 12, 16, 12,
                            18, 20, 35, 20
                        ),
                        amountColumn = 7
                    )
                )

                // شیت دوم: بودجه‌ها
                addEntry(
                    zip,
                    "xl/worksheets/sheet2.xml",
                    createWorksheet(
                        rows = budgetRows,
                        columnWidths = listOf(
                            8, 14, 12, 22
                        ),
                        amountColumn = 3
                    )
                )
            }

            return outputFile

        } catch (exception: Exception) {

            outputFile.delete()

            throw exception
        }
    }

    // افزودن فایل به بسته Excel
    private fun addEntry(
        zip: ZipOutputStream,
        path: String,
        content: String
    ) {
        zip.putNextEntry(ZipEntry(path))

        zip.write(
            content.toByteArray(Charsets.UTF_8)
        )

        zip.closeEntry()
    }

    // ایجاد XML مربوط به هر شیت
    private fun createWorksheet(
        rows: List<List<Any?>>,
        columnWidths: List<Int>,
        amountColumn: Int
    ): String {

        val safeRows = rows.ifEmpty {
            listOf(emptyList())
        }

        val lastRow = safeRows.size

        val columnXml = columnWidths.mapIndexed { index, width ->

            val column = index + 1

            """<col min="$column" max="$column" width="$width" customWidth="1"/>"""
        }.joinToString("")

        val rowXml = safeRows.mapIndexed { rowIndex, row ->

            val cells = row.mapIndexed { columnIndex, value ->

                val reference = "${columnName(columnIndex + 1)}${rowIndex + 1}"

                when {

                    // عنوان ستون‌ها
                    rowIndex == 0 -> {
                        textCell(
                            reference,
                            value?.toString().orEmpty(),
                            styleId = 1
                        )
                    }

                    // مبالغ با قالب عددی
                    columnIndex == amountColumn && value is Number -> {
                        numberCell(
                            reference,
                            value.toString(),
                            styleId = 2
                        )
                    }

                    // سایر اعداد
                    value is Number -> {
                        numberCell(
                            reference,
                            value.toString()
                        )
                    }

                    // متن‌ها
                    else -> {
                        textCell(
                            reference,
                            value?.toString().orEmpty()
                        )
                    }
                }

            }.joinToString("")

            val rowHeight = if (rowIndex == 0) {
                """ ht="28" customHeight="1""""
            } else {
                ""
            }

            """<row r="${rowIndex + 1}"$rowHeight>$cells</row>"""

        }.joinToString("")

        val lastColumn = columnName(columnWidths.size)

        val autoFilter = if (lastRow > 1) {
            """<autoFilter ref="A1:${lastColumn}$lastRow"/>"""
        } else {
            ""
        }

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                <dimension ref="A1:${lastColumn}$lastRow"/>
                <sheetViews>
                    <sheetView workbookViewId="0" rightToLeft="1"/>
                </sheetViews>
                <sheetFormatPr defaultRowHeight="22"/>
                <cols>$columnXml</cols>
                <sheetData>$rowXml</sheetData>
                $autoFilter
            </worksheet>
        """.trimIndent().trimStart()
    }

    // ساخت سلول متنی
    private fun textCell(
        reference: String,
        value: String,
        styleId: Int = 0
    ): String {

        val style = if (styleId > 0) {
            """ s="$styleId""""
        } else {
            ""
        }

        return """
            <c r="$reference" t="inlineStr"$style>
                <is>
                    <t xml:space="preserve">${escapeXml(value)}</t>
                </is>
            </c>
        """.trimIndent()
    }

    // ساخت سلول عددی
    private fun numberCell(
        reference: String,
        value: String,
        styleId: Int = 0
    ): String {

        val style = if (styleId > 0) {
            """ s="$styleId""""
        } else {
            ""
        }

        return """<c r="$reference"$style><v>$value</v></c>"""
    }

    // تبدیل شماره ستون به حروف Excel
    private fun columnName(number: Int): String {

        var value = number
        val result = StringBuilder()

        while (value > 0) {

            val remainder = (value - 1) % 26

            result.insert(
                0,
                ('A'.code + remainder).toChar()
            )

            value = (value - 1) / 26
        }

        return result.toString()
    }

    // جلوگیری از خراب شدن XML توسط متن کاربران
    private fun escapeXml(value: String): String {

        return buildString {

            value.forEach { char ->

                when (char) {

                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&apos;")

                    else -> {
                        if (
                            char.code == 9 ||
                            char.code == 10 ||
                            char.code == 13 ||
                            char.code >= 32
                        ) {
                            append(char)
                        } else {
                            append(' ')
                        }
                    }
                }
            }
        }
    }

    companion object {

        private val contentTypesXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                <Default Extension="xml" ContentType="application/xml"/>
                <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
            </Types>
        """.trimIndent()

        private val rootRelationshipsXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                <Relationship
                    Id="rId1"
                    Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument"
                    Target="xl/workbook.xml"/>
            </Relationships>
        """.trimIndent()

        private val workbookXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <workbook
                xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">

                <bookViews>
                    <workbookView/>
                </bookViews>

                <sheets>
                    <sheet name="فاکتورها" sheetId="1" r:id="rId1"/>
                    <sheet name="بودجه‌ها" sheetId="2" r:id="rId2"/>
                </sheets>
            </workbook>
        """.trimIndent()

        private val workbookRelationshipsXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">

                <Relationship
                    Id="rId1"
                    Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet"
                    Target="worksheets/sheet1.xml"/>

                <Relationship
                    Id="rId2"
                    Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet"
                    Target="worksheets/sheet2.xml"/>

                <Relationship
                    Id="rId3"
                    Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles"
                    Target="styles.xml"/>

            </Relationships>
        """.trimIndent()

        // قالب‌بندی عنوان ستون‌ها و مبالغ
        private val stylesXml = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">

                <numFmts count="1">
                    <numFmt numFmtId="164" formatCode="#,##0"/>
                </numFmts>

                <fonts count="2">
                    <font>
                        <sz val="11"/>
                        <color theme="1"/>
                        <name val="Aptos"/>
                    </font>

                    <font>
                        <b/>
                        <sz val="11"/>
                        <color rgb="FFFFFFFF"/>
                        <name val="Aptos"/>
                    </font>
                </fonts>

                <fills count="2">
                    <fill>
                        <patternFill patternType="none"/>
                    </fill>

                    <fill>
                        <patternFill patternType="solid">
                            <fgColor rgb="FF19C49A"/>
                            <bgColor indexed="64"/>
                        </patternFill>
                    </fill>
                </fills>

                <borders count="1">
                    <border>
                        <left/>
                        <right/>
                        <top/>
                        <bottom/>
                        <diagonal/>
                    </border>
                </borders>

                <cellStyleXfs count="1">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
                </cellStyleXfs>

                <cellXfs count="3">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>

                    <xf
                        numFmtId="0"
                        fontId="1"
                        fillId="1"
                        borderId="0"
                        xfId="0"
                        applyFont="1"
                        applyFill="1"
                        applyAlignment="1">
                        <alignment horizontal="center" vertical="center" wrapText="1"/>
                    </xf>

                    <xf
                        numFmtId="164"
                        fontId="0"
                        fillId="0"
                        borderId="0"
                        xfId="0"
                        applyNumberFormat="1"/>
                </cellXfs>

                <cellStyles count="1">
                    <cellStyle name="Normal" xfId="0" builtinId="0"/>
                </cellStyles>

            </styleSheet>
        """.trimIndent()
    }
}
