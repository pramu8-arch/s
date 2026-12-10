package com.example.util

import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ExcelExporter {

    fun writeTransactionsXlsx(
        outputStream: OutputStream,
        transactions: List<TransactionWithItems>,
        settings: StoreSettingsEntity,
    ) {
        ZipOutputStream(outputStream).use { zip ->
            writeEntry(zip, "[Content_Types].xml", contentTypesXml())
            writeEntry(zip, "_rels/.rels", rootRelsXml())
            writeEntry(zip, "xl/workbook.xml", workbookXml())
            writeEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml())
            writeEntry(zip, "xl/styles.xml", stylesXml())
            writeEntry(zip, "xl/worksheets/sheet1.xml", sheetXml(transactions, settings))
        }
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun escapeXml(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> if (ch.code >= 0x20 || ch == '\n' || ch == '\r' || ch == '\t') {
                    sb.append(ch)
                }
            }
        }
        return sb.toString()
    }

    private fun colName(indexZeroBased: Int): String {
        var idx = indexZeroBased
        val sb = StringBuilder()
        while (idx >= 0) {
            sb.append(('A'.code + (idx % 26)).toChar())
            idx = (idx / 26) - 1
        }
        return sb.reverse().toString()
    }

    private fun stringCell(row: Int, col: Int, value: String, style: Int = 0): String {
        val ref = "${colName(col)}$row"
        return """<c r="$ref" t="inlineStr" s="$style"><is><t>${escapeXml(value)}</t></is></c>"""
    }

    private fun numberCell(row: Int, col: Int, value: Long, style: Int = 0): String {
        val ref = "${colName(col)}$row"
        return """<c r="$ref" s="$style"><v>$value</v></c>"""
    }

    private fun sheetXml(
        transactions: List<TransactionWithItems>,
        settings: StoreSettingsEntity,
    ): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append(
            """
            <cols>
                <col min="1" max="1" width="18" customWidth="1"/>
                <col min="2" max="2" width="22" customWidth="1"/>
                <col min="3" max="3" width="20" customWidth="1"/>
                <col min="4" max="4" width="18" customWidth="1"/>
                <col min="5" max="5" width="12" customWidth="1"/>
                <col min="6" max="6" width="16" customWidth="1"/>
                <col min="7" max="7" width="38" customWidth="1"/>
                <col min="8" max="8" width="22" customWidth="1"/>
                <col min="9" max="9" width="16" customWidth="1"/>
                <col min="10" max="10" width="18" customWidth="1"/>
                <col min="11" max="11" width="18" customWidth="1"/>
                <col min="12" max="12" width="16" customWidth="1"/>
            </cols>
            <sheetData>
            """.trimIndent()
        )

        // Row 1: Title
        sb.append("""<row r="1">""")
        sb.append(stringCell(1, 0, "Laporan Transaksi - ${settings.storeName}", style = 1))
        sb.append("</row>")

        // Row 2: Export timestamp
        sb.append("""<row r="2">""")
        sb.append(stringCell(2, 0, "Diekspor: ${Formatters.formatDateTime(System.currentTimeMillis())}"))
        sb.append("</row>")

        // Row 4: Table Headers
        val headers = listOf(
            "No. Struk",
            "Tanggal & Waktu",
            "Pemesan / Meja",
            "Member",
            "Diskon (%)",
            "Potongan (Rp)",
            "Detail Pesanan",
            "Catatan",
            "Metode Bayar",
            "Total Belanja (Rp)",
            "Uang Dibayar (Rp)",
            "Kembalian (Rp)",
        )
        sb.append("""<row r="4">""")
        headers.forEachIndexed { c, title ->
            sb.append(stringCell(4, c, title, style = 1))
        }
        sb.append("</row>")

        var rowNum = 5
        var grandTotal = 0L
        var grandDiscount = 0L

        transactions.forEach { txWithItems ->
            val tx = txWithItems.transaction
            val itemsSummary = txWithItems.items.joinToString(", ") { item ->
                "${item.quantity}x ${item.menuNameSnapshot}"
            }
            grandTotal += tx.totalAmount
            grandDiscount += tx.discountAmount

            sb.append("""<row r="$rowNum">""")
            sb.append(stringCell(rowNum, 0, tx.invoiceNumber))
            sb.append(stringCell(rowNum, 1, Formatters.formatDateTime(tx.createdAtMillis)))
            sb.append(stringCell(rowNum, 2, tx.customerNameOrTable.ifBlank { "-" }))
            sb.append(stringCell(rowNum, 3, tx.memberName.ifBlank { "Umum" }))
            sb.append(numberCell(rowNum, 4, tx.discountPercent.toLong()))
            sb.append(numberCell(rowNum, 5, tx.discountAmount, style = 2))
            sb.append(stringCell(rowNum, 6, itemsSummary))
            sb.append(stringCell(rowNum, 7, tx.orderNote.ifBlank { "-" }))
            sb.append(stringCell(rowNum, 8, tx.paymentChannelLabel))
            sb.append(numberCell(rowNum, 9, tx.totalAmount, style = 2))
            sb.append(numberCell(rowNum, 10, tx.paidAmount, style = 2))
            sb.append(numberCell(rowNum, 11, tx.changeAmount, style = 2))
            sb.append("</row>")
            rowNum++
        }

        // Summary Row
        rowNum++
        sb.append("""<row r="$rowNum">""")
        sb.append(stringCell(rowNum, 0, "TOTAL (${transactions.size} Transaksi)", style = 1))
        sb.append(numberCell(rowNum, 5, grandDiscount, style = 3))
        sb.append(numberCell(rowNum, 9, grandTotal, style = 3))
        sb.append("</row>")

        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun contentTypesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
    <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
    <Default Extension="xml" ContentType="application/xml"/>
    <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
    <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
    <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun workbookXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
    <sheets>
        <sheet name="Transaksi" sheetId="1" r:id="rId1"/>
    </sheets>
</workbook>"""

    private fun workbookRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
    <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private fun stylesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
    <fonts count="2">
        <font><sz val="11"/><name val="Calibri"/></font>
        <font><b/><sz val="11"/><name val="Calibri"/></font>
    </fonts>
    <fills count="2">
        <fill><patternFill patternType="none"/></fill>
        <fill><patternFill patternType="gray125"/></fill>
    </fills>
    <borders count="1">
        <border><left/><right/><top/><bottom/><diagonal/></border>
    </borders>
    <cellStyleXfs count="1">
        <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
    </cellStyleXfs>
    <cellXfs count="4">
        <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
        <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
        <xf numFmtId="3" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
        <xf numFmtId="3" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1" applyNumberFormat="1"/>
    </cellXfs>
</styleSheet>"""
}
