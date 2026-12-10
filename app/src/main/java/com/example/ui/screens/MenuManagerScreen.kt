package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CategoryEntity
import com.example.data.local.MenuItemEntity
import com.example.ui.components.PosTopHeader
import com.example.ui.components.categoryIconFor
import com.example.ui.components.categoryIconOptions
import com.example.util.Formatters
import com.example.util.copyImageUriToInternalStorage
import java.io.File

@Composable
fun MenuManagerScreen(
    categories: List<CategoryEntity>,
    menuItems: List<MenuItemEntity>,
    onSaveCategory: (Long, String, String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onSaveMenuItem: (Long, Long, String, Long, String?, Boolean) -> Unit,
    onToggleAvailability: (MenuItemEntity) -> Unit,
    onDeleteMenuItem: (MenuItemEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    var filterCatId by remember { mutableStateOf<Long?>(null) }

    var editingMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var deletingMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }

    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var deletingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val filteredItems = remember(menuItems, search, filterCatId) {
        menuItems.filter { item ->
            val matchCat = filterCatId == null || item.categoryId == filterCatId
            val matchQuery = search.isBlank() || item.name.contains(search.trim(), ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingMenuItem = null
                    showMenuDialog = true
                },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("add_menu_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Menu")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PosTopHeader(
                title = "Kelola Menu & Kategori",
                subtitle = "${menuItems.size} menu terdaftar dalam ${categories.size} kategori",
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(modifier = Modifier.height(12.dp))

            // Category management row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    AssistChip(
                        onClick = {
                            editingCategory = null
                            showCategoryDialog = true
                        },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text("Kategori Baru") },
                        modifier = Modifier.testTag("add_category_chip"),
                    )
                }
                item {
                    FilterChip(
                        selected = filterCatId == null,
                        onClick = { filterCatId = null },
                        label = { Text("Semua") },
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = filterCatId == cat.id,
                        onClick = { filterCatId = if (filterCatId == cat.id) null else cat.id },
                        leadingIcon = {
                            Icon(categoryIconFor(cat.iconKey), contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(cat.name) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Ubah ${cat.name}",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        editingCategory = cat
                                        showCategoryDialog = true
                                    },
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari nama menu...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 88.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val catName = categoryMap[item.categoryId]?.name ?: "Lainnya"
                    val catIcon = categoryMap[item.categoryId]?.iconKey ?: "coffee"
                    MenuManageRow(
                        item = item,
                        categoryName = catName,
                        iconKey = catIcon,
                        onToggleAvailable = { onToggleAvailability(item) },
                        onEdit = {
                            editingMenuItem = item
                            showMenuDialog = true
                        },
                        onDelete = { deletingMenuItem = item },
                    )
                }
            }
            }
        }
    }

    if (showMenuDialog) {
        MenuEditorDialog(
            initial = editingMenuItem,
            categories = categories,
            onDismiss = { showMenuDialog = false },
            onSave = { id, catId, name, price, imagePath, isAvailable ->
                onSaveMenuItem(id, catId, name, price, imagePath, isAvailable)
                showMenuDialog = false
            },
        )
    }

    deletingMenuItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingMenuItem = null },
            title = { Text("Hapus Menu?") },
            text = { Text("Menu \"${item.name}\" akan dihapus dari daftar kasir.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMenuItem(item)
                        deletingMenuItem = null
                    },
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingMenuItem = null }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            initial = editingCategory,
            onDismiss = { showCategoryDialog = false },
            onSave = { id, name, iconKey ->
                onSaveCategory(id, name, iconKey)
                showCategoryDialog = false
            },
            onRequestDelete = editingCategory?.let { cat ->
                {
                    showCategoryDialog = false
                    deletingCategory = cat
                }
            },
        )
    }

    deletingCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text("Hapus Kategori?") },
            text = { Text("Semua menu di kategori \"${cat.name}\" juga akan terhapus.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(cat)
                        deletingCategory = null
                    },
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun MenuManageRow(
    item: MenuItemEntity,
    categoryName: String,
    iconKey: String,
    onToggleAvailable: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            val imgFile = item.imagePath?.let { File(it) }?.takeIf { it.exists() }
            if (imgFile != null) {
                AsyncImage(
                    model = imgFile,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIconFor(iconKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$categoryName • ${Formatters.formatRupiah(item.price)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Switch(
                checked = item.isAvailable,
                onCheckedChange = { onToggleAvailable() },
            )

            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "Ubah menu")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus menu",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun MenuEditorDialog(
    initial: MenuItemEntity?,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (Long, Long, String, Long, String?, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var priceText by remember { mutableStateOf(initial?.price?.toString() ?: "") }
    var selectedCategoryId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: 0L) }
    var imagePath by remember { mutableStateOf(initial?.imagePath) }
    var isAvailable by remember { mutableStateOf(initial?.isAvailable ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            imagePath = copyImageUriToInternalStorage(context, uri, "menu")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Menu Baru" else "Ubah Menu") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = null
                    },
                    label = { Text("Nama Menu") },
                    placeholder = { Text("Misal: Kopi Tubruk") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_name_input"),
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }
                        priceText = digits
                        errorMsg = null
                    },
                    label = { Text("Harga (Rp)") },
                    placeholder = { Text("5000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_price_input"),
                )

                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) },
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (imagePath == null) "Foto (Opsional)" else "Ganti Foto")
                    }
                    if (imagePath != null) {
                        TextButton(onClick = { imagePath = null }) {
                            Text("Hapus Foto")
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Tersedia dijual", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull()
                    when {
                        name.isBlank() -> errorMsg = "Nama menu wajib diisi"
                        price == null || price < 0L -> errorMsg = "Harga tidak boleh minus atau kosong"
                        selectedCategoryId == 0L -> errorMsg = "Pilih kategori terlebih dahulu"
                        else -> onSave(initial?.id ?: 0L, selectedCategoryId, name, price, imagePath, isAvailable)
                    }
                },
                modifier = Modifier.testTag("save_menu_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryEditorDialog(
    initial: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (Long, String, String) -> Unit,
    onRequestDelete: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "coffee") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Kategori Baru" else "Ubah Kategori") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kategori") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Pilih Ikon", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categoryIconOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            leadingIcon = {
                                Icon(categoryIconFor(key), contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(label) },
                        )
                    }
                }
                if (onRequestDelete != null) {
                    TextButton(onClick = onRequestDelete) {
                        Text("Hapus Kategori Ini", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(initial?.id ?: 0L, name, iconKey) },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}
