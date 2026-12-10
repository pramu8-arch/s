package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String = "coffee",
    val sortOrder: Int = 0,
)

@Entity(
    tableName = "menu_items",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("categoryId")],
)
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val price: Long,
    val imagePath: String? = null,
    val isAvailable: Boolean = true,
    val sortOrder: Int = 0,
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerNameOrTable: String = "",
    val orderNote: String = "",
    val totalAmount: Long,
    val paidAmount: Long,
    val changeAmount: Long,
    val paymentMethod: String,
    val paymentChannelLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val cashSessionId: Long? = null,
    val memberId: Long? = null,
    val memberName: String = "",
    val discountPercent: Int = 0,
    val discountAmount: Long = 0L,
)

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val discountPercent: Int = 10,
    val points: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("transactionId")],
)
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val menuItemId: Long? = null,
    val menuNameSnapshot: String,
    val unitPrice: Long,
    val quantity: Int,
    val subtotal: Long,
)

data class TransactionWithItems(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId",
    )
    val items: List<TransactionItemEntity>,
)

data class BestSellerProjection(
    val menuNameSnapshot: String,
    val totalQty: Int,
    val totalRevenue: Long,
)

@Entity(tableName = "cash_sessions")
data class CashDrawerSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val openedAtMillis: Long = System.currentTimeMillis(),
    val closedAtMillis: Long? = null,
    val openingCash: Long,
    val actualClosingCash: Long? = null,
    val notes: String = "",
    val isOpen: Boolean = true,
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "Warung Kopi & Kedai Makan",
    val storeAddress: String = "Jl. Kenangan No. 18, Yogyakarta",
    val storePhone: String = "0812-3456-7890",
    val receiptFooter: String = "Matur nuwun! Monggo pinarak malih.",
    val logoPath: String? = null,
    val qrisImagePath: String? = null,
    val bankName: String = "BCA",
    val bankAccountNumber: String = "1234567890",
    val bankAccountHolder: String = "Warung Kopi Nusantara",
    val ewalletNumbers: String = "GoPay / OVO / DANA / ShopeePay: 0812-3456-7890",
    val themeMode: String = "SYSTEM",
    val screenOrientationMode: String = "AUTO",
)
