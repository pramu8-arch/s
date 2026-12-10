package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import com.example.ui.PaymentMethod
import com.example.ui.PosUiState
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SuccessGreen
import com.example.util.Formatters
import com.example.util.ThermalPrintHelper
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentDialog(
    uiState: PosUiState,
    totalAmount: Long,
    storeSettings: StoreSettingsEntity,
    onDismiss: () -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit,
    onSelectEwallet: (String) -> Unit,
    onAppendDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearCash: () -> Unit,
    onQuickCash: (Long) -> Unit,
    onConfirmPayment: () -> Unit,
    onGoToSettings: () -> Unit,
) {
    val context = LocalContext.current
    val paidAmount = uiState.cashInputDigits.toLongOrNull() ?: 0L
    val changeAmount = paidAmount - totalAmount

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                // Top Bar
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Pembayaran",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup pembayaran")
                    }
                }

                // Clean Commercial Total Tagihan Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Column {
                            Text(
                                text = "Total Tagihan",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            )
                            Text(
                                text = uiState.selectedPaymentMethod.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = Formatters.formatRupiah(totalAmount),
                            fontFamily = JetBrainsMono,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Method Tabs
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PaymentMethod.entries.forEach { method ->
                        val selected = uiState.selectedPaymentMethod == method
                        val icon = when (method) {
                            PaymentMethod.TUNAI -> Icons.Rounded.Payments
                            PaymentMethod.QRIS -> Icons.Rounded.QrCode2
                            PaymentMethod.TRANSFER -> Icons.Rounded.AccountBalance
                            PaymentMethod.EWALLET -> Icons.Rounded.AccountBalanceWallet
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMethod(method) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            label = { Text(method.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            modifier = Modifier.testTag("payment_method_${method.code.lowercase()}"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (uiState.selectedPaymentMethod) {
                    PaymentMethod.TUNAI -> {
                        // Cash Paid Display
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.5.dp,
                                if (paidAmount > 0 && changeAmount < 0) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "Uang Dibayar",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (uiState.cashInputDigits.isNotEmpty()) {
                                        TextButton(
                                            onClick = onClearCash,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text("Reset")
                                        }
                                    }
                                }
                                Text(
                                    text = Formatters.formatRupiah(paidAmount),
                                    fontFamily = JetBrainsMono,
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("cash_paid_display"),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Change / Insufficient Warning Banner
                        if (paidAmount == 0L) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Pilih nominal cepat atau ketik uang dibayar",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        } else if (changeAmount < 0) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Uang kurang ${Formatters.formatRupiah(-changeAmount)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = "Kembalian",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                    Text(
                                        text = Formatters.formatRupiah(changeAmount),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.testTag("cash_change_display"),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Nominal Buttons
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val isExact = paidAmount == totalAmount && totalAmount > 0L
                            OutlinedButton(
                                onClick = { onQuickCash(totalAmount) },
                                shape = RoundedCornerShape(12.dp),
                                colors = if (isExact) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                } else {
                                    ButtonDefaults.outlinedButtonColors()
                                },
                                modifier = Modifier.testTag("quick_cash_exact"),
                            ) {
                                Text("Uang Pas", fontWeight = FontWeight.SemiBold)
                            }
                            listOf(10_000L, 20_000L, 50_000L, 100_000L).forEach { nominal ->
                                val isChosen = paidAmount == nominal
                                OutlinedButton(
                                    onClick = { onQuickCash(nominal) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = if (isChosen) {
                                        ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    } else {
                                        ButtonDefaults.outlinedButtonColors()
                                    },
                                    modifier = Modifier.testTag("quick_cash_$nominal"),
                                ) {
                                    Text(
                                        text = Formatters.formatRupiah(nominal),
                                        fontFamily = JetBrainsMono,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Large Numeric Keypad
                        CashNumericKeypad(
                            onDigit = onAppendDigit,
                            onBackspace = onBackspace,
                        )
                    }

                    PaymentMethod.QRIS -> {
                        val qrisFile = storeSettings.qrisImagePath?.let { File(it) }?.takeIf { it.exists() }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = "Scan QRIS Toko",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                if (qrisFile != null) {
                                    AsyncImage(
                                        model = qrisFile,
                                        contentDescription = "Kode QRIS Toko",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(220.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White),
                                    )
                                } else {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(190.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(14.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.QrCode2,
                                                contentDescription = null,
                                                modifier = Modifier.size(64.dp),
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Gambar QRIS belum diunggah",
                                                style = MaterialTheme.typography.bodySmall,
                                                textAlign = TextAlign.Center,
                                            )
                                            TextButton(onClick = {
                                                onDismiss()
                                                onGoToSettings()
                                            }) {
                                                Text("Unggah di Pengaturan")
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Nominal: ${Formatters.formatRupiah(totalAmount)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    }

                    PaymentMethod.TRANSFER -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = "Transfer Bank (${storeSettings.bankName})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column {
                                        Text(
                                            text = storeSettings.bankAccountNumber,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "a.n. ${storeSettings.bankAccountHolder}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            copyToClipboard(context, "No. Rekening", storeSettings.bankAccountNumber)
                                        },
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Salin")
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Pastikan pembeli mentransfer sebesar ${Formatters.formatRupiah(totalAmount)}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    PaymentMethod.EWALLET -> {
                        val channels = listOf("GoPay", "OVO", "DANA", "ShopeePay")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            channels.forEach { ch ->
                                FilterChip(
                                    selected = uiState.selectedEwalletChannel == ch,
                                    onClick = { onSelectEwallet(ch) },
                                    label = { Text(ch) },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Tujuan ${uiState.selectedEwalletChannel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = storeSettings.ewalletNumbers,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        copyToClipboard(context, "Nomor E-Wallet", storeSettings.ewalletNumbers)
                                    },
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Salin Info E-Wallet")
                                }
                            }
                        }
                    }
                }

                if (uiState.paymentError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.paymentError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val canConfirm = when (uiState.selectedPaymentMethod) {
                    PaymentMethod.TUNAI -> paidAmount >= totalAmount
                    else -> true
                }
                val confirmText = when (uiState.selectedPaymentMethod) {
                    PaymentMethod.TUNAI -> "SELESAIKAN PEMBAYARAN"
                    PaymentMethod.QRIS -> "SUDAH DIBAYAR (QRIS)"
                    PaymentMethod.TRANSFER -> "KONFIRMASI TRANSFER MASUK"
                    PaymentMethod.EWALLET -> "SUDAH DIBAYAR (${uiState.selectedEwalletChannel.uppercase()})"
                }

                Button(
                    onClick = onConfirmPayment,
                    enabled = canConfirm,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_payment_button"),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = confirmText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CashNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("000", "0", "DEL"),
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(10.dp),
        ) {
            rows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    row.forEach { key ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (key == "DEL") {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (key == "DEL") {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (key == "DEL") onBackspace() else onDigit(key)
                                }
                                .testTag("keypad_$key"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (key == "DEL") {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Hapus angka",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptDialog(
    txWithItems: TransactionWithItems,
    storeSettings: StoreSettingsEntity,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val tx = txWithItems.transaction

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 700.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                // Success Badge
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Transaksi berhasil",
                            tint = SuccessGreen,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Transaksi Berhasil!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Struk siap dicetak (58mm) atau dibagikan via WhatsApp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Authentic 58mm Serrated Thermal Paper Receipt Preview
                Column(modifier = Modifier.fillMaxWidth()) {
                    ThermalSerratedEdge(isTop = true, paperColor = Color(0xFFFFFDF8))
                    Surface(
                        shape = RoundedCornerShape(0.dp),
                        color = Color(0xFFFFFDF8),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val logoFile = storeSettings.logoPath?.let { File(it) }?.takeIf { it.exists() }
                            if (logoFile != null) {
                                AsyncImage(
                                    model = logoFile,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape),
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.img_warung_logo_1796906618893),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = storeSettings.storeName,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF1F1A17),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (storeSettings.storeAddress.isNotBlank()) {
                            Text(
                                text = storeSettings.storeAddress,
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = Color(0xFF4A403A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (storeSettings.storePhone.isNotBlank()) {
                            Text(
                                text = "Telp: ${storeSettings.storePhone}",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = Color(0xFF4A403A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFCBBBA9))
                        Spacer(modifier = Modifier.height(8.dp))

                        ReceiptLine("No. Struk", tx.invoiceNumber)
                        ReceiptLine("Waktu", Formatters.formatDateTime(tx.createdAtMillis))
                        if (tx.customerNameOrTable.isNotBlank()) {
                            ReceiptLine("Pemesan", tx.customerNameOrTable)
                        }
                        if (tx.memberName.isNotBlank()) {
                            ReceiptLine("Member", "${tx.memberName} (-${tx.discountPercent}%)")
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFCBBBA9))
                        Spacer(modifier = Modifier.height(8.dp))

                        txWithItems.items.forEach { item ->
                            Text(
                                text = item.menuNameSnapshot,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = Color(0xFF1F1A17),
                            )
                            ReceiptLine(
                                left = "  ${item.quantity} x ${Formatters.formatRupiah(item.unitPrice)}",
                                right = Formatters.formatRupiah(item.subtotal),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        if (tx.orderNote.isNotBlank()) {
                            Text(
                                text = "Catatan: ${tx.orderNote}",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = Color(0xFF5A4E46),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        HorizontalDivider(color = Color(0xFFCBBBA9))
                        Spacer(modifier = Modifier.height(8.dp))

                        if (tx.discountAmount > 0L) {
                            ReceiptLine(
                                left = "Subtotal",
                                right = Formatters.formatRupiah(tx.totalAmount + tx.discountAmount),
                            )
                            ReceiptLine(
                                left = "Diskon Member (${tx.discountPercent}%)",
                                right = "-${Formatters.formatRupiah(tx.discountAmount)}",
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        ReceiptLine(
                            left = "TOTAL",
                            right = Formatters.formatRupiah(tx.totalAmount),
                            isBold = true,
                            fontSizeSp = 14,
                        )
                        ReceiptLine(
                            left = "Bayar (${tx.paymentChannelLabel})",
                            right = Formatters.formatRupiah(tx.paidAmount),
                        )
                        if (tx.paymentMethod == "TUNAI") {
                            ReceiptLine(
                                left = "Kembalian",
                                right = Formatters.formatRupiah(tx.changeAmount),
                                isBold = true,
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFFCBBBA9))
                        Spacer(modifier = Modifier.height(8.dp))

                            if (storeSettings.receiptFooter.isNotBlank()) {
                                Text(
                                    text = storeSettings.receiptFooter,
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = Color(0xFF4A403A),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    ThermalSerratedEdge(isTop = false, paperColor = Color(0xFFFFFDF8))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = { ThermalPrintHelper.printThermal58mm(context, txWithItems, storeSettings) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("print_receipt_button"),
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cetak 58mm")
                    }

                    Button(
                        onClick = { ThermalPrintHelper.shareReceiptWhatsApp(context, txWithItems, storeSettings) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1F8A4C),
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("share_whatsapp_button"),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("new_transaction_button"),
                ) {
                    Text("Transaksi Baru", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReceiptLine(
    left: String,
    right: String,
    isBold: Boolean = false,
    fontSizeSp: Int = 12,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = left,
            fontFamily = JetBrainsMono,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = fontSizeSp.sp,
            color = Color(0xFF1F1A17),
        )
        Text(
            text = right,
            fontFamily = JetBrainsMono,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = fontSizeSp.sp,
            color = Color(0xFF1F1A17),
        )
    }
}

@Composable
private fun ThermalSerratedEdge(
    isTop: Boolean,
    paperColor: Color,
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
    ) {
        val teethCount = 26
        val toothWidth = size.width / teethCount
        val path = Path().apply {
            if (isTop) {
                moveTo(0f, size.height)
                for (i in 0 until teethCount) {
                    lineTo(i * toothWidth + toothWidth / 2f, 0f)
                    lineTo((i + 1) * toothWidth, size.height)
                }
                close()
            } else {
                moveTo(0f, 0f)
                for (i in 0 until teethCount) {
                    lineTo(i * toothWidth + toothWidth / 2f, size.height)
                    lineTo((i + 1) * toothWidth, 0f)
                }
                close()
            }
        }
        drawPath(path = path, color = paperColor)
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label disalin", Toast.LENGTH_SHORT).show()
}
