package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)
}

@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<MenuItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)

    @Update
    suspend fun update(item: MenuItemEntity)

    @Delete
    suspend fun delete(item: MenuItemEntity)
}

@Dao
interface TransactionDao {
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC")
    fun observeAllWithItems(): Flow<List<TransactionWithItems>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE createdAtMillis >= :startMillis AND createdAtMillis <= :endMillis ORDER BY createdAtMillis DESC")
    fun observeBetweenWithItems(startMillis: Long, endMillis: Long): Flow<List<TransactionWithItems>>

    @Query(
        """
        SELECT ti.menuNameSnapshot AS menuNameSnapshot,
               SUM(ti.quantity) AS totalQty,
               SUM(ti.subtotal) AS totalRevenue
        FROM transaction_items ti
        INNER JOIN transactions t ON t.id = ti.transactionId
        WHERE t.createdAtMillis >= :startMillis AND t.createdAtMillis <= :endMillis
        GROUP BY ti.menuNameSnapshot
        ORDER BY totalQty DESC, totalRevenue DESC
        LIMIT :limit
        """
    )
    fun observeBestSellers(startMillis: Long, endMillis: Long, limit: Int = 10): Flow<List<BestSellerProjection>>

    @Query("SELECT COUNT(*) FROM transactions WHERE createdAtMillis >= :startOfDayMillis")
    suspend fun countTransactionsSince(startOfDayMillis: Long): Int

    @Query("SELECT COALESCE(SUM(totalAmount), 0) FROM transactions WHERE cashSessionId = :sessionId AND paymentMethod = 'TUNAI'")
    fun observeCashSalesForSession(sessionId: Long): Flow<Long>

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert
    suspend fun insertItems(items: List<TransactionItemEntity>)

    @Transaction
    suspend fun insertFullTransaction(
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>,
    ): Long {
        val txId = insertTransaction(transaction)
        val linkedItems = items.map { it.copy(transactionId = txId) }
        insertItems(linkedItems)
        return txId
    }
}

@Dao
interface CashDrawerDao {
    @Query("SELECT * FROM cash_sessions ORDER BY openedAtMillis DESC")
    fun observeAllSessions(): Flow<List<CashDrawerSessionEntity>>

    @Query("SELECT * FROM cash_sessions WHERE isOpen = 1 ORDER BY openedAtMillis DESC LIMIT 1")
    fun observeOpenSession(): Flow<CashDrawerSessionEntity?>

    @Query("SELECT * FROM cash_sessions WHERE isOpen = 1 ORDER BY openedAtMillis DESC LIMIT 1")
    suspend fun getOpenSession(): CashDrawerSessionEntity?

    @Insert
    suspend fun insert(session: CashDrawerSessionEntity): Long

    @Update
    suspend fun update(session: CashDrawerSessionEntity)
}

@Dao
interface StoreSettingsDao {
    @Query("SELECT * FROM store_settings WHERE id = 1")
    fun observeSettings(): Flow<StoreSettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1")
    suspend fun getSettings(): StoreSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: StoreSettingsEntity)
}

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun observeAll(): Flow<List<MemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(member: MemberEntity): Long

    @Update
    suspend fun update(member: MemberEntity)

    @Delete
    suspend fun delete(member: MemberEntity)

    @Query("UPDATE members SET points = points + :delta WHERE id = :memberId")
    suspend fun addPoints(memberId: Long, delta: Int)
}
