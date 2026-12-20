
package com.homestock.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homestock.app.data.HomeStockRepository
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.InventorySaveResult
import com.homestock.app.data.ProductLookupResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeStockViewModel(
    private val repository: HomeStockRepository
) : ViewModel() {
    val inventory = repository.observeInventory().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val shopping = repository.observeShopping().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val activityLogs = repository.observeActivityLogs().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val batches = repository.observeBatches().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    private val _lookupResult = MutableStateFlow<ProductLookupResult?>(null)
    val lookupResult: StateFlow<ProductLookupResult?> = _lookupResult.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    fun refreshStockNotifications() {
        viewModelScope.launch { repository.refreshStockNotifications() }
    }

    fun saveInventory(item: InventoryItemEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = repository.saveInventory(item)) {
                InventorySaveResult.Saved -> {
                    _saveMessage.value = null
                    onSaved()
                }
                is InventorySaveResult.BarcodeTaken -> {
                    _saveMessage.value = "این بارکد برای کالای دیگری ثبت شده است."
                }
                InventorySaveResult.MissingItem -> {
                    _saveMessage.value = "این کالا دیگر در انبار نیست."
                }
            }
        }
    }

    fun clearSaveMessage() {
        _saveMessage.value = null
    }

    fun updateBatchExpiry(batchId: Long, expiryDate: String?) {
        viewModelScope.launch { repository.updateBatchExpiry(batchId, expiryDate) }
    }

    fun addPurchaseBatch(itemId: Long, quantity: Double, expiryDate: String?) {
        viewModelScope.launch { repository.addPurchaseBatch(itemId, quantity, expiryDate) }
    }

    fun adjustQuantity(id: Long, delta: Double) {
        viewModelScope.launch { repository.adjustQuantity(id, delta) }
    }

    fun deleteInventory(item: InventoryItemEntity) {
        viewModelScope.launch { repository.deleteInventory(item) }
    }

    fun addManualShopping(name: String, quantity: Double, unit: String) {
        viewModelScope.launch { repository.addManualShopping(name, quantity, unit) }
    }

    fun updateShoppingQuantity(id: Long, quantity: Double) {
        viewModelScope.launch { repository.updateShoppingQuantity(id, quantity) }
    }

    fun completeShopping(id: Long, purchasedQuantity: Double, expiryDate: String?) {
        viewModelScope.launch { repository.completeShopping(id, purchasedQuantity, expiryDate) }
    }

    fun removeShopping(id: Long) {
        viewModelScope.launch { repository.removeShopping(id) }
    }

    fun deleteActivityLog(id: Long) {
        viewModelScope.launch { repository.deleteActivityLog(id) }
    }

    fun deleteActivityLogs(ids: List<Long>) {
        viewModelScope.launch { repository.deleteActivityLogs(ids) }
    }

    fun clearActivityLogs() {
        viewModelScope.launch { repository.clearActivityLogs() }
    }

    fun lookupBarcode(barcode: String) {
        if (barcode.isBlank()) return
        viewModelScope.launch {
            _lookupResult.value = ProductLookupResult(barcode = barcode, loading = true)
            _lookupResult.value = repository.lookupProduct(barcode)
        }
    }

    fun clearLookup() {
        _lookupResult.value = null
    }

    class Factory(
        private val repository: HomeStockRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeStockViewModel::class.java)) {
                return HomeStockViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
