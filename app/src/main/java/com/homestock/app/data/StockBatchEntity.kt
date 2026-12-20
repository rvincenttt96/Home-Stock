
package com.homestock.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One purchase/stock lot. Each lot keeps its own expiry date.
 * expiryDate uses ISO format yyyy-MM-dd; null means no expiry date was entered.
 */
@Entity(
    tableName = "stock_batches",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["inventoryItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["inventoryItemId"])]
)
data class StockBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inventoryItemId: Long,
    val quantity: Double,
    val unit: String,
    val expiryDate: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
