package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CashDrawerSessionEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import com.example.ui.ReportPeriod
import com.example.ui.ReportSummary
import com.example.ui.components.PosTopHeader
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SuccessGreen
import com.example.util.ExcelExporter
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    reportSummary: ReportSummary,
    allTransactions: List<TransactionWithItems>,
    storeSettings: StoreSettingsEntity,
    openSession: CashDrawerSessionEntity?,
    cashSalesInOpenSession: Long,
    allCashSessions: List<CashDrawerSessionEntity>,
    showCashDrawerDialog: Boolean,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onOpenCashDrawerDialog: () -> Unit,
    onDismissCashDrawerDialog: () -> Unit,
    onOpenCashDrawer: (Long, String) -> Unit,
    onCloseCashDrawer: (CashDrawerSessionEntity, Long, String) -> Unit,
    onSelectTransaction: (TransactionWithItems) -> Unit,
    onNotifyMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingExportList by remember { mutableStateOf<List<TransactionWithItems>>(emptyList()) }

    val createExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        ),
    ) { uri ->
        if (uri != null) {
            val exportData = pendingExportList
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            ExcelExporter.writeTransactionsXlsx(out, exportData, storeSettings)
                        } ?: error("Gagal membuka lokasi penyimpanan file")
                    }
                }
                result.onSuccess {
                    onNotifyMessage("File Excel (${exportData.size} transaksi) berhasil disimpan!")
                }.onFailure { err ->
                    onNotifyMessage("Gagal ekspor Excel: ${err.message}")
                }
            }
        }
    }

    fun launchExcelExport(transactionsToExport: List<TransactionWithItems>, prefix: String) {
        if (transactionsToExport.isEmpty()) {
            onNotifyMessage("Belum ada transaksi untuk diunduh")
            return
        }
        pendingExportList = transactionsToExport
        val dateStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        createExcelLauncher.launch("${prefix}_$dateStamp.xlsx")
    }

    Column(modifier = modifier.fillMaxSize()) {
        PosTopHeader(
            title = "Riwayat & Laporan",
            subtitle = "Ringkasan penjualan, kas laci, dan ekspor file Excel (.xlsx)",
            bottomContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = {
                            launchExcelExport(allTransactions, "Semua_Transaksi")
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessGreen,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("download_all_excel_button"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Excel Semua (${allTransactions.size})", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            launchExcelExport(
                                reportSummary.transactions,
                                "Laporan_${reportSummary.period.name.lowercase()}",
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("download_period_excel_button"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Periode Ini", fontWeight = FontWeight.SemiBold)
                    }
                }
            },
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {

        // Buka / Tutup Kas Card
        item {
            CashDrawerStatusCard(
                openSession = openSession,
                cashSalesInOpenSession = cashSalesInOpenSession,
                onActionClick = onOpenCashDrawerDialog,
            )
        }

        // Period Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = reportSummary.period == period,
                        onClick = { onSelectPeriod(period) },
                        label = { Text(period.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("report_period_${period.name.lowercase()}"),
                    )
                }
            }
        }

        // Summary KPI Cards
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                KpiCard(
                    title = "Total Omzet",
                    value = Formatters.formatRupiah(reportSummary.totalRevenue),
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1.35f),
                )
                KpiCard(
                    title = "Transaksi",
                    value = "${reportSummary.transactionCount}",
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(0.85f),
                )
            }
        }

        // Payment Method Breakdown
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = "Rincian Metode Pembayaran",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    val total = reportSummary.totalRevenue.coerceAtLeast(1L)
                    PaymentBreakdownRow(
                        label = "Tunai",
                        amount = reportSummary.cashTotal,
                        progress = reportSummary.cashTotal.toFloat() / total.toFloat(),
                        icon = Icons.Rounded.Payments,
                    )
                    PaymentBreakdownRow(
                        label = "QRIS",
                        amount = reportSummary.qrisTotal,
                        progress = reportSummary.qrisTotal.toFloat() / total.toFloat(),
                        icon = Icons.Rounded.QrCode2,
                    )
                    PaymentBreakdownRow(
                        label = "Transfer & E-Wallet",
                        amount = reportSummary.otherTotal,
                        progress = reportSummary.otherTotal.toFloat() / total.toFloat(),
                        icon = Icons.Rounded.PointOfSale,
                    )
                }
            }
        }

        // Menu Terlaris
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = "Menu Terlaris (${reportSummary.period.label})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (reportSummary.bestSellers.isEmpty()) {
                        Text(
                            text = "Belum ada penjualan pada periode ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        reportSummary.bestSellers.forEachIndexed { idx, item ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (idx == 0) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        modifier = Modifier.size(26.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (idx == 0) {
                                                    MaterialTheme.colorScheme.onSecondary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = item.menuNameSnapshot,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${item.totalQty} porsi",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = Formatters.formatRupiah(item.totalRevenue),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (idx < reportSummary.bestSellers.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }

        // Riwayat Transaksi
        item {
            Text(
                text = "Riwayat Transaksi (${reportSummary.period.label})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (reportSummary.transactions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_state_1796906617713),
                            contentDescription = "Belum ada transaksi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(18.dp)),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada transaksi", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Pesanan yang sudah dibayar akan muncul di sini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(reportSummary.transactions, key = { it.transaction.id }) { txWithItems ->
                TransactionHistoryCard(
                    txWithItems = txWithItems,
                    onClick = { onSelectTransaction(txWithItems) },
                )
            }
        }

        // Recent Cash Drawer Sessions
        if (allCashSessions.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Riwayat Buka / Tutup Kas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(allCashSessions.take(5), key = { it.id }) { session ->
                CashSessionRow(session = session)
            }
        }
        }
    }

    if (showCashDrawerDialog) {
        CashDrawerDialog(
            openSession = openSession,
            cashSalesInOpenSession = cashSalesInOpenSession,
            onDismiss = onDismissCashDrawerDialog,
            onOpenCash = onOpenCashDrawer,
            onCloseCash = onCloseCashDrawer,
        )
    }
}

@Composable
private fun CashDrawerStatusCard(
    openSession: CashDrawerSessionEntity?,
    cashSalesInOpenSession: Long,
    onActionClick: () -> Unit,
) {
    val isOpen = openSession != null
    val expectedCash = (openSession?.openingCash ?: 0L) + cashSalesInOpenSession

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOpen) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isOpen) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (isOpen) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isOpen) "Kasir Sedang BUKA" else "Kas Laci Belum Dibuka",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (openSession != null) {
                            Text(
                                text = "Dibuka: ${Formatters.formatDateTime(openSession.openedAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOpen) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                    ),
                    modifier = Modifier.testTag("cash_drawer_action_button"),
                ) {
                    Text(if (isOpen) "Tutup Kas" else "Buka Kas")
                }
            }

            if (openSession != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text("Modal Awal", style = MaterialTheme.typography.labelSmall)
                        Text(
                            Formatters.formatRupiah(openSession.openingCash),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column {
                        Text("Penjualan Tunai", style = MaterialTheme.typography.labelSmall)
                        Text(
                            Formatters.formatRupiah(cashSalesInOpenSession),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Perkiraan Laci", style = MaterialTheme.typography.labelSmall)
                        Text(
                            Formatters.formatRupiah(expectedCash),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = contentColor.copy(alpha = 0.10f),
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PaymentBreakdownRow(
    label: String,
    amount: Long,
    progress: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    val barColor = when (label) {
        "Tunai" -> SuccessGreen
        "QRIS" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = barColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
            Text(
                text = Formatters.formatRupiah(amount),
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
        )
    }
}

@Composable
private fun TransactionHistoryCard(
    txWithItems: TransactionWithItems,
    onClick: () -> Unit,
) {
    val tx = txWithItems.transaction
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tx.invoiceNumber,
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (tx.customerNameOrTable.isNotBlank()) {
                        Text(
                            text = " • ${tx.customerNameOrTable}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatDateTime(tx.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = tx.paymentChannelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${txWithItems.items.sumOf { it.quantity }} item • Lihat struk",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Text(
                text = Formatters.formatRupiah(tx.totalAmount),
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun CashSessionRow(session: CashDrawerSessionEntity) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (session.isOpen) "Sesi Aktif" else "Sesi Selesai",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = Formatters.formatDateTime(session.openedAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Modal Awal: ${Formatters.formatRupiah(session.openingCash)}" +
                    (session.actualClosingCash?.let { " • Uang Akhir: ${Formatters.formatRupiah(it)}" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun CashDrawerDialog(
    openSession: CashDrawerSessionEntity?,
    cashSalesInOpenSession: Long,
    onDismiss: () -> Unit,
    onOpenCash: (Long, String) -> Unit,
    onCloseCash: (CashDrawerSessionEntity, Long, String) -> Unit,
) {
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val expectedCash = (openSession?.openingCash ?: 0L) + cashSalesInOpenSession
    val typedAmount = amountText.toLongOrNull() ?: 0L
    val diff = typedAmount - expectedCash

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (openSession == null) "Buka Kas Laci" else "Tutup Kas Laci")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (openSession != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Modal Awal: ${Formatters.formatRupiah(openSession.openingCash)}")
                            Text("Penjualan Tunai: ${Formatters.formatRupiah(cashSalesInOpenSession)}")
                            Text(
                                text = "Seharusnya di Laci: ${Formatters.formatRupiah(expectedCash)}",
                                fontWeight = FontWeight.Bold,
                            )
                            if (amountText.isNotBlank()) {
                                Text(
                                    text = "Selisih: ${Formatters.formatRupiah(diff)}",
                                    color = if (diff == 0L) SuccessGreen else MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() }
                        error = null
                    },
                    label = {
                        Text(if (openSession == null) "Modal Awal di Laci (Rp)" else "Uang Fisik Akhir di Laci (Rp)")
                    },
                    placeholder = { Text("100000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan (Opsional)") },
                    placeholder = { Text("Shift malam / pecah uang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull()
                    if (amount == null || amount < 0L) {
                        error = "Masukkan nominal uang yang valid (minimal 0)"
                    } else if (openSession == null) {
                        onOpenCash(amount, notes)
                    } else {
                        onCloseCash(openSession, amount, notes)
                    }
                },
            ) {
                Text(if (openSession == null) "Buka Kas" else "Tutup Kas")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
