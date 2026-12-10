package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import java.io.FileOutputStream

object ThermalPrintHelper {

    fun shareReceiptWhatsApp(
        context: Context,
        txWithItems: TransactionWithItems,
        settings: StoreSettingsEntity,
    ) {
        val text = Formatters.buildReceiptPlainText(txWithItems, settings)
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage("com.whatsapp")
        }
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            },
            "Bagikan Struk via WhatsApp / Lainnya",
        )
        runCatching {
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent)
            } else {
                context.startActivity(chooser)
            }
        }.onFailure {
            runCatching { context.startActivity(chooser) }
        }
    }

    fun printThermal58mm(
        context: Context,
        txWithItems: TransactionWithItems,
        settings: StoreSettingsEntity,
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Struk_${txWithItems.transaction.invoiceNumber}"

        // 58mm roll width = ~2.28 inches -> 2280 mils; height dynamic-friendly
        val media58mm = PrintAttributes.MediaSize(
            "THERMAL_58MM",
            "Thermal 58mm",
            2280,
            6000,
        )
        val attributes = PrintAttributes.Builder()
            .setMediaSize(media58mm)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        printManager.print(
            jobName,
            Thermal58mmAdapter(txWithItems, settings),
            attributes,
        )
    }

    private class Thermal58mmAdapter(
        private val txWithItems: TransactionWithItems,
        private val settings: StoreSettingsEntity,
    ) : PrintDocumentAdapter() {

        private var pageWidthPts = 164 // ~58mm in 72dpi points (58 / 25.4 * 72 = 164.4)
        private var pageHeightPts = 432

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?,
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val mediaSize = newAttributes.mediaSize
            if (mediaSize != null) {
                pageWidthPts = ((mediaSize.widthMils / 1000f) * 72f).toInt().coerceAtLeast(160)
                val estimatedLines = 18 + (txWithItems.items.size * 2)
                pageHeightPts = (estimatedLines * 14 + 48).coerceAtLeast(280)
            }
            val info = PrintDocumentInfo.Builder("struk_58mm.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback,
        ) {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidthPts, pageHeightPts, 1).create()
            val page = document.startPage(pageInfo)

            drawReceiptCanvas(page.canvas, pageWidthPts.toFloat())
            document.finishPage(page)

            try {
                FileOutputStream(destination.fileDescriptor).use { out ->
                    document.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                document.close()
            }
        }

        private fun drawReceiptCanvas(canvas: Canvas, width: Float) {
            val margin = 8f
            val tx = txWithItems.transaction
            val boldCenter = Paint().apply {
                color = Color.BLACK
                textSize = 9.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val regularCenter = Paint().apply {
                color = Color.BLACK
                textSize = 7.5f
                typeface = Typeface.MONOSPACE
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val regularLeft = Paint().apply {
                color = Color.BLACK
                textSize = 7.5f
                typeface = Typeface.MONOSPACE
                textAlign = Paint.Align.LEFT
                isAntiAlias = true
            }
            val regularRight = Paint().apply {
                color = Color.BLACK
                textSize = 7.5f
                typeface = Typeface.MONOSPACE
                textAlign = Paint.Align.RIGHT
                isAntiAlias = true
            }
            val boldLeft = Paint().apply {
                color = Color.BLACK
                textSize = 8.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
                isAntiAlias = true
            }
            val boldRight = Paint().apply {
                color = Color.BLACK
                textSize = 8.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
                isAntiAlias = true
            }

            var y = 18f
            val centerX = width / 2f
            canvas.drawText(settings.storeName.take(26), centerX, y, boldCenter)
            y += 11f
            if (settings.storeAddress.isNotBlank()) {
                canvas.drawText(settings.storeAddress.take(32), centerX, y, regularCenter)
                y += 10f
            }
            if (settings.storePhone.isNotBlank()) {
                canvas.drawText("Telp: ${settings.storePhone}", centerX, y, regularCenter)
                y += 10f
            }

            val divider = "--------------------------------"
            canvas.drawText(divider, margin, y, regularLeft)
            y += 11f
            canvas.drawText("No: ${tx.invoiceNumber}", margin, y, regularLeft)
            y += 10f
            canvas.drawText(Formatters.formatDateTime(tx.createdAtMillis), margin, y, regularLeft)
            y += 10f
            if (tx.customerNameOrTable.isNotBlank()) {
                canvas.drawText("Pemesan: ${tx.customerNameOrTable}", margin, y, regularLeft)
                y += 10f
            }
            if (tx.memberName.isNotBlank()) {
                canvas.drawText("Member: ${tx.memberName} (-${tx.discountPercent}%)", margin, y, regularLeft)
                y += 10f
            }
            canvas.drawText(divider, margin, y, regularLeft)
            y += 11f

            txWithItems.items.forEach { item ->
                canvas.drawText(item.menuNameSnapshot.take(28), margin, y, regularLeft)
                y += 10f
                canvas.drawText("${item.quantity} x ${Formatters.formatRupiah(item.unitPrice)}", margin + 4f, y, regularLeft)
                canvas.drawText(Formatters.formatRupiah(item.subtotal), width - margin, y, regularRight)
                y += 11f
            }

            if (tx.orderNote.isNotBlank()) {
                canvas.drawText("Catatan: ${tx.orderNote.take(24)}", margin, y, regularLeft)
                y += 10f
            }
            canvas.drawText(divider, margin, y, regularLeft)
            y += 12f
            if (tx.discountAmount > 0L) {
                canvas.drawText("Subtotal", margin, y, regularLeft)
                canvas.drawText(Formatters.formatRupiah(tx.totalAmount + tx.discountAmount), width - margin, y, regularRight)
                y += 10f
                canvas.drawText("Diskon (${tx.discountPercent}%)", margin, y, regularLeft)
                canvas.drawText("-${Formatters.formatRupiah(tx.discountAmount)}", width - margin, y, regularRight)
                y += 11f
            }
            canvas.drawText("TOTAL", margin, y, boldLeft)
            canvas.drawText(Formatters.formatRupiah(tx.totalAmount), width - margin, y, boldRight)
            y += 12f
            canvas.drawText("Bayar (${tx.paymentChannelLabel})", margin, y, regularLeft)
            canvas.drawText(Formatters.formatRupiah(tx.paidAmount), width - margin, y, regularRight)
            y += 10f
            if (tx.paymentMethod == "TUNAI") {
                canvas.drawText("Kembali", margin, y, regularLeft)
                canvas.drawText(Formatters.formatRupiah(tx.changeAmount), width - margin, y, regularRight)
                y += 11f
            }
            canvas.drawText(divider, margin, y, regularLeft)
            y += 12f
            if (settings.receiptFooter.isNotBlank()) {
                canvas.drawText(settings.receiptFooter.take(30), centerX, y, regularCenter)
            }
        }
    }
}
