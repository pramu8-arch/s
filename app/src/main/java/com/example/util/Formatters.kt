package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import java.io.File
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val idLocale = Locale("id", "ID")
    private val symbols = DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val numberFormat = DecimalFormat("#,##0", symbols)

    fun formatRupiah(amount: Long): String {
        return if (amount < 0) {
            "-Rp ${numberFormat.format(-amount)}"
        } else {
            "Rp ${numberFormat.format(amount)}"
        }
    }

    fun formatPlainNumber(amount: Long): String = numberFormat.format(amount)

    fun formatTime(millis: Long): String =
        SimpleDateFormat("HH:mm", idLocale).format(Date(millis))

    fun formatDate(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy", idLocale).format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy • HH:mm", idLocale).format(Date(millis))

    fun buildReceiptPlainText(txWithItems: TransactionWithItems, settings: StoreSettingsEntity): String {
        val tx = txWithItems.transaction
        val sb = StringBuilder()
        sb.appendLine("*${settings.storeName}*")
        if (settings.storeAddress.isNotBlank()) sb.appendLine(settings.storeAddress)
        if (settings.storePhone.isNotBlank()) sb.appendLine("Telp: ${settings.storePhone}")
        sb.appendLine("--------------------------------")
        sb.appendLine("No    : ${tx.invoiceNumber}")
        sb.appendLine("Waktu : ${formatDateTime(tx.createdAtMillis)}")
        if (tx.customerNameOrTable.isNotBlank()) {
            sb.appendLine("Pemesan: ${tx.customerNameOrTable}")
        }
        if (tx.memberName.isNotBlank()) {
            sb.appendLine("Member : ${tx.memberName} (Diskon ${tx.discountPercent}%)")
        }
        sb.appendLine("--------------------------------")
        txWithItems.items.forEach { item ->
            sb.appendLine(item.menuNameSnapshot)
            sb.appendLine("  ${item.quantity} x ${formatRupiah(item.unitPrice)} = ${formatRupiah(item.subtotal)}")
        }
        if (tx.orderNote.isNotBlank()) {
            sb.appendLine("Catatan: ${tx.orderNote}")
        }
        sb.appendLine("--------------------------------")
        if (tx.discountAmount > 0L) {
            sb.appendLine("Subtotal: ${formatRupiah(tx.totalAmount + tx.discountAmount)}")
            sb.appendLine("Diskon Member (${tx.discountPercent}%): -${formatRupiah(tx.discountAmount)}")
        }
        sb.appendLine("*TOTAL  : ${formatRupiah(tx.totalAmount)}*")
        sb.appendLine("Bayar (${tx.paymentChannelLabel}): ${formatRupiah(tx.paidAmount)}")
        if (tx.paymentMethod == "TUNAI") {
            sb.appendLine("Kembali : ${formatRupiah(tx.changeAmount)}")
        }
        sb.appendLine("--------------------------------")
        if (settings.receiptFooter.isNotBlank()) {
            sb.appendLine(settings.receiptFooter)
        }
        return sb.toString()
    }
}

fun copyImageUriToInternalStorage(context: Context, uri: Uri, targetFileName: String): String? {
    return runCatching {
        val dir = File(context.filesDir, "store_images").apply { mkdirs() }
        val destFile = File(dir, "$targetFileName-${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        destFile.absolutePath
    }.getOrNull()
}
