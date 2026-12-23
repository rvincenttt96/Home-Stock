
package com.homestock.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        InventoryItemEntity::class,
        ShoppingItemEntity::class,
        StockBatchEntity::class,
        ActivityLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class HomeStockDatabase : RoomDatabase() {
    abstract fun homeStockDao(): HomeStockDao

    companion object {
        @Volatile
        private var INSTANCE: HomeStockDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `stock_batches` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `inventoryItemId` INTEGER NOT NULL,
                        `quantity` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `expiryDate` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`inventoryItemId`) REFERENCES `inventory_items`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_stock_batches_inventoryItemId` " +
                        "ON `stock_batches` (`inventoryItemId`)"
                )
                // Preserve the old single expiry date as the first lot during upgrade.
                db.execSQL(
                    """
                    INSERT INTO `stock_batches`
                        (`inventoryItemId`, `quantity`, `unit`, `expiryDate`, `createdAt`)
                    SELECT `id`, `quantity`, `unit`, `expiryDate`, `updatedAt`
                    FROM `inventory_items`
                    WHERE `quantity` > 0
                    """.trimIndent()
                )
            }
        }


        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `activity_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `inventoryItemId` INTEGER,
                        `itemName` TEXT NOT NULL,
                        `actionType` TEXT NOT NULL,
                        `quantityDelta` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_activity_logs_createdAt` " +
                        "ON `activity_logs` (`createdAt`)"
                )
            }
        }

        fun getInstance(context: Context): HomeStockDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomeStockDatabase::class.java,
                    "home_stock_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
