package com.example

import com.example.data.CartLine
import com.example.data.PosRepository
import com.example.data.local.MenuItemEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionItemEntity
import com.example.data.local.TransactionWithItems
import com.example.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun rupiah_formatting_is_indonesian() {
        assertEquals("Rp 15.000", Formatters.formatRupiah(15000))
        assertEquals("Rp 0", Formatters.formatRupiah(0))
        assertEquals("Rp 100.000", Formatters.formatRupiah(100000))
        assertEquals("-Rp 5.000", Formatters.formatRupiah(-5000))
    }

    @Test
    fun cart_subtotal_and_member_discount_receipt_are_accurate() {
        val kopi = MenuItemEntity(id = 1, categoryId = 1, name = "Kopi Susu Gula Aren", price = 12000)
        val nasgor = MenuItemEntity(id = 2, categoryId = 2, name = "Nasi Goreng Spesial", price = 15000)
        val lines = listOf(CartLine(kopi, 2), CartLine(nasgor, 2))

        val subtotal = lines.sumOf { it.subtotal }
        assertEquals(54000L, subtotal)
        val discountAmount = (subtotal * 10) / 100L
        val finalTotal = subtotal - discountAmount
        assertEquals(5400L, discountAmount)
        assertEquals(48600L, finalTotal)

        val tx = TransactionWithItems(
            transaction = TransactionEntity(
                id = 1,
                invoiceNumber = "AK-261210-001",
                customerNameOrTable = "Mas Andi",
                orderNote = "Kopi tanpa gula",
                totalAmount = finalTotal,
                paidAmount = 50000L,
                changeAmount = 1400L,
                paymentMethod = "TUNAI",
                paymentChannelLabel = "Tunai",
                createdAtMillis = 1796906616000L,
                memberId = 1L,
                memberName = "Mas Andi",
                discountPercent = 10,
                discountAmount = discountAmount,
            ),
            items = listOf(
                TransactionItemEntity(1, 1, 1, "Kopi Susu Gula Aren", 12000, 2, 24000),
                TransactionItemEntity(2, 1, 2, "Nasi Goreng Spesial", 15000, 2, 30000),
            ),
        )
        val receipt = Formatters.buildReceiptPlainText(tx, StoreSettingsEntity(storeName = "Warung Kopi Nusantara"))
        assertTrue(receipt.contains("Warung Kopi Nusantara"))
        assertTrue(receipt.contains("Mas Andi"))
        assertTrue(receipt.contains("Diskon 10%"))
        assertTrue(receipt.contains("Rp 48.600"))
        assertTrue(receipt.contains("Rp 1.400"))
        assertTrue(receipt.contains("Kopi tanpa gula"))
    }

    @Test
    fun report_period_boundaries_are_ordered() {
        val now = 1796906616000L
        val dayStart = PosRepository.startOfDayMillis(now)
        val weekStart = PosRepository.startOfWeekMillis(now)
        val monthStart = PosRepository.startOfMonthMillis(now)
        assertTrue(dayStart <= now)
        assertTrue(weekStart <= dayStart)
        assertTrue(monthStart <= now)
    }

    @Test
    fun excel_exporter_produces_valid_xlsx_archive() {
        val tx = TransactionWithItems(
            transaction = TransactionEntity(
                id = 1,
                invoiceNumber = "AK-261210-001",
                customerNameOrTable = "Mas Andi",
                orderNote = "Es dikit",
                totalAmount = 27000L,
                paidAmount = 50000L,
                changeAmount = 23000L,
                paymentMethod = "TUNAI",
                paymentChannelLabel = "Tunai",
                createdAtMillis = 1796906616000L,
                memberId = 1L,
                memberName = "Mas Andi",
                discountPercent = 10,
                discountAmount = 3000L,
            ),
            items = listOf(
                TransactionItemEntity(1, 1, 1, "Nasi Goreng Spesial", 15000, 2, 30000),
            ),
        )
        val out = java.io.ByteArrayOutputStream()
        com.example.util.ExcelExporter.writeTransactionsXlsx(
            outputStream = out,
            transactions = listOf(tx),
            settings = StoreSettingsEntity(storeName = "Warung Kopi & Kedai"),
        )
        val entries = mutableMapOf<String, String>()
        java.util.zip.ZipInputStream(java.io.ByteArrayInputStream(out.toByteArray())).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes().toString(Charsets.UTF_8)
                entry = zis.nextEntry
            }
        }
        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("xl/workbook.xml"))
        val sheet = entries["xl/worksheets/sheet1.xml"] ?: ""
        assertTrue(sheet.contains("AK-261210-001"))
        assertTrue(sheet.contains("Mas Andi"))
        assertTrue(sheet.contains("2x Nasi Goreng Spesial"))
        assertTrue(sheet.contains("<v>27000</v>"))
    }
}
