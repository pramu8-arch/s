package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TransactionWithItems
import com.example.ui.MainTab
import com.example.ui.PosViewModel
import com.example.ui.screens.KasirScreen
import com.example.ui.screens.MenuManagerScreen
import com.example.ui.screens.PaymentDialog
import com.example.ui.screens.ReceiptDialog
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KasirKopiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PosViewModel = viewModel()
            val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()

            LaunchedEffect(storeSettings.screenOrientationMode) {
                requestedOrientation = when (storeSettings.screenOrientationMode) {
                    "LANDSCAPE" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    "PORTRAIT" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }

            val isDark = when (storeSettings.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            KasirKopiTheme(darkTheme = isDark) {
                KasirAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun KasirAppRoot(viewModel: PosViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val menuItems by viewModel.menuItems.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val cartLines by viewModel.cartLines.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    val openCashSession by viewModel.openCashSession.collectAsStateWithLifecycle()
    val allCashSessions by viewModel.allCashSessions.collectAsStateWithLifecycle()
    val cashSalesInOpenSession by viewModel.cashSalesInOpenSession.collectAsStateWithLifecycle()
    val reportSummary by viewModel.reportSummary.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    // System back on secondary tabs returns to Kasir
    BackHandler(enabled = uiState.selectedTab != MainTab.KASIR) {
        viewModel.selectTab(MainTab.KASIR)
    }

    val navItems = remember {
        listOf(
            Triple(MainTab.KASIR, Icons.Rounded.PointOfSale, Icons.Outlined.PointOfSale),
            Triple(MainTab.MENU, Icons.Rounded.RestaurantMenu, Icons.Outlined.RestaurantMenu),
            Triple(MainTab.LAPORAN, Icons.Rounded.Assessment, Icons.Outlined.Assessment),
            Triple(MainTab.PENGATURAN, Icons.Rounded.Settings, Icons.Outlined.Settings),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        if (useNavigationRail) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(46.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_warung_logo_1796906618893),
                                    contentDescription = "Kasir Kopi",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                        .clip(CircleShape),
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "POS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        },
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        navItems.forEach { (tab, activeIcon, inactiveIcon) ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) activeIcon else inactiveIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }

                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        TabContent(
                            uiState = uiState,
                            categories = categories,
                            menuItems = menuItems,
                            members = members,
                            cartLines = cartLines,
                            storeSettings = storeSettings,
                            openCashSession = openCashSession,
                            allCashSessions = allCashSessions,
                            cashSalesInOpenSession = cashSalesInOpenSession,
                            reportSummary = reportSummary,
                            allTransactions = allTransactions,
                            viewModel = viewModel,
                        )
                    }
                }
            }
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    androidx.compose.foundation.layout.Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navItems.forEach { (tab, activeIcon, inactiveIcon) ->
                                val selected = uiState.selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) activeIcon else inactiveIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.secondary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    TabContent(
                        uiState = uiState,
                        categories = categories,
                        menuItems = menuItems,
                        members = members,
                        cartLines = cartLines,
                        storeSettings = storeSettings,
                        openCashSession = openCashSession,
                        allCashSessions = allCashSessions,
                        cashSalesInOpenSession = cashSalesInOpenSession,
                        reportSummary = reportSummary,
                        allTransactions = allTransactions,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }

    if (uiState.showPaymentSheet) {
        val activeMember = members.firstOrNull { it.id == uiState.selectedMemberId }
        val subtotal = cartLines.sumOf { it.subtotal }
        val discount = if (activeMember != null) {
            (subtotal * activeMember.discountPercent.coerceIn(0, 100)) / 100L
        } else {
            0L
        }
        val total = (subtotal - discount).coerceAtLeast(0L)
        PaymentDialog(
            uiState = uiState,
            totalAmount = total,
            storeSettings = storeSettings,
            onDismiss = viewModel::dismissPaymentSheet,
            onSelectMethod = viewModel::selectPaymentMethod,
            onSelectEwallet = viewModel::selectEwalletChannel,
            onAppendDigit = viewModel::appendCashDigit,
            onBackspace = viewModel::backspaceCashDigit,
            onClearCash = viewModel::clearCashInput,
            onQuickCash = viewModel::setQuickCashAmount,
            onConfirmPayment = viewModel::confirmPayment,
            onGoToSettings = { viewModel.selectTab(MainTab.PENGATURAN) },
        )
    }

    uiState.completedReceipt?.let { receipt ->
        ReceiptDialog(
            txWithItems = receipt,
            storeSettings = storeSettings,
            onDismiss = viewModel::dismissReceipt,
        )
    }
}

@Composable
private fun TabContent(
    uiState: com.example.ui.PosUiState,
    categories: List<com.example.data.local.CategoryEntity>,
    menuItems: List<com.example.data.local.MenuItemEntity>,
    members: List<com.example.data.local.MemberEntity>,
    cartLines: List<com.example.data.CartLine>,
    storeSettings: com.example.data.local.StoreSettingsEntity,
    openCashSession: com.example.data.local.CashDrawerSessionEntity?,
    allCashSessions: List<com.example.data.local.CashDrawerSessionEntity>,
    cashSalesInOpenSession: Long,
    reportSummary: com.example.ui.ReportSummary,
    allTransactions: List<TransactionWithItems>,
    viewModel: PosViewModel,
) {
    when (uiState.selectedTab) {
        MainTab.KASIR -> KasirScreen(
            uiState = uiState,
            categories = categories,
            menuItems = menuItems,
            members = members,
            cartLines = cartLines,
            storeSettings = storeSettings,
            onSelectCategory = viewModel::selectCategory,
            onSearchChange = viewModel::updateSearchQuery,
            onTapMenu = viewModel::tapMenuItem,
            onIncrementCart = viewModel::incrementCartItem,
            onDecrementCart = viewModel::decrementCartItem,
            onRemoveCart = viewModel::removeCartItem,
            onClearCart = viewModel::clearCart,
            onCustomerChange = viewModel::updateCustomerNameOrTable,
            onSelectMember = viewModel::selectMember,
            onSaveMember = viewModel::saveAndSelectMember,
            onDeleteMember = viewModel::deleteMember,
            onNoteChange = viewModel::updateOrderNote,
            onPayClick = viewModel::openPaymentSheet,
            onToggleOrientation = viewModel::toggleScreenOrientation,
        )

        MainTab.MENU -> MenuManagerScreen(
            categories = categories,
            menuItems = menuItems,
            onSaveCategory = viewModel::saveCategory,
            onDeleteCategory = viewModel::deleteCategory,
            onSaveMenuItem = viewModel::saveMenuItem,
            onToggleAvailability = viewModel::toggleMenuAvailability,
            onDeleteMenuItem = viewModel::deleteMenuItem,
        )

        MainTab.LAPORAN -> ReportsScreen(
            reportSummary = reportSummary,
            allTransactions = allTransactions,
            storeSettings = storeSettings,
            openSession = openCashSession,
            cashSalesInOpenSession = cashSalesInOpenSession,
            allCashSessions = allCashSessions,
            showCashDrawerDialog = uiState.showCashDrawerDialog,
            onSelectPeriod = viewModel::selectReportPeriod,
            onOpenCashDrawerDialog = viewModel::openCashDrawerDialog,
            onDismissCashDrawerDialog = viewModel::dismissCashDrawerDialog,
            onOpenCashDrawer = viewModel::openCashDrawer,
            onCloseCashDrawer = viewModel::closeCashDrawer,
            onSelectTransaction = viewModel::showReceipt,
            onNotifyMessage = viewModel::showStatusMessage,
        )

        MainTab.PENGATURAN -> SettingsScreen(
            settings = storeSettings,
            onSaveSettings = viewModel::saveSettings,
        )
    }
}
