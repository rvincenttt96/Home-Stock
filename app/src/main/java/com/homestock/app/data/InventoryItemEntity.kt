package com.homestock.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory_items",
    indices = [Index(value = ["barcode"], unique = true)]
)
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val quantity: Double = 0.0,
    val unit: String = "عدد",
    val minQuantity: Double = 1.0,
    val autoAddToShopping: Boolean = true,
    val expiryDate: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
