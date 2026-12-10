package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StoreSettingsEntity
import com.example.ui.components.PosTopHeader
import com.example.util.copyImageUriToInternalStorage
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: StoreSettingsEntity,
    onSaveSettings: (StoreSettingsEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    var storeName by remember(settings.storeName) { mutableStateOf(settings.storeName) }
    var storeAddress by remember(settings.storeAddress) { mutableStateOf(settings.storeAddress) }
    var storePhone by remember(settings.storePhone) { mutableStateOf(settings.storePhone) }
    var receiptFooter by remember(settings.receiptFooter) { mutableStateOf(settings.receiptFooter) }
    var logoPath by remember(settings.logoPath) { mutableStateOf(settings.logoPath) }
    var qrisImagePath by remember(settings.qrisImagePath) { mutableStateOf(settings.qrisImagePath) }
    var bankName by remember(settings.bankName) { mutableStateOf(settings.bankName) }
    var bankAccountNumber by remember(settings.bankAccountNumber) { mutableStateOf(settings.bankAccountNumber) }
    var bankAccountHolder by remember(settings.bankAccountHolder) { mutableStateOf(settings.bankAccountHolder) }
    var ewalletNumbers by remember(settings.ewalletNumbers) { mutableStateOf(settings.ewalletNumbers) }
    var themeMode by remember(settings.themeMode) { mutableStateOf(settings.themeMode) }
    var screenOrientationMode by remember(settings.screenOrientationMode) { mutableStateOf(settings.screenOrientationMode) }

    LaunchedEffect(settings) {
        storeName = settings.storeName
        storeAddress = settings.storeAddress
        storePhone = settings.storePhone
        receiptFooter = settings.receiptFooter
        logoPath = settings.logoPath
        qrisImagePath = settings.qrisImagePath
        bankName = settings.bankName
        bankAccountNumber = settings.bankAccountNumber
        bankAccountHolder = settings.bankAccountHolder
        ewalletNumbers = settings.ewalletNumbers
        themeMode = settings.themeMode
        screenOrientationMode = settings.screenOrientationMode
    }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            logoPath = copyImageUriToInternalStorage(context, uri, "logo")
        }
    }

    val qrisPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            qrisImagePath = copyImageUriToInternalStorage(context, uri, "qris")
        }
    }

    fun buildCurrentEntity(): StoreSettingsEntity = StoreSettingsEntity(
        id = 1,
        storeName = storeName.trim().ifEmpty { "Warung Kopi & Kedai Makan" },
        storeAddress = storeAddress.trim(),
        storePhone = storePhone.trim(),
        receiptFooter = receiptFooter.trim(),
        logoPath = logoPath,
        qrisImagePath = qrisImagePath,
        bankName = bankName.trim(),
        bankAccountNumber = bankAccountNumber.trim(),
        bankAccountHolder = bankAccountHolder.trim(),
        ewalletNumbers = ewalletNumbers.trim(),
        themeMode = themeMode,
        screenOrientationMode = screenOrientationMode,
    )

    Column(modifier = modifier.fillMaxSize()) {
        PosTopHeader(
            title = "Pengaturan Warung",
            subtitle = "Atur profil struk, QRIS, rekening, orientasi & tema",
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {

        // Theme Mode Card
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
                        text = "Tampilan Aplikasi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val modes = listOf(
                            Triple("SYSTEM", "Ikuti Sistem", Icons.Rounded.SettingsBrightness),
                            Triple("LIGHT", "Mode Terang", Icons.Rounded.LightMode),
                            Triple("DARK", "Mode Gelap", Icons.Rounded.DarkMode),
                        )
                        modes.forEach { (code, label, icon) ->
                            FilterChip(
                                selected = themeMode == code,
                                onClick = {
                                    themeMode = code
                                    onSaveSettings(buildCurrentEntity().copy(themeMode = code))
                                },
                                leadingIcon = {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_mode_${code.lowercase()}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Orientasi Layar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val orientations = listOf(
                            Triple("AUTO", "Otomatis", Icons.Rounded.ScreenRotation),
                            Triple("PORTRAIT", "Portrait", Icons.Rounded.StayCurrentPortrait),
                            Triple("LANDSCAPE", "Landscape", Icons.Rounded.StayCurrentLandscape),
                        )
                        orientations.forEach { (code, label, icon) ->
                            FilterChip(
                                selected = screenOrientationMode == code,
                                onClick = {
                                    screenOrientationMode = code
                                    onSaveSettings(buildCurrentEntity().copy(screenOrientationMode = code))
                                },
                                leadingIcon = {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("orientation_mode_${code.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }

        // Store Profile Card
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
                        text = "Profil Warung & Struk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val logoFile = logoPath?.let { File(it) }?.takeIf { it.exists() }
                        if (logoFile != null) {
                            AsyncImage(
                                model = logoFile,
                                contentDescription = "Logo Warung",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape),
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_warung_logo_1796906618893),
                                contentDescription = "Logo Warung",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape),
                            )
                        }
                        Column {
                            OutlinedButton(
                                onClick = {
                                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ubah Logo")
                            }
                            if (logoPath != null) {
                                TextButton(onClick = { logoPath = null }) {
                                    Text("Pakai Logo Default")
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Nama Warung") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_store_name"),
                    )

                    OutlinedTextField(
                        value = storeAddress,
                        onValueChange = { storeAddress = it },
                        label = { Text("Alamat Warung") },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = storePhone,
                        onValueChange = { storePhone = it },
                        label = { Text("No. Telepon / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = receiptFooter,
                        onValueChange = { receiptFooter = it },
                        label = { Text("Pesan di Bawah Struk") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // QRIS & Bank / E-Wallet Card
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
                        text = "QRIS, Rekening & E-Wallet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    val qrisFile = qrisImagePath?.let { File(it) }?.takeIf { it.exists() }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (qrisFile != null) {
                            AsyncImage(
                                model = qrisFile,
                                contentDescription = "QRIS Toko",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White),
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = "Belum ada QRIS",
                                    modifier = Modifier.size(44.dp),
                                )
                            }
                        }

                        Column {
                            OutlinedButton(
                                onClick = {
                                    qrisPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("upload_qris_button"),
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (qrisImagePath == null) "Unggah Gambar QRIS" else "Ganti QRIS")
                            }
                            if (qrisImagePath != null) {
                                TextButton(onClick = { qrisImagePath = null }) {
                                    Text("Hapus QRIS")
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("Nama Bank") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bankAccountNumber,
                        onValueChange = { bankAccountNumber = it },
                        label = { Text("Nomor Rekening") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bankAccountHolder,
                        onValueChange = { bankAccountHolder = it },
                        label = { Text("Atas Nama Rekening") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = ewalletNumbers,
                        onValueChange = { ewalletNumbers = it },
                        label = { Text("Nomor E-Wallet (GoPay/OVO/DANA/ShopeePay)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            Button(
                onClick = { onSaveSettings(buildCurrentEntity()) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_settings_button"),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan Pengaturan", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    }
}
