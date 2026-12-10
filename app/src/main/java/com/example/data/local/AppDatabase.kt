package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CategoryEntity::class,
        MenuItemEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class,
        CashDrawerSessionEntity::class,
        StoreSettingsEntity::class,
        MemberEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun transactionDao(): TransactionDao
    abstract fun cashDrawerDao(): CashDrawerDao
    abstract fun storeSettingsDao(): StoreSettingsDao
    abstract fun memberDao(): MemberDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE store_settings ADD COLUMN screenOrientationMode TEXT NOT NULL DEFAULT 'AUTO'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE categories SET name = 'Makanan', iconKey = 'food' WHERE name = 'Nasi Kucing'")
                db.execSQL("UPDATE menu_items SET name = 'Nasi Goreng Spesial', price = 15000 WHERE name = 'Nasi Kucing Teri'")
                db.execSQL("UPDATE menu_items SET name = 'Mie Goreng Telur', price = 12000 WHERE name = 'Nasi Orek Tempe'")
                db.execSQL("UPDATE menu_items SET name = 'Ayam Geprek + Nasi', price = 16000 WHERE name = 'Nasi Sambal Bandeng'")
                db.execSQL("UPDATE menu_items SET name = 'Nasi Telur Dadar', price = 10000 WHERE name = 'Nasi Bakar Ayam'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS members (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        phone TEXT NOT NULL DEFAULT '',
                        discountPercent INTEGER NOT NULL DEFAULT 10,
                        points INTEGER NOT NULL DEFAULT 0,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE transactions ADD COLUMN memberId INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE transactions ADD COLUMN memberName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN discountPercent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transactions ADD COLUMN discountAmount INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kasir_angkringan.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
