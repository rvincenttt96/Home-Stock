
package com.homestock.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeStockDao {
    @Query("SELECT * FROM inventory_items ORDER BY name COLLATE NOCASE ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE id = :id LIMIT 1")
    suspend fun getInventoryById(id: Long): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items")
    suspend fun getAllInventoryOnce(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getInventoryByBarcode(barcode: String): InventoryItemEntity?

    @Upsert
    suspend fun upsertInventory(item: InventoryItemEntity): Long

    @Query("DELETE FROM inventory_items WHERE id = :id")
    suspend fun deleteInventory(id: Long)

    @Query("SELECT * FROM stock_batches WHERE inventoryItemId = :itemId " +
        "ORDER BY CASE WHEN expiryDate IS NULL THEN 1 ELSE 0 END, expiryDate ASC, id ASC")
    suspend fun getBatchesForItem(itemId: Long): List<StockBatchEntity>

    @Query("SELECT * FROM stock_batches WHERE expiryDate IS NOT NULL AND quantity > 0")
    suspend fun getAllBatchesWithExpiry(): List<StockBatchEntity>

    @Query("SELECT * FROM stock_batches ORDER BY inventoryItemId ASC, CASE WHEN expiryDate IS NULL THEN 1 ELSE 0 END, expiryDate ASC, id ASC")
    fun observeBatches(): Flow<List<StockBatchEntity>>

    @Query("SELECT * FROM stock_batches WHERE id = :id LIMIT 1")
    suspend fun getBatchById(id: Long): StockBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBatch(batch: StockBatchEntity): Long

    @Update
    suspend fun updateBatch(batch: StockBatchEntity)

    @Query("DELETE FROM stock_batches WHERE id = :batchId")
    suspend fun deleteBatch(batchId: Long)

    @Query("DELETE FROM stock_batches WHERE inventoryItemId = :itemId")
    suspend fun deleteBatchesForItem(itemId: Long)

    @Query("SELECT * FROM shopping_items ORDER BY name COLLATE NOCASE ASC")
    fun observeShopping(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items WHERE sourceInventoryId = :sourceId LIMIT 1")
    suspend fun getShoppingBySource(sourceId: Long): ShoppingItemEntity?

    @Query("SELECT * FROM shopping_items WHERE id = :id LIMIT 1")
    suspend fun getShoppingById(id: Long): ShoppingItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShopping(item: ShoppingItemEntity): Long

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteShopping(id: Long)

    @Query("DELETE FROM shopping_items WHERE sourceInventoryId = :sourceId")
    suspend fun deleteShoppingBySource(sourceId: Long)

    @Query("UPDATE shopping_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateShoppingQuantity(id: Long, quantity: Double)

    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC, id DESC")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert
    suspend fun insertActivityLog(log: ActivityLogEntity): Long

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteActivityLog(id: Long)

    @Query("DELETE FROM activity_logs WHERE id IN (:ids)")
    suspend fun deleteActivityLogs(ids: List<Long>)

    @Query("DELETE FROM activity_logs")
    suspend fun deleteAllActivityLogs()
}
