package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CartLine
import com.example.data.local.CategoryEntity
import com.example.data.local.MemberEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.StoreSettingsEntity
import com.example.ui.PosUiState
import com.example.ui.components.PosTopHeader
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SuccessGreen
import com.example.util.Formatters
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    uiState: PosUiState,
    categories: List<CategoryEntity>,
    menuItems: List<MenuItemEntity>,
    members: List<MemberEntity>,
    cartLines: List<CartLine>,
    storeSettings: StoreSettingsEntity,
    onSelectCategory: (Long?) -> Unit,
    onSearchChange: (String) -> Unit,
    onTapMenu: (MenuItemEntity) -> Unit,
    onIncrementCart: (Long) -> Unit,
    onDecrementCart: (Long) -> Unit,
    onRemoveCart: (Long) -> Unit,
    onClearCart: () -> Unit,
    onCustomerChange: (String) -> Unit,
    onSelectMember: (MemberEntity?) -> Unit,
    onSaveMember: (Long, String, String, Int) -> Unit,
    onDeleteMember: (MemberEntity) -> Unit,
    onNoteChange: (String) -> Unit,
    onPayClick: () -> Unit,
    onToggleOrientation: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val filteredMenus = remember(menuItems, uiState.selectedCategoryId, uiState.searchQuery) {
        menuItems.filter { item ->
            val matchCat = uiState.selectedCategoryId == null || item.categoryId == uiState.selectedCategoryId
            val q = uiState.searchQuery.trim()
            val matchQuery = q.isEmpty() || item.name.contains(q, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    val activeMember = remember(members, uiState.selectedMemberId) {
        members.firstOrNull { it.id == uiState.selectedMemberId }
    }
    val subtotalAmount = remember(cartLines) { cartLines.sumOf { it.subtotal } }
    val discountAmount = remember(subtotalAmount, activeMember) {
        if (activeMember != null) (subtotalAmount * activeMember.discountPercent.coerceIn(0, 100)) / 100L else 0L
    }
    val totalAmount = (subtotalAmount - discountAmount).coerceAtLeast(0L)
    val totalItemCount = remember(cartLines) { cartLines.sumOf { it.quantity } }
    var showMobileCartSheet by remember { mutableStateOf(false) }
    var showMemberPicker by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        val isWideLayout = maxWidth >= 600.dp

        if (isWideLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left: Streamlined Catalog Workspace
                MenuCatalogSection(
                    storeSettings = storeSettings,
                    categories = categories,
                    categoryMap = categoryMap,
                    selectedCategoryId = uiState.selectedCategoryId,
                    searchQuery = uiState.searchQuery,
                    customerNameOrTable = uiState.customerNameOrTable,
                    activeMember = activeMember,
                    filteredMenus = filteredMenus,
                    cartMap = uiState.cart,
                    isLandscape = isLandscape,
                    isWideLayout = true,
                    onCustomerChange = onCustomerChange,
                    onOpenMemberPicker = { showMemberPicker = true },
                    onToggleOrientation = { onToggleOrientation(isLandscape) },
                    onSelectCategory = onSelectCategory,
                    onSearchChange = onSearchChange,
                    onTapMenu = onTapMenu,
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                )

                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Right: Docked Order Ticket Panel
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight(),
                ) {
                    CartPanelContent(
                        cartLines = cartLines,
                        subtotalAmount = subtotalAmount,
                        discountAmount = discountAmount,
                        totalAmount = totalAmount,
                        totalItemCount = totalItemCount,
                        customerNameOrTable = uiState.customerNameOrTable,
                        activeMember = activeMember,
                        orderNote = uiState.orderNote,
                        onOpenMemberPicker = { showMemberPicker = true },
                        onIncrementCart = onIncrementCart,
                        onDecrementCart = onDecrementCart,
                        onRemoveCart = onRemoveCart,
                        onClearCart = onClearCart,
                        onCustomerChange = onCustomerChange,
                        onNoteChange = onNoteChange,
                        onPayClick = onPayClick,
                    )
                }
            }
        } else {
            // Compact Phone Layout: Catalog + Floating Checkout Dock
            Box(modifier = Modifier.fillMaxSize()) {
                MenuCatalogSection(
                    storeSettings = storeSettings,
                    categories = categories,
                    categoryMap = categoryMap,
                    selectedCategoryId = uiState.selectedCategoryId,
                    searchQuery = uiState.searchQuery,
                    customerNameOrTable = uiState.customerNameOrTable,
                    activeMember = activeMember,
                    filteredMenus = filteredMenus,
                    cartMap = uiState.cart,
                    isLandscape = isLandscape,
                    isWideLayout = false,
                    onCustomerChange = onCustomerChange,
                    onOpenMemberPicker = { showMemberPicker = true },
                    onToggleOrientation = { onToggleOrientation(isLandscape) },
                    onSelectCategory = onSelectCategory,
                    onSearchChange = onSearchChange,
                    onTapMenu = onTapMenu,
                    bottomExtraPadding = if (totalItemCount > 0) 92.dp else 16.dp,
                    modifier = Modifier.fillMaxSize(),
                )

                AnimatedVisibility(
                    visible = totalItemCount > 0,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    MobileBottomCartBar(
                        totalItemCount = totalItemCount,
                        totalAmount = totalAmount,
                        onOpenCart = { showMobileCartSheet = true },
                        onPayNow = onPayClick,
                    )
                }
            }

            if (showMobileCartSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showMobileCartSheet = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 580.dp),
                    ) {
                        CartPanelContent(
                            cartLines = cartLines,
                            subtotalAmount = subtotalAmount,
                            discountAmount = discountAmount,
                            totalAmount = totalAmount,
                            totalItemCount = totalItemCount,
                            customerNameOrTable = uiState.customerNameOrTable,
                            activeMember = activeMember,
                            orderNote = uiState.orderNote,
                            onOpenMemberPicker = { showMemberPicker = true },
                            onIncrementCart = onIncrementCart,
                            onDecrementCart = onDecrementCart,
                            onRemoveCart = onRemoveCart,
                            onClearCart = onClearCart,
                            onCustomerChange = onCustomerChange,
                            onNoteChange = onNoteChange,
                            onPayClick = {
                                showMobileCartSheet = false
                                onPayClick()
                            },
                        )
                    }
                }
            }
        }
    }

    if (showMemberPicker) {
        MemberPickerDialog(
            members = members,
            selectedMemberId = uiState.selectedMemberId,
            onDismiss = { showMemberPicker = false },
            onSelectMember = onSelectMember,
            onSaveMember = onSaveMember,
            onDeleteMember = onDeleteMember,
        )
    }
}

@Composable
private fun MenuCatalogSection(
    storeSettings: StoreSettingsEntity,
    categories: List<CategoryEntity>,
    categoryMap: Map<Long, CategoryEntity>,
    selectedCategoryId: Long?,
    searchQuery: String,
    customerNameOrTable: String,
    activeMember: MemberEntity?,
    filteredMenus: List<MenuItemEntity>,
    cartMap: Map<Long, Int>,
    isLandscape: Boolean,
    isWideLayout: Boolean,
    onCustomerChange: (String) -> Unit,
    onOpenMemberPicker: () -> Unit,
    onToggleOrientation: () -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onSearchChange: (String) -> Unit,
    onTapMenu: (MenuItemEntity) -> Unit,
    modifier: Modifier = Modifier,
    bottomExtraPadding: Dp = 16.dp,
) {
    val logoFile = storeSettings.logoPath?.let { File(it) }?.takeIf { it.exists() }

    Column(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        // Clean Commercial POS Header
        PosTopHeader(
            title = storeSettings.storeName.ifBlank { "Kasir Kopi" },
            subtitle = if (activeMember != null) {
                "Member aktif: ${activeMember.name} (Diskon ${activeMember.discountPercent}%)"
            } else {
                "Point of Sale • ${filteredMenus.size} menu tampil"
            },
            leadingContent = {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(38.dp),
                ) {
                    if (logoFile != null) {
                        AsyncImage(
                            model = logoFile,
                            contentDescription = "Logo Warung",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_warung_logo_1796906618893),
                            contentDescription = "Logo Warung",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            },
            trailingContent = {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleOrientation)
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_orientation_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = "Ubah orientasi layar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isLandscape) "Portrait" else "Landscape",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Streamlined Order Context + Search Toolbar
        if (isWideLayout) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                CustomerInputField(
                    value = customerNameOrTable,
                    onValueChange = onCustomerChange,
                    modifier = Modifier.weight(1f),
                )
                MemberSelectorPill(
                    activeMember = activeMember,
                    onClick = onOpenMemberPicker,
                )
                SearchMenuField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CustomerInputField(
                        value = customerNameOrTable,
                        onValueChange = onCustomerChange,
                        modifier = Modifier.weight(1f),
                    )
                    MemberSelectorPill(
                        activeMember = activeMember,
                        onClick = onOpenMemberPicker,
                    )
                }
                SearchMenuField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Crisp Category Pill Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                CategoryTabPill(
                    label = "Semua",
                    selected = selectedCategoryId == null,
                    icon = null,
                    onClick = { onSelectCategory(null) },
                    modifier = Modifier.testTag("category_chip_all"),
                )
            }
            items(categories, key = { it.id }) { cat ->
                CategoryTabPill(
                    label = cat.name,
                    selected = selectedCategoryId == cat.id,
                    icon = categoryIconFor(cat.iconKey),
                    onClick = { onSelectCategory(cat.id) },
                    modifier = Modifier.testTag("category_chip_${cat.id}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredMenus.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_state_1796906617713),
                        contentDescription = "Menu kosong",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Menu tidak ditemukan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Pilih kategori lain atau tambah menu di tab Menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = bottomExtraPadding,
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filteredMenus, key = { it.id }) { item ->
                    val qtyInCart = cartMap[item.id] ?: 0
                    val catIconKey = categoryMap[item.categoryId]?.iconKey ?: "coffee"
                    MenuTapCard(
                        item = item,
                        iconKey = catIconKey,
                        qtyInCart = qtyInCart,
                        onTap = { onTapMenu(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text("Pemesan / meja...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null, modifier = Modifier.size(18.dp)) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.testTag("customer_name_top_input"),
    )
}

@Composable
private fun MemberSelectorPill(
    activeMember: MemberEntity?,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (activeMember != null) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            1.dp,
            if (activeMember != null) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("select_member_button"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CardMembership,
                contentDescription = "Pilih Member",
                tint = if (activeMember != null) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = activeMember?.name ?: "Member",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (activeMember != null) {
                        "-${activeMember.discountPercent}%"
                    } else {
                        "Umum"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeMember != null) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun SearchMenuField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text("Cari menu...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Rounded.Clear, contentDescription = "Hapus pencarian", modifier = Modifier.size(18.dp))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.testTag("menu_search_input"),
    )
}

@Composable
private fun CategoryTabPill(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        label = "catTabBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        label = "catTabFg",
    )
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        contentColor = contentColor,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun MenuTapCard(
    item: MenuItemEntity,
    iconKey: String,
    qtyInCart: Int,
    onTap: () -> Unit,
) {
    val isSelected = qtyInCart > 0
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardBorderColor",
    )
    val cardContainer by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardBgColor",
    )

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainer),
        border = BorderStroke(width = if (isSelected) 2.dp else 1.dp, color = borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp)
            .alpha(if (item.isAvailable) 1f else 0.5f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = item.isAvailable, onClick = onTap)
            .testTag("menu_card_${item.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val imgFile = item.imagePath?.let { File(it) }?.takeIf { it.exists() }
                if (imgFile != null) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIconFor(iconKey),
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.onSecondary
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                if (qtyInCart > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ) {
                        Text(
                            text = "${qtyInCart}x",
                            fontFamily = JetBrainsMono,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                } else if (!item.isAvailable) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Text(
                            text = "Habis",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = Formatters.formatRupiah(item.price),
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
        }
    }
}

@Composable
private fun MobileBottomCartBar(
    totalItemCount: Int,
    totalAmount: Long,
    onOpenCart: () -> Unit,
    onPayNow: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenCart)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("mobile_cart_bar"),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = "Keranjang",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$totalItemCount item • Lihat Pesanan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandLess,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp),
                    )
                }
                AnimatedContent(targetState = totalAmount, label = "mobileTotalAnim") { amount ->
                    Text(
                        text = Formatters.formatRupiah(amount),
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Button(
                onClick = onPayNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SuccessGreen,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("mobile_pay_button"),
            ) {
                Text(
                    text = "Bayar",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CartPanelContent(
    cartLines: List<CartLine>,
    subtotalAmount: Long,
    discountAmount: Long,
    totalAmount: Long,
    totalItemCount: Int,
    customerNameOrTable: String,
    activeMember: MemberEntity?,
    orderNote: String,
    onOpenMemberPicker: () -> Unit,
    onIncrementCart: (Long) -> Unit,
    onDecrementCart: (Long) -> Unit,
    onRemoveCart: (Long) -> Unit,
    onClearCart: () -> Unit,
    onCustomerChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onPayClick: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isShortHeight = maxHeight < 460.dp
        val outerPadding = if (isShortHeight) 10.dp else 16.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding),
        ) {
            // Order Ticket Header
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Pesanan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (totalItemCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "$totalItemCount",
                                fontFamily = JetBrainsMono,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (activeMember != null) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenMemberPicker),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Icon(Icons.Rounded.CardMembership, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (activeMember != null) "-${activeMember.discountPercent}%" else "Member",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    if (cartLines.isNotEmpty()) {
                        TextButton(
                            onClick = onClearCart,
                            modifier = Modifier.testTag("clear_cart_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Customer / Table & Order Note inputs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = customerNameOrTable,
                    onValueChange = onCustomerChange,
                    label = { Text("Pemesan / Meja") },
                    placeholder = { Text("Meja 2") },
                    leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("customer_table_input"),
                )
                OutlinedTextField(
                    value = orderNote,
                    onValueChange = onNoteChange,
                    label = { Text("Catatan") },
                    placeholder = { Text("Tanpa gula") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("order_note_input"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (cartLines.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_state_1796906617713),
                            contentDescription = "Keranjang kosong",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(if (isShortHeight) 60.dp else 96.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(modifier = Modifier.height(if (isShortHeight) 6.dp else 10.dp))
                        Text(
                            text = "Belum ada item",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (!isShortHeight) {
                            Text(
                                text = "Pilih menu di sebelah kiri untuk memulai transaksi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                ) {
                    items(cartLines, key = { it.menuItem.id }) { line ->
                        CartItemRow(
                            line = line,
                            onIncrement = { onIncrementCart(line.menuItem.id) },
                            onDecrement = { onDecrementCart(line.menuItem.id) },
                            onRemove = { onRemoveCart(line.menuItem.id) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            // Clean Checkout Summary Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    if (activeMember != null && discountAmount > 0L) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Subtotal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = Formatters.formatRupiah(subtotalAmount),
                                fontFamily = JetBrainsMono,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Diskon Member (${activeMember.discountPercent}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "-${Formatters.formatRupiah(discountAmount)}",
                                fontFamily = JetBrainsMono,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "TOTAL",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AnimatedContent(targetState = totalAmount, label = "cartTotalAnim") { amount ->
                            Text(
                                text = Formatters.formatRupiah(amount),
                                fontFamily = JetBrainsMono,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("cart_total_text"),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onPayClick,
                enabled = cartLines.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SuccessGreen,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isShortHeight) 48.dp else 52.dp)
                    .testTag("pay_now_button"),
            ) {
                Icon(Icons.Rounded.Payments, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (cartLines.isEmpty()) "BAYAR SEKARANG" else "BAYAR • ${Formatters.formatRupiah(totalAmount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CartItemRow(
    line: CartLine,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = line.menuItem.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${Formatters.formatRupiah(line.menuItem.price)} • ${Formatters.formatRupiah(line.subtotal)}",
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(36.dp),
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("cart_dec_${line.menuItem.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Kurangi",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Text(
                text = line.quantity.toString(),
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp),
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(36.dp),
            ) {
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("cart_inc_${line.menuItem.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("cart_remove_${line.menuItem.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus item",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
