package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartLine
import com.example.data.PosRepository
import com.example.data.local.AppDatabase
import com.example.data.local.BestSellerProjection
import com.example.data.local.CashDrawerSessionEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.MemberEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionWithItems
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    KASIR("Kasir"),
    MENU("Menu"),
    LAPORAN("Laporan"),
    PENGATURAN("Pengaturan"),
}

enum class PaymentMethod(val code: String, val label: String) {
    TUNAI("TUNAI", "Tunai"),
    QRIS("QRIS", "QRIS"),
    TRANSFER("TRANSFER", "Transfer Bank"),
    EWALLET("EWALLET", "E-Wallet"),
}

enum class ReportPeriod(val label: String) {
    HARI_INI("Hari Ini"),
    MINGGU_INI("Minggu Ini"),
    BULAN_INI("Bulan Ini"),
}

data class ReportSummary(
    val period: ReportPeriod = ReportPeriod.HARI_INI,
    val transactions: List<TransactionWithItems> = emptyList(),
    val totalRevenue: Long = 0L,
    val transactionCount: Int = 0,
    val cashTotal: Long = 0L,
    val qrisTotal: Long = 0L,
    val otherTotal: Long = 0L,
    val bestSellers: List<BestSellerProjection> = emptyList(),
)

data class PosUiState(
    val selectedTab: MainTab = MainTab.KASIR,
    val selectedCategoryId: Long? = null,
    val searchQuery: String = "",
    val cart: Map<Long, Int> = emptyMap(),
    val customerNameOrTable: String = "",
    val selectedMemberId: Long? = null,
    val orderNote: String = "",
    val showPaymentSheet: Boolean = false,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.TUNAI,
    val selectedEwalletChannel: String = "GoPay",
    val cashInputDigits: String = "",
    val paymentError: String? = null,
    val completedReceipt: TransactionWithItems? = null,
    val showCashDrawerDialog: Boolean = false,
    val reportPeriod: ReportPeriod = ReportPeriod.HARI_INI,
    val statusBannerMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class PosViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PosRepository(AppDatabase.getInstance(application))

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val menuItems: StateFlow<List<MenuItemEntity>> = repository.menuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val members: StateFlow<List<MemberEntity>> = repository.members
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionWithItems>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storeSettings: StateFlow<StoreSettingsEntity> = repository.storeSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoreSettingsEntity())

    val openCashSession: StateFlow<CashDrawerSessionEntity?> = repository.openCashSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allCashSessions: StateFlow<List<CashDrawerSessionEntity>> = repository.allCashSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cashSalesInOpenSession: StateFlow<Long> = openCashSession
        .flatMapLatest { session ->
            if (session == null) flowOf(0L) else repository.observeCashSalesForSession(session.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val cartLines: StateFlow<List<CartLine>> = combine(menuItems, _uiState) { items, state ->
        val itemMap = items.associateBy { it.id }
        state.cart.entries.mapNotNull { (menuId, qty) ->
            val menu = itemMap[menuId]
            if (menu != null && qty > 0) CartLine(menu, qty) else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val reportPeriodFlow = _uiState.map { it.reportPeriod }

    val reportSummary: StateFlow<ReportSummary> = combine(
        repository.allTransactions,
        reportPeriodFlow.flatMapLatest { period ->
            val now = System.currentTimeMillis()
            val start = when (period) {
                ReportPeriod.HARI_INI -> PosRepository.startOfDayMillis(now)
                ReportPeriod.MINGGU_INI -> PosRepository.startOfWeekMillis(now)
                ReportPeriod.BULAN_INI -> PosRepository.startOfMonthMillis(now)
            }
            repository.observeBestSellers(start, now, limit = 8)
        },
        reportPeriodFlow,
    ) { allTx, bestSellers, period ->
        val now = System.currentTimeMillis()
        val start = when (period) {
            ReportPeriod.HARI_INI -> PosRepository.startOfDayMillis(now)
            ReportPeriod.MINGGU_INI -> PosRepository.startOfWeekMillis(now)
            ReportPeriod.BULAN_INI -> PosRepository.startOfMonthMillis(now)
        }
        val filtered = allTx.filter { it.transaction.createdAtMillis in start..now }
        val cashTotal = filtered.filter { it.transaction.paymentMethod == "TUNAI" }
            .sumOf { it.transaction.totalAmount }
        val qrisTotal = filtered.filter { it.transaction.paymentMethod == "QRIS" }
            .sumOf { it.transaction.totalAmount }
        val otherTotal = filtered.filter {
            it.transaction.paymentMethod != "TUNAI" && it.transaction.paymentMethod != "QRIS"
        }.sumOf { it.transaction.totalAmount }

        ReportSummary(
            period = period,
            transactions = filtered,
            totalRevenue = filtered.sumOf { it.transaction.totalAmount },
            transactionCount = filtered.size,
            cashTotal = cashTotal,
            qrisTotal = qrisTotal,
            otherTotal = otherTotal,
            bestSellers = bestSellers,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportSummary())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectCategory(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun tapMenuItem(item: MenuItemEntity) {
        if (!item.isAvailable) return
        _uiState.update { state ->
            val currentQty = state.cart[item.id] ?: 0
            state.copy(cart = state.cart + (item.id to (currentQty + 1)))
        }
    }

    fun incrementCartItem(menuItemId: Long) {
        _uiState.update { state ->
            val currentQty = state.cart[menuItemId] ?: 0
            state.copy(cart = state.cart + (menuItemId to (currentQty + 1)))
        }
    }

    fun decrementCartItem(menuItemId: Long) {
        _uiState.update { state ->
            val currentQty = state.cart[menuItemId] ?: 0
            val nextCart = if (currentQty <= 1) {
                state.cart - menuItemId
            } else {
                state.cart + (menuItemId to (currentQty - 1))
            }
            state.copy(cart = nextCart)
        }
    }

    fun removeCartItem(menuItemId: Long) {
        _uiState.update { state ->
            state.copy(cart = state.cart - menuItemId)
        }
    }

    fun clearCart() {
        _uiState.update {
            it.copy(
                cart = emptyMap(),
                customerNameOrTable = "",
                selectedMemberId = null,
                orderNote = "",
            )
        }
    }

    fun updateCustomerNameOrTable(value: String) {
        _uiState.update { it.copy(customerNameOrTable = value) }
    }

    fun selectMember(member: MemberEntity?) {
        _uiState.update { state ->
            val nextCustomerName = when {
                member != null -> member.name
                else -> state.customerNameOrTable
            }
            state.copy(
                selectedMemberId = member?.id,
                customerNameOrTable = nextCustomerName,
            )
        }
    }

    fun saveAndSelectMember(id: Long, name: String, phone: String, discountPercent: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val savedId = repository.saveMember(
                MemberEntity(
                    id = id,
                    name = name,
                    phone = phone,
                    discountPercent = discountPercent,
                )
            )
            _uiState.update { state ->
                state.copy(
                    selectedMemberId = savedId,
                    customerNameOrTable = name.trim(),
                    statusBannerMessage = "Member '${name.trim()}' dipilih",
                )
            }
        }
    }

    fun deleteMember(member: MemberEntity) {
        viewModelScope.launch {
            repository.deleteMember(member)
            _uiState.update { state ->
                state.copy(
                    selectedMemberId = if (state.selectedMemberId == member.id) null else state.selectedMemberId,
                    statusBannerMessage = "Member '${member.name}' dihapus",
                )
            }
        }
    }

    fun updateOrderNote(value: String) {
        _uiState.update { it.copy(orderNote = value) }
    }

    fun openPaymentSheet() {
        if (cartLines.value.isEmpty()) return
        _uiState.update {
            it.copy(
                showPaymentSheet = true,
                selectedPaymentMethod = PaymentMethod.TUNAI,
                cashInputDigits = "",
                paymentError = null,
            )
        }
    }

    fun dismissPaymentSheet() {
        _uiState.update { it.copy(showPaymentSheet = false, paymentError = null) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method, paymentError = null) }
    }

    fun selectEwalletChannel(channel: String) {
        _uiState.update { it.copy(selectedEwalletChannel = channel) }
    }

    fun appendCashDigit(digit: String) {
        _uiState.update { state ->
            val raw = if (state.cashInputDigits == "0") digit else state.cashInputDigits + digit
            if (raw.length > 9) return@update state
            state.copy(cashInputDigits = raw, paymentError = null)
        }
    }

    fun backspaceCashDigit() {
        _uiState.update { state ->
            val next = if (state.cashInputDigits.isNotEmpty()) {
                state.cashInputDigits.dropLast(1)
            } else {
                ""
            }
            state.copy(cashInputDigits = next, paymentError = null)
        }
    }

    fun clearCashInput() {
        _uiState.update { it.copy(cashInputDigits = "", paymentError = null) }
    }

    fun setQuickCashAmount(amount: Long) {
        _uiState.update {
            it.copy(cashInputDigits = amount.toString(), paymentError = null)
        }
    }

    fun confirmPayment() {
        val currentCart = cartLines.value
        if (currentCart.isEmpty()) return
        val state = _uiState.value
        val activeMember = members.value.firstOrNull { it.id == state.selectedMemberId }
        val subtotal = currentCart.sumOf { it.subtotal }
        val discountAmount = if (activeMember != null) {
            (subtotal * activeMember.discountPercent.coerceIn(0, 100)) / 100L
        } else {
            0L
        }
        val total = (subtotal - discountAmount).coerceAtLeast(0L)

        val paidAmount = when (state.selectedPaymentMethod) {
            PaymentMethod.TUNAI -> state.cashInputDigits.toLongOrNull() ?: 0L
            PaymentMethod.QRIS, PaymentMethod.TRANSFER, PaymentMethod.EWALLET -> total
        }

        if (state.selectedPaymentMethod == PaymentMethod.TUNAI && paidAmount < total) {
            _uiState.update {
                it.copy(paymentError = "Uang dibayar kurang dari total belanja!")
            }
            return
        }

        val channelLabel = when (state.selectedPaymentMethod) {
            PaymentMethod.TUNAI -> "Tunai"
            PaymentMethod.QRIS -> "QRIS"
            PaymentMethod.TRANSFER -> "Transfer Bank"
            PaymentMethod.EWALLET -> state.selectedEwalletChannel
        }

        viewModelScope.launch {
            runCatching {
                repository.checkoutOrder(
                    cartLines = currentCart,
                    customerNameOrTable = state.customerNameOrTable,
                    orderNote = state.orderNote,
                    paymentMethod = state.selectedPaymentMethod.code,
                    paymentChannelLabel = channelLabel,
                    paidAmount = paidAmount,
                    selectedMember = activeMember,
                )
            }.onSuccess { receipt ->
                _uiState.update {
                    it.copy(
                        cart = emptyMap(),
                        customerNameOrTable = "",
                        selectedMemberId = null,
                        orderNote = "",
                        showPaymentSheet = false,
                        cashInputDigits = "",
                        paymentError = null,
                        completedReceipt = receipt,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(paymentError = err.message ?: "Gagal menyimpan transaksi")
                }
            }
        }
    }

    fun showReceipt(tx: TransactionWithItems) {
        _uiState.update { it.copy(completedReceipt = tx) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
    }

    fun selectReportPeriod(period: ReportPeriod) {
        _uiState.update { it.copy(reportPeriod = period) }
    }

    fun openCashDrawerDialog() {
        _uiState.update { it.copy(showCashDrawerDialog = true) }
    }

    fun dismissCashDrawerDialog() {
        _uiState.update { it.copy(showCashDrawerDialog = false) }
    }

    fun openCashDrawer(openingCash: Long, notes: String) {
        viewModelScope.launch {
            runCatching {
                repository.openCashDrawer(openingCash, notes)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showCashDrawerDialog = false,
                        statusBannerMessage = "Kas laci dibuka dengan modal awal",
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(statusBannerMessage = e.message) }
            }
        }
    }

    fun closeCashDrawer(session: CashDrawerSessionEntity, actualCash: Long, notes: String) {
        viewModelScope.launch {
            runCatching {
                repository.closeCashDrawer(session, actualCash, notes)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        showCashDrawerDialog = false,
                        statusBannerMessage = "Kas laci berhasil ditutup",
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(statusBannerMessage = e.message) }
            }
        }
    }

    fun saveCategory(id: Long, name: String, iconKey: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveCategory(
                CategoryEntity(
                    id = id,
                    name = name.trim(),
                    iconKey = iconKey,
                    sortOrder = if (id == 0L) (categories.value.maxOfOrNull { it.sortOrder } ?: 0) + 1 else 0,
                )
            )
            _uiState.update { it.copy(statusBannerMessage = "Kategori tersimpan") }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            if (_uiState.value.selectedCategoryId == category.id) {
                _uiState.update { it.copy(selectedCategoryId = null) }
            }
            _uiState.update { it.copy(statusBannerMessage = "Kategori dihapus") }
        }
    }

    fun saveMenuItem(
        id: Long,
        categoryId: Long,
        name: String,
        price: Long,
        imagePath: String?,
        isAvailable: Boolean,
    ) {
        if (name.isBlank() || price < 0L) return
        viewModelScope.launch {
            repository.saveMenuItem(
                MenuItemEntity(
                    id = id,
                    categoryId = categoryId,
                    name = name.trim(),
                    price = price,
                    imagePath = imagePath,
                    isAvailable = isAvailable,
                )
            )
            _uiState.update { it.copy(statusBannerMessage = "Menu '${name.trim()}' tersimpan") }
        }
    }

    fun toggleMenuAvailability(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.saveMenuItem(item.copy(isAvailable = !item.isAvailable))
        }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.deleteMenuItem(item)
            _uiState.update {
                it.copy(
                    cart = it.cart - item.id,
                    statusBannerMessage = "Menu '${item.name}' dihapus",
                )
            }
        }
    }

    fun saveSettings(settings: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            _uiState.update { it.copy(statusBannerMessage = "Pengaturan warung tersimpan") }
        }
    }

    fun setScreenOrientationMode(mode: String) {
        viewModelScope.launch {
            repository.saveSettings(storeSettings.value.copy(screenOrientationMode = mode))
        }
    }

    fun toggleScreenOrientation(isCurrentlyLandscape: Boolean) {
        val nextMode = if (isCurrentlyLandscape) "PORTRAIT" else "LANDSCAPE"
        setScreenOrientationMode(nextMode)
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }
}
