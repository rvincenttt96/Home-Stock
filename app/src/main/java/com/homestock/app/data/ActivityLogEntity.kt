
package com.homestock.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Append-only inventory activity history.
 * actionType values: PURCHASE, CONSUMPTION, ADJUSTMENT, ITEM_DELETED.
 * quantityDelta is positive for stock-in and negative for stock-out.
 */
@Entity(
    tableName = "activity_logs",
    indices = [Index(value = ["createdAt"])]
)
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inventoryItemId: Long? = null,
    val itemName: String,
    val actionType: String,
    val quantityDelta: Double,
    val unit: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
