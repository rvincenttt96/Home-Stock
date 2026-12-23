
package com.homestock.app.data

import android.content.Context
import androidx.room.withTransaction
import com.homestock.app.notifications.HomeStockNotifications
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

sealed class InventorySaveResult {
    data object Saved : InventorySaveResult()
    data class BarcodeTaken(val barcode: String) : InventorySaveResult()
    data object MissingItem : InventorySaveResult()
}

class HomeStockRepository(
    private val database: HomeStockDatabase,
    context: Context,
    private val httpClient: OkHttpClient = OkHttpClient()
) {
    private val dao = database.homeStockDao()
    private val notifications = HomeStockNotifications(context.applicationContext)

    fun observeInventory(): Flow<List<InventoryItemEntity>> = dao.observeInventory()
    fun observeShopping(): Flow<List<ShoppingItemEntity>> = dao.observeShopping()
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>> = dao.observeActivityLogs()
    fun observeBatches(): Flow<List<StockBatchEntity>> = dao.observeBatches()

    suspend fun deleteActivityLog(id: Long) = dao.deleteActivityLog(id)

    suspend fun deleteActivityLogs(ids: List<Long>) {
        if (ids.isNotEmpty()) dao.deleteActivityLogs(ids.distinct())
    }

    suspend fun clearActivityLogs() = dao.deleteAllActivityLogs()

    private suspend fun recordActivity(
        itemId: Long?, itemName: String, actionType: String,
        quantityDelta: Double, unit: String, note: String
    ) {
        if (kotlin.math.abs(quantityDelta) < 0.000001 && actionType != "ITEM_DELETED") return
        dao.insertActivityLog(
            ActivityLogEntity(
                inventoryItemId = itemId,
                itemName = itemName,
                actionType = actionType,
                quantityDelta = quantityDelta,
                unit = unit,
                note = note
            )
        )
    }

    suspend fun refreshStockNotifications() {
        dao.getAllInventoryOnce().forEach { notifications.notifyStockState(it) }
    }

    /**
     * New product: create its first batch.
     * Existing barcode: create a separate batch for this purchase.
     * Editing an existing product: reconcile total quantity against its existing batches.
     */
    suspend fun saveInventory(item: InventoryItemEntity): InventorySaveResult {
        val outcome = database.withTransaction { persistInventory(item) }
        return when (outcome) {
            is PersistInventoryResult.Saved -> {
                notifications.notifyStockState(outcome.item)
                InventorySaveResult.Saved
            }
            is PersistInventoryResult.BarcodeTaken -> InventorySaveResult.BarcodeTaken(outcome.barcode)
            PersistInventoryResult.Missing -> InventorySaveResult.MissingItem
        }
    }

    suspend fun addPurchaseBatch(itemId: Long, quantity: Double, expiryDate: String?) {
        val updated = database.withTransaction {
            applyPurchaseBatch(itemId, quantity, expiryDate)
        } ?: return
        notifications.notifyStockState(updated)
    }

    private sealed class PersistInventoryResult {
        data class Saved(val item: InventoryItemEntity) : PersistInventoryResult()
        data class BarcodeTaken(val barcode: String) : PersistInventoryResult()
        data object Missing : PersistInventoryResult()
    }

    private suspend fun persistInventory(item: InventoryItemEntity): PersistInventoryResult {
        val barcode = item.barcode?.trim()?.takeIf { it.isNotBlank() }
        val normalized = item.copy(barcode = barcode, name = item.name.trim())
        if (normalized.id == 0L) {
            val existingByBarcode = barcode?.let { dao.getInventoryByBarcode(it) }
            if (existingByBarcode != null) {
                val metadata = existingByBarcode.copy(
                    name = normalized.name.ifBlank { existingByBarcode.name },
                    barcode = barcode,
                    unit = normalized.unit,
                    minQuantity = normalized.minQuantity,
                    autoAddToShopping = normalized.autoAddToShopping,
                    updatedAt = System.currentTimeMillis()
                )
                dao.upsertInventory(metadata)
                rewriteBatchUnits(existingByBarcode.id, normalized.unit)
                if (normalized.quantity > 0.0) {
                    dao.upsertBatch(
                        StockBatchEntity(
                            inventoryItemId = existingByBarcode.id,
                            quantity = normalized.quantity,
                            unit = normalized.unit,
                            expiryDate = normalized.expiryDate?.takeIf { it.isNotBlank() }
                        )
                    )
                    recordActivity(
                        existingByBarcode.id, metadata.name, "PURCHASE",
                        normalized.quantity, normalized.unit, "ثبت نوبت خرید جدید"
                    )
                }
                val total = dao.getBatchesForItem(existingByBarcode.id).sumOf { it.quantity }
                val refreshed = metadata.copy(quantity = total, expiryDate = null)
                dao.upsertInventory(refreshed)
                syncAutoShopping(refreshed)
                return PersistInventoryResult.Saved(refreshed)
            }

            val cleanItem = normalized.copy(expiryDate = null, updatedAt = System.currentTimeMillis())
            val id = dao.upsertInventory(cleanItem)
            if (normalized.quantity > 0.0) {
                dao.upsertBatch(
                    StockBatchEntity(
                        inventoryItemId = id,
                        quantity = normalized.quantity,
                        unit = normalized.unit,
                        expiryDate = normalized.expiryDate?.takeIf { it.isNotBlank() }
                    )
                )
                recordActivity(id, normalized.name, "PURCHASE", normalized.quantity, normalized.unit, "موجودی اولیه")
            }
            val created = dao.getInventoryById(id) ?: cleanItem.copy(id = id)
            syncAutoShopping(created)
            return PersistInventoryResult.Saved(created)
        }

        val existing = dao.getInventoryById(normalized.id) ?: return PersistInventoryResult.Missing
        if (barcode != null) {
            val owner = dao.getInventoryByBarcode(barcode)
            if (owner != null && owner.id != existing.id) {
                return PersistInventoryResult.BarcodeTaken(barcode)
            }
        }

        val quantityDelta = normalized.quantity - existing.quantity
        val metadata = normalized.copy(
            expiryDate = null,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertInventory(metadata)
        rewriteBatchUnits(normalized.id, normalized.unit)
        synchronizeBatchTotal(normalized.id, normalized.quantity, normalized.unit)
        if (kotlin.math.abs(quantityDelta) >= 0.000001) {
            recordActivity(
                normalized.id, normalized.name, "ADJUSTMENT", quantityDelta, normalized.unit,
                "اصلاح دستی مقدار موجودی"
            )
        }

        val total = dao.getBatchesForItem(normalized.id).sumOf { it.quantity }
        val refreshed = metadata.copy(quantity = total)
        dao.upsertInventory(refreshed)
        syncAutoShopping(refreshed)
        return PersistInventoryResult.Saved(refreshed)
    }

    private suspend fun applyPurchaseBatch(
        itemId: Long,
        quantity: Double,
        expiryDate: String?
    ): InventoryItemEntity? {
        val item = dao.getInventoryById(itemId) ?: return null
        val amount = quantity.coerceAtLeast(0.0)
        if (amount <= 0.0) return null

        dao.upsertBatch(
            StockBatchEntity(
                inventoryItemId = itemId,
                quantity = amount,
                unit = item.unit,
                expiryDate = expiryDate?.trim()?.takeIf { it.isNotBlank() }
            )
        )
        val total = dao.getBatchesForItem(itemId).sumOf { it.quantity }
        val refreshed = item.copy(quantity = total, updatedAt = System.currentTimeMillis())
        dao.upsertInventory(refreshed)
        recordActivity(itemId, item.name, "PURCHASE", amount, item.unit, "ثبت نوبت خرید جدید")
        syncAutoShopping(refreshed)
        return refreshed
    }

    suspend fun updateBatchExpiry(batchId: Long, expiryDate: String?): Boolean {
        val clean = expiryDate?.trim()?.takeIf { it.isNotBlank() }
        if (clean != null && runCatching { java.time.LocalDate.parse(clean) }.isFailure) return false
        return database.withTransaction {
            val batch = dao.getBatchById(batchId) ?: return@withTransaction false
            dao.updateBatch(batch.copy(expiryDate = clean))
            true
        }
    }

    suspend fun adjustQuantity(id: Long, delta: Double) {
        val updated = database.withTransaction {
            val item = dao.getInventoryById(id) ?: return@withTransaction null
            val previousQuantity = dao.getBatchesForItem(id).sumOf { it.quantity }
            if (delta > 0.0) {
                dao.upsertBatch(
                    StockBatchEntity(
                        inventoryItemId = id,
                        quantity = delta,
                        unit = item.unit,
                        expiryDate = null
                    )
                )
            } else if (delta < 0.0) {
                consumeOldestBatches(id, -delta)
            }

            val total = dao.getBatchesForItem(id).sumOf { it.quantity }
            val refreshed = item.copy(quantity = total, updatedAt = System.currentTimeMillis())
            val actualDelta = total - previousQuantity
            if (kotlin.math.abs(actualDelta) >= 0.000001) {
                val action = if (actualDelta < 0.0) "CONSUMPTION" else "ADJUSTMENT"
                val note = if (actualDelta < 0.0) "مصرف / کاهش موجودی" else "افزایش دستی موجودی"
                recordActivity(id, item.name, action, actualDelta, item.unit, note)
            }
            dao.upsertInventory(refreshed)
            syncAutoShopping(refreshed)
            refreshed
        } ?: return
        notifications.notifyStockState(updated)
    }

    suspend fun deleteInventory(item: InventoryItemEntity) {
        database.withTransaction {
            recordActivity(
                item.id, item.name, "ITEM_DELETED", -item.quantity, item.unit,
                "کالا از انبار حذف شد؛ این سابقه فقط برای گزارش باقی می‌ماند"
            )
            dao.deleteShoppingBySource(item.id)
            dao.deleteBatchesForItem(item.id)
            dao.deleteInventory(item.id)
        }
    }

    suspend fun addManualShopping(name: String, quantity: Double, unit: String) {
        if (name.isBlank()) return
        dao.upsertShopping(
            ShoppingItemEntity(
                name = name.trim(),
                quantity = quantity.coerceAtLeast(0.1),
                unit = unit.ifBlank { "عدد" }
            )
        )
    }

    suspend fun updateShoppingQuantity(id: Long, quantity: Double) {
        dao.updateShoppingQuantity(id, quantity.coerceAtLeast(0.1))
    }

    suspend fun completeShopping(id: Long, purchasedQuantity: Double, expiryDate: String?): Boolean {
        val updated = try {
            database.withTransaction {
                val shoppingItem = dao.getShoppingById(id) ?: return@withTransaction null
                val amount = purchasedQuantity.coerceAtLeast(0.0)
                if (amount <= 0.0) return@withTransaction null

                val itemId = shoppingItem.sourceInventoryId
                    ?: receiveUnlinkedPurchase(shoppingItem, amount, expiryDate)
                    ?: return@withTransaction null

                if (shoppingItem.sourceInventoryId != null) {
                    applyPurchaseBatch(itemId, amount, expiryDate)
                        ?: return@withTransaction null
                }

                dao.deleteShopping(id)
                val refreshed = dao.getInventoryById(itemId)
                    ?: throw IncompleteShoppingPurchase()
                // A purchase that leaves the item at or under its minimum must put the row back.
                syncAutoShopping(refreshed)
                refreshed
            }
        } catch (_: IncompleteShoppingPurchase) {
            return false
        } ?: return false
        notifications.notifyStockState(updated)
        return true
    }

    private class IncompleteShoppingPurchase : RuntimeException()

    private suspend fun receiveUnlinkedPurchase(
        shoppingItem: ShoppingItemEntity,
        purchasedQuantity: Double,
        expiryDate: String?
    ): Long? {
        val amount = purchasedQuantity.coerceAtLeast(0.0)
        if (amount <= 0.0) return null
        val match = dao.getAllInventoryOnce().firstOrNull {
            it.name.equals(shoppingItem.name.trim(), ignoreCase = true)
        }
        if (match != null) {
            applyPurchaseBatch(match.id, amount, expiryDate) ?: return null
            return match.id
        }
        val created = InventoryItemEntity(
            name = shoppingItem.name.trim(),
            quantity = amount,
            unit = shoppingItem.unit.ifBlank { "عدد" },
            minQuantity = 1.0,
            autoAddToShopping = true,
            expiryDate = expiryDate
        )
        return when (val outcome = persistInventory(created)) {
            is PersistInventoryResult.Saved -> outcome.item.id
            else -> throw IncompleteShoppingPurchase()
        }
    }

    suspend fun removeShopping(id: Long) {
        dao.deleteShopping(id)
    }

    private suspend fun synchronizeBatchTotal(itemId: Long, targetQuantity: Double, unit: String) {
        val current = dao.getBatchesForItem(itemId).sumOf { it.quantity }
        val difference = targetQuantity - current
        if (difference > 0.0) {
            dao.upsertBatch(
                StockBatchEntity(
                    inventoryItemId = itemId,
                    quantity = difference,
                    unit = unit,
                    expiryDate = null
                )
            )
        } else if (difference < 0.0) {
            consumeOldestBatches(itemId, -difference)
        }
    }

    /** Consume earliest-expiring lots first (FEFO); lots without expiry are consumed last. */
    private suspend fun consumeOldestBatches(itemId: Long, requestedAmount: Double) {
        var remaining = requestedAmount.coerceAtLeast(0.0)
        for (batch in dao.getBatchesForItem(itemId)) {
            if (remaining <= 0.0) break
            if (batch.quantity <= remaining) {
                remaining -= batch.quantity
                dao.deleteBatch(batch.id)
            } else {
                dao.updateBatch(batch.copy(quantity = batch.quantity - remaining))
                remaining = 0.0
            }
        }
    }

    private suspend fun syncAutoShopping(item: InventoryItemEntity) {
        if (item.autoAddToShopping && item.quantity <= item.minQuantity) {
            ensureAutoShoppingEntry(item)
        } else {
            dao.deleteShoppingBySource(item.id)
        }
    }

    private suspend fun ensureAutoShoppingEntry(item: InventoryItemEntity) {
        val existing = dao.getShoppingBySource(item.id)
        if (existing == null) {
            dao.upsertShopping(
                ShoppingItemEntity(
                    name = item.name,
                    quantity = 1.0,
                    unit = item.unit,
                    sourceInventoryId = item.id
                )
            )
        } else if (existing.name != item.name || existing.unit != item.unit) {
            dao.upsertShopping(existing.copy(name = item.name, unit = item.unit))
        }
    }

    private suspend fun rewriteBatchUnits(itemId: Long, unit: String) {
        dao.getBatchesForItem(itemId).forEach { batch ->
            if (batch.unit != unit) dao.updateBatch(batch.copy(unit = unit))
        }
    }

    suspend fun lookupProduct(barcode: String): ProductLookupResult {
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("https://world.openfoodfacts.org/api/v2/product/$barcode.json")
                    .header("User-Agent", "HomeStockAndroid/1.0 (personal home inventory)")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext ProductLookupResult(
                            barcode = barcode,
                            message = "جست‌وجوی محصول انجام نشد. نام کالا را دستی وارد کن."
                        )
                    }

                    val body = response.body?.string().orEmpty()
                    val root = JSONObject(body)
                    if (root.optInt("status", 0) != 1) {
                        return@withContext ProductLookupResult(
                            barcode = barcode,
                            message = "این بارکد در بانک اطلاعاتی پیدا نشد؛ می‌توانی کالا را دستی ثبت کنی."
                        )
                    }

                    val product = root.optJSONObject("product")
                    val name = product?.optString("product_name")?.trim().orEmpty()
                    val quantity = product?.optString("quantity")?.trim().orEmpty()

                    if (name.isBlank()) {
                        ProductLookupResult(
                            barcode = barcode,
                            productQuantity = quantity,
                            message = "بارکد پیدا شد، اما نام محصول موجود نبود."
                        )
                    } else {
                        ProductLookupResult(
                            barcode = barcode,
                            name = name,
                            productQuantity = quantity,
                            found = true,
                            message = "محصول پیدا شد."
                        )
                    }
                }
            } catch (_: IOException) {
                ProductLookupResult(
                    barcode = barcode,
                    message = "اتصال اینترنت در دسترس نیست؛ اطلاعات را دستی وارد کن."
                )
            } catch (_: Exception) {
                ProductLookupResult(
                    barcode = barcode,
                    message = "خطا در خواندن مشخصات محصول؛ اطلاعات را دستی وارد کن."
                )
            }
        }
    }
}
