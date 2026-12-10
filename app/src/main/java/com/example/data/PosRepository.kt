package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.BestSellerProjection
import com.example.data.local.CashDrawerSessionEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.MemberEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionItemEntity
import com.example.data.local.TransactionWithItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CartLine(
    val menuItem: MenuItemEntity,
    val quantity: Int,
) {
    val subtotal: Long get() = menuItem.price * quantity
}

class PosRepository(private val db: AppDatabase) {
    private val categoryDao = db.categoryDao()
    private val menuItemDao = db.menuItemDao()
    private val transactionDao = db.transactionDao()
    private val cashDrawerDao = db.cashDrawerDao()
    private val settingsDao = db.storeSettingsDao()
    private val memberDao = db.memberDao()

    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val menuItems: Flow<List<MenuItemEntity>> = menuItemDao.observeAll()
    val members: Flow<List<MemberEntity>> = memberDao.observeAll()
    val allTransactions: Flow<List<TransactionWithItems>> = transactionDao.observeAllWithItems()
    val openCashSession: Flow<CashDrawerSessionEntity?> = cashDrawerDao.observeOpenSession()
    val allCashSessions: Flow<List<CashDrawerSessionEntity>> = cashDrawerDao.observeAllSessions()
    val storeSettings: Flow<StoreSettingsEntity> = settingsDao.observeSettings().map {
        it ?: StoreSettingsEntity()
    }

    fun observeCashSalesForSession(sessionId: Long): Flow<Long> =
        transactionDao.observeCashSalesForSession(sessionId)

    fun observeBestSellers(startMillis: Long, endMillis: Long, limit: Int = 8): Flow<List<BestSellerProjection>> =
        transactionDao.observeBestSellers(startMillis, endMillis, limit)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (settingsDao.getSettings() == null) {
            settingsDao.upsert(StoreSettingsEntity())
        }
        if (categoryDao.count() == 0) {
            val catMinuman = categoryDao.insert(CategoryEntity(name = "Minuman", iconKey = "coffee", sortOrder = 1))
            val catMakanan = categoryDao.insert(CategoryEntity(name = "Makanan", iconKey = "food", sortOrder = 2))
            val catGorengan = categoryDao.insert(CategoryEntity(name = "Gorengan", iconKey = "fried", sortOrder = 3))
            val catSnack = categoryDao.insert(CategoryEntity(name = "Snack & Roti", iconKey = "snack", sortOrder = 4))

            val seedMenus = listOf(
                // Minuman
                MenuItemEntity(categoryId = catMinuman, name = "Kopi Tubruk Hitam", price = 5000, sortOrder = 1),
                MenuItemEntity(categoryId = catMinuman, name = "Kopi Susu Gula Aren", price = 12000, sortOrder = 2),
                MenuItemEntity(categoryId = catMinuman, name = "Kopi Tubruk Susu", price = 8000, sortOrder = 3),
                MenuItemEntity(categoryId = catMinuman, name = "Es Teh Manis", price = 4000, sortOrder = 4),
                MenuItemEntity(categoryId = catMinuman, name = "Teh Hangat", price = 3000, sortOrder = 5),
                MenuItemEntity(categoryId = catMinuman, name = "Wedang Jahe Susu", price = 8000, sortOrder = 6),
                MenuItemEntity(categoryId = catMinuman, name = "Es Jeruk Segar", price = 5000, sortOrder = 7),
                MenuItemEntity(categoryId = catMinuman, name = "Cokelat Hangat / Es", price = 10000, sortOrder = 8),

                // Makanan
                MenuItemEntity(categoryId = catMakanan, name = "Nasi Goreng Spesial", price = 15000, sortOrder = 1),
                MenuItemEntity(categoryId = catMakanan, name = "Mie Goreng Telur", price = 12000, sortOrder = 2),
                MenuItemEntity(categoryId = catMakanan, name = "Mie Rebus Spesial", price = 12000, sortOrder = 3),
                MenuItemEntity(categoryId = catMakanan, name = "Ayam Geprek + Nasi", price = 16000, sortOrder = 4),
                MenuItemEntity(categoryId = catMakanan, name = "Nasi Telur Dadar", price = 10000, sortOrder = 5),
                MenuItemEntity(categoryId = catMakanan, name = "Soto Ayam Hangat", price = 14000, sortOrder = 6),

                // Gorengan
                MenuItemEntity(categoryId = catGorengan, name = "Tempe Mendoan", price = 2000, sortOrder = 1),
                MenuItemEntity(categoryId = catGorengan, name = "Tahu Isi Pedas", price = 2000, sortOrder = 2),
                MenuItemEntity(categoryId = catGorengan, name = "Bakwan Sayur", price = 2000, sortOrder = 3),
                MenuItemEntity(categoryId = catGorengan, name = "Pisang Goreng Cokelat", price = 5000, sortOrder = 4),

                // Snack & Roti
                MenuItemEntity(categoryId = catSnack, name = "Roti Bakar Cokelat Keju", price = 10000, sortOrder = 1),
                MenuItemEntity(categoryId = catSnack, name = "Kentang Goreng", price = 10000, sortOrder = 2),
                MenuItemEntity(categoryId = catSnack, name = "Singkong Goreng Keju", price = 8000, sortOrder = 3),
                MenuItemEntity(categoryId = catSnack, name = "Kacang Bawang", price = 3000, sortOrder = 4),
            )
            menuItemDao.insertAll(seedMenus)
        }
    }

    suspend fun saveCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        if (category.id == 0L) categoryDao.insert(category) else categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        categoryDao.delete(category)
    }

    suspend fun saveMenuItem(item: MenuItemEntity) = withContext(Dispatchers.IO) {
        require(item.price >= 0L) { "Harga tidak boleh negatif" }
        require(item.name.isNotBlank()) { "Nama menu tidak boleh kosong" }
        if (item.id == 0L) menuItemDao.insert(item) else menuItemDao.update(item)
    }

    suspend fun deleteMenuItem(item: MenuItemEntity) = withContext(Dispatchers.IO) {
        menuItemDao.delete(item)
    }

    suspend fun saveSettings(settings: StoreSettingsEntity) = withContext(Dispatchers.IO) {
        settingsDao.upsert(settings)
    }

    suspend fun openCashDrawer(openingCash: Long, notes: String) = withContext(Dispatchers.IO) {
        require(openingCash >= 0L) { "Modal awal tidak boleh minus" }
        val existing = cashDrawerDao.getOpenSession()
        if (existing == null) {
            cashDrawerDao.insert(
                CashDrawerSessionEntity(
                    openedAtMillis = System.currentTimeMillis(),
                    openingCash = openingCash,
                    notes = notes.trim(),
                    isOpen = true,
                )
            )
        }
    }

    suspend fun closeCashDrawer(session: CashDrawerSessionEntity, actualClosingCash: Long, notes: String) =
        withContext(Dispatchers.IO) {
            require(actualClosingCash >= 0L) { "Uang akhir tidak boleh minus" }
            cashDrawerDao.update(
                session.copy(
                    closedAtMillis = System.currentTimeMillis(),
                    actualClosingCash = actualClosingCash,
                    notes = notes.trim().ifEmpty { session.notes },
                    isOpen = false,
                )
            )
        }

    suspend fun saveMember(member: MemberEntity): Long = withContext(Dispatchers.IO) {
        require(member.name.isNotBlank()) { "Nama member tidak boleh kosong" }
        val clean = member.copy(
            name = member.name.trim(),
            phone = member.phone.trim(),
            discountPercent = member.discountPercent.coerceIn(0, 100),
        )
        if (clean.id == 0L) {
            memberDao.insert(clean)
        } else {
            memberDao.update(clean)
            clean.id
        }
    }

    suspend fun deleteMember(member: MemberEntity) = withContext(Dispatchers.IO) {
        memberDao.delete(member)
    }

    suspend fun checkoutOrder(
        cartLines: List<CartLine>,
        customerNameOrTable: String,
        orderNote: String,
        paymentMethod: String,
        paymentChannelLabel: String,
        paidAmount: Long,
        selectedMember: MemberEntity? = null,
    ): TransactionWithItems = withContext(Dispatchers.IO) {
        require(cartLines.isNotEmpty()) { "Keranjang belanja kosong" }
        val subtotalAmount = cartLines.sumOf { it.subtotal }
        val discountPercent = selectedMember?.discountPercent?.coerceIn(0, 100) ?: 0
        val discountAmount = (subtotalAmount * discountPercent) / 100L
        val finalTotal = (subtotalAmount - discountAmount).coerceAtLeast(0L)
        require(finalTotal >= 0L) { "Total tidak valid" }
        require(paidAmount >= finalTotal) { "Uang dibayar kurang dari total belanja" }

        val now = System.currentTimeMillis()
        val startOfDay = startOfDayMillis(now)
        val seq = transactionDao.countTransactionsSince(startOfDay) + 1
        val dateCode = SimpleDateFormat("yyMMdd", Locale("id", "ID")).format(Date(now))
        val invoiceNumber = "AK-$dateCode-${seq.toString().padStart(3, '0')}"

        val activeSession = cashDrawerDao.getOpenSession()
        val txEntity = TransactionEntity(
            invoiceNumber = invoiceNumber,
            customerNameOrTable = customerNameOrTable.trim().ifEmpty { selectedMember?.name ?: "" },
            orderNote = orderNote.trim(),
            totalAmount = finalTotal,
            paidAmount = paidAmount,
            changeAmount = (paidAmount - finalTotal).coerceAtLeast(0L),
            paymentMethod = paymentMethod,
            paymentChannelLabel = paymentChannelLabel,
            createdAtMillis = now,
            cashSessionId = activeSession?.id,
            memberId = selectedMember?.id,
            memberName = selectedMember?.name ?: "",
            discountPercent = discountPercent,
            discountAmount = discountAmount,
        )
        val txItems = cartLines.map { line ->
            TransactionItemEntity(
                transactionId = 0L,
                menuItemId = line.menuItem.id,
                menuNameSnapshot = line.menuItem.name,
                unitPrice = line.menuItem.price,
                quantity = line.quantity,
                subtotal = line.subtotal,
            )
        }
        val txId = transactionDao.insertFullTransaction(txEntity, txItems)
        if (selectedMember != null) {
            val earnedPoints = (finalTotal / 10_000L).toInt()
            if (earnedPoints > 0) {
                memberDao.addPoints(selectedMember.id, earnedPoints)
            }
        }
        val savedTx = txEntity.copy(id = txId)
        val savedItems = txItems.map { it.copy(transactionId = txId) }
        TransactionWithItems(savedTx, savedItems)
    }

    companion object {
        fun startOfDayMillis(timeMillis: Long = System.currentTimeMillis()): Long {
            val cal = Calendar.getInstance().apply {
                timeInMillis = timeMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        fun startOfWeekMillis(timeMillis: Long = System.currentTimeMillis()): Long {
            val cal = Calendar.getInstance().apply {
                timeInMillis = timeMillis
                firstDayOfWeek = Calendar.MONDAY
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        fun startOfMonthMillis(timeMillis: Long = System.currentTimeMillis()): Long {
            val cal = Calendar.getInstance().apply {
                timeInMillis = timeMillis
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }
    }
}
