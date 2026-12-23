package com.homestock.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.homestock.app.data.HomeStockRepository
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.InventorySaveResult
import com.homestock.app.data.ProductLookupResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeStockViewModel(
    private val repository: HomeStockRepository
) : ViewModel() {
    private val loadGeneration = MutableStateFlow(0)

    private val _inventoryReady = MutableStateFlow(false)
    val inventoryReady: StateFlow<Boolean> = _inventoryReady.asStateFlow()

    private val _shoppingReady = MutableStateFlow(false)
    val shoppingReady: StateFlow<Boolean> = _shoppingReady.asStateFlow()

    private val _logsReady = MutableStateFlow(false)
    val logsReady: StateFlow<Boolean> = _logsReady.asStateFlow()

    private val _batchesReady = MutableStateFlow(false)
    val batchesReady: StateFlow<Boolean> = _batchesReady.asStateFlow()

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError.asStateFlow()

    val inventory = loadGeneration.flatMapLatest {
        repository.observeInventory()
            .onEach {
                _inventoryReady.value = true
                if (_loadError.value != null && _shoppingReady.value && _logsReady.value) {
                    _loadError.value = null
                }
            }
            .catch {
                _inventoryReady.value = true
                _loadError.value = "خواندن انبار انجام نشد. دوباره تلاش کن."
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val shopping = loadGeneration.flatMapLatest {
        repository.observeShopping()
            .onEach { _shoppingReady.value = true }
            .catch {
                _shoppingReady.value = true
                _loadError.value = "خواندن لیست خرید انجام نشد. دوباره تلاش کن."
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activityLogs = loadGeneration.flatMapLatest {
        repository.observeActivityLogs()
            .onEach { _logsReady.value = true }
            .catch {
                _logsReady.value = true
                _loadError.value = "خواندن گزارش انجام نشد. دوباره تلاش کن."
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val batches = loadGeneration.flatMapLatest {
        repository.observeBatches()
            .onEach { _batchesReady.value = true }
            .catch {
                _batchesReady.value = true
                _loadError.value = "خواندن نوبت‌های خرید انجام نشد. دوباره تلاش کن."
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _lookupResult = MutableStateFlow<ProductLookupResult?>(null)
    val lookupResult: StateFlow<ProductLookupResult?> = _lookupResult.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    private val _shoppingMessage = MutableStateFlow<String?>(null)
    val shoppingMessage: StateFlow<String?> = _shoppingMessage.asStateFlow()

    fun retryLoad() {
        _loadError.value = null
        _inventoryReady.value = false
        _shoppingReady.value = false
        _logsReady.value = false
        _batchesReady.value = false
        loadGeneration.value = loadGeneration.value + 1
    }

    fun refreshStockNotifications() {
        viewModelScope.launch { repository.refreshStockNotifications() }
    }

    fun saveInventory(item: InventoryItemEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            when (repository.saveInventory(item)) {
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

    fun completeShopping(
        id: Long,
        purchasedQuantity: Double,
        expiryDate: String?,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (repository.completeShopping(id, purchasedQuantity, expiryDate)) {
                _shoppingMessage.value = null
                onSaved()
            } else {
                _shoppingMessage.value = "ثبت خرید انجام نشد. ردیف خرید سر جایش ماند."
            }
        }
    }

    fun clearShoppingMessage() {
        _shoppingMessage.value = null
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
