package com.homestock.app.ui

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homestock.app.notifications.ExpiryReminderScheduler

private enum class HomeTab { HOME, INVENTORY, SHOPPING, REPORTS }

private const val UI_PREFS = "home_stock_ui"
private const val KEY_DARK_THEME = "dark_theme"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeStockApp(
    viewModel: HomeStockViewModel,
    onScanBarcode: ((String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE)
    var darkTheme by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_DARK_THEME, false)) }

    HomeStockTheme(darkTheme = darkTheme) {
        HomeStockShell(
            viewModel = viewModel,
            onScanBarcode = onScanBarcode,
            darkTheme = darkTheme,
            onToggleTheme = {
                darkTheme = !darkTheme
                prefs.edit().putBoolean(KEY_DARK_THEME, darkTheme).apply()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeStockShell(
    viewModel: HomeStockViewModel,
    onScanBarcode: ((String) -> Unit) -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val shopping by viewModel.shopping.collectAsStateWithLifecycle()
    val activityLogs by viewModel.activityLogs.collectAsStateWithLifecycle()
    val batches by viewModel.batches.collectAsStateWithLifecycle()
    val lookupResult by viewModel.lookupResult.collectAsStateWithLifecycle()
    val saveMessage by viewModel.saveMessage.collectAsStateWithLifecycle()
    val shoppingMessage by viewModel.shoppingMessage.collectAsStateWithLifecycle()
    val inventoryReady by viewModel.inventoryReady.collectAsStateWithLifecycle()
    val shoppingReady by viewModel.shoppingReady.collectAsStateWithLifecycle()
    val logsReady by viewModel.logsReady.collectAsStateWithLifecycle()
    val batchesReady by viewModel.batchesReady.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()
    val palette = LocalHomeStockPalette.current

    var selectedTabName by rememberSaveable { mutableStateOf(HomeTab.HOME.name) }
    val selectedTab = HomeTab.valueOf(selectedTabName)
    var showInventoryDialog by rememberSaveable { mutableStateOf(false) }
    var editingItemId by rememberSaveable { mutableStateOf(0L) }
    var pendingBarcode by rememberSaveable { mutableStateOf("") }
    var showShoppingDialog by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteItemId by rememberSaveable { mutableStateOf(0L) }
    var pendingShoppingDeleteId by rememberSaveable { mutableStateOf(0L) }
    var batchTargetItemId by rememberSaveable { mutableStateOf(0L) }
    var completingShoppingId by rememberSaveable { mutableStateOf(0L) }
    var expiryBatchId by rememberSaveable { mutableStateOf(0L) }
    var expandedItemId by rememberSaveable { mutableStateOf(0L) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    var notificationTime by rememberSaveable {
        mutableStateOf(ExpiryReminderScheduler.getSelectedTimeLabel(context))
    }

    val editingItem = inventory.firstOrNull { it.id == editingItemId }
    val deleteItem = inventory.firstOrNull { it.id == pendingDeleteItemId }
    val batchTarget = inventory.firstOrNull { it.id == batchTargetItemId }
    val completingShopping = shopping.firstOrNull { it.id == completingShoppingId }
    val expiryBatch = batches.firstOrNull { it.id == expiryBatchId }
    val shoppingDelete = shopping.firstOrNull { it.id == pendingShoppingDeleteId }

    fun startScanForNewItem() {
        onScanBarcode { code ->
            pendingBarcode = code
            editingItemId = 0L
            showInventoryDialog = true
            viewModel.lookupBarcode(code)
        }
    }

    fun openNewItemDialog() {
        pendingBarcode = ""
        editingItemId = 0L
        showInventoryDialog = true
        viewModel.clearLookup()
        viewModel.clearSaveMessage()
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = palette.paper,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (selectedTab) {
                                HomeTab.HOME -> "خانه"
                                HomeTab.INVENTORY -> "انبار"
                                HomeTab.SHOPPING -> "خرید"
                                HomeTab.REPORTS -> "گزارش"
                            },
                            color = palette.ink
                        )
                    },
                    actions = {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "تنظیمات اعلان و تم",
                                tint = palette.ink
                            )
                        }
                        if (selectedTab == HomeTab.INVENTORY || selectedTab == HomeTab.HOME) {
                            IconButton(onClick = { startScanForNewItem() }) {
                                Icon(
                                    Icons.Default.QrCodeScanner,
                                    contentDescription = "اسکن بارکد",
                                    tint = palette.ink
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = palette.paper,
                        titleContentColor = palette.ink,
                        actionIconContentColor = palette.ink
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = palette.surface, contentColor = palette.ink) {
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.HOME,
                        onClick = { selectedTabName = HomeTab.HOME.name },
                        icon = { Icon(Icons.Default.Home, contentDescription = "خانه") },
                        label = { Text("خانه") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.INVENTORY,
                        onClick = { selectedTabName = HomeTab.INVENTORY.name },
                        icon = { Icon(Icons.Default.Inventory2, contentDescription = "انبار") },
                        label = { Text("انبار") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.SHOPPING,
                        onClick = { selectedTabName = HomeTab.SHOPPING.name },
                        icon = {
                            Box {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "خرید")
                                if (shopping.isNotEmpty()) {
                                    Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                                        Text(shopping.size.toString())
                                    }
                                }
                            }
                        },
                        label = { Text("خرید") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.REPORTS,
                        onClick = { selectedTabName = HomeTab.REPORTS.name },
                        icon = { Icon(Icons.Default.History, contentDescription = "گزارش") },
                        label = { Text("گزارش") },
                        colors = navColors()
                    )
                }
            },
            floatingActionButton = {
                when (selectedTab) {
                    HomeTab.INVENTORY -> ExtendedFloatingActionButton(
                        onClick = { openNewItemDialog() },
                        containerColor = palette.stock,
                        contentColor = palette.onStock,
                        text = { Text("ثبت کالا") },
                        icon = { Icon(Icons.Default.Inventory2, contentDescription = null) }
                    )
                    HomeTab.SHOPPING -> ExtendedFloatingActionButton(
                        onClick = { showShoppingDialog = true },
                        containerColor = palette.stock,
                        contentColor = palette.onStock,
                        text = { Text("افزودن به خرید") },
                        icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) }
                    )
                    else -> {}
                }
            }
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            when (selectedTab) {
                HomeTab.HOME -> androidx.compose.foundation.layout.Box(contentModifier) {
                    HomeDashboard(
                        inventory = inventory,
                        batches = batches,
                        shoppingCount = shopping.size,
                        loading = !inventoryReady || !shoppingReady || !batchesReady,
                        error = loadError,
                        onRetry = viewModel::retryLoad,
                        onAdjust = viewModel::adjustQuantity,
                        onOpenInventory = { selectedTabName = HomeTab.INVENTORY.name },
                        onAddItem = { openNewItemDialog() }
                    )
                }
                HomeTab.INVENTORY -> androidx.compose.foundation.layout.Box(contentModifier) {
                    InventoryScreen(
                        inventory = inventory,
                        batches = batches,
                        loading = !inventoryReady || !batchesReady,
                        error = loadError,
                        expandedItemId = expandedItemId,
                        onExpandedChange = { expandedItemId = it },
                        onRetry = viewModel::retryLoad,
                        onAdjust = viewModel::adjustQuantity,
                        onEdit = {
                            editingItemId = it.id
                            pendingBarcode = ""
                            showInventoryDialog = true
                            viewModel.clearSaveMessage()
                        },
                        onDelete = { pendingDeleteItemId = it.id },
                        onAddBatch = { batchTargetItemId = it.id },
                        onCorrectExpiry = { expiryBatchId = it.id },
                        onAddItem = { openNewItemDialog() }
                    )
                }
                HomeTab.SHOPPING -> androidx.compose.foundation.layout.Box(contentModifier) {
                    ShoppingScreen(
                        shopping = shopping,
                        loading = !shoppingReady,
                        error = loadError,
                        onRetry = viewModel::retryLoad,
                        onComplete = { item ->
                            completingShoppingId = item.id
                        },
                        onDelete = { pendingShoppingDeleteId = it.id },
                        onQuantityChange = viewModel::updateShoppingQuantity,
                        onAddManual = { showShoppingDialog = true }
                    )
                }
                HomeTab.REPORTS -> androidx.compose.foundation.layout.Box(contentModifier) {
                    ReportsScreen(
                        logs = activityLogs,
                        loading = !logsReady,
                        error = loadError,
                        onRetry = viewModel::retryLoad,
                        onDeleteOne = viewModel::deleteActivityLog,
                        onDeleteMany = viewModel::deleteActivityLogs,
                        onDeleteAll = viewModel::clearActivityLogs,
                        onOpenInventory = { selectedTabName = HomeTab.INVENTORY.name }
                    )
                }
            }
        }

        if (showSettings) {
            SettingsDialog(
                notificationTime = notificationTime,
                darkTheme = darkTheme,
                onPickTime = {
                    val (hour, minute) = ExpiryReminderScheduler.getSelectedTime(context)
                    TimePickerDialog(
                        context,
                        { _, selectedHour, selectedMinute ->
                            ExpiryReminderScheduler.updateSelectedTime(
                                context,
                                selectedHour,
                                selectedMinute
                            )
                            notificationTime = ExpiryReminderScheduler.getSelectedTimeLabel(context)
                        },
                        hour,
                        minute,
                        true
                    ).show()
                },
                onToggleTheme = onToggleTheme,
                onDismiss = { showSettings = false }
            )
        }

        if (showInventoryDialog) {
            if (editingItemId != 0L && !inventoryReady) {
                WaitDialog(
                    title = "ویرایش کالا",
                    body = "در حال خواندن مشخصات کالا. بعد از آماده شدن، فرم ویرایش باز می‌شود.",
                    onDismiss = {
                        showInventoryDialog = false
                        editingItemId = 0L
                    }
                )
            } else if (editingItemId != 0L && editingItem == null) {
                LaunchedEffect(editingItemId, inventoryReady) {
                    showInventoryDialog = false
                    editingItemId = 0L
                }
            } else {
                InventoryDialog(
                    item = if (editingItemId == 0L) null else editingItem,
                    initialBarcode = pendingBarcode,
                    lookupResult = lookupResult,
                    saveMessage = saveMessage,
                    onScanBarcode = onScanBarcode,
                    onLookupBarcode = viewModel::lookupBarcode,
                    onClearLookup = viewModel::clearLookup,
                    onDismiss = {
                        showInventoryDialog = false
                        editingItemId = 0L
                        pendingBarcode = ""
                        viewModel.clearLookup()
                        viewModel.clearSaveMessage()
                    },
                    onSave = { item ->
                        viewModel.saveInventory(item) {
                            showInventoryDialog = false
                            editingItemId = 0L
                            pendingBarcode = ""
                            viewModel.clearLookup()
                        }
                    },
                    onDelete = { item ->
                        pendingDeleteItemId = item.id
                    }
                )
            }
        }

        if (pendingDeleteItemId != 0L && deleteItem != null) {
            ConfirmDialog(
                title = "حذف کالا",
                body = "«${deleteItem.name}» از انبار حذف شود؟ موجودی و نوبت‌های خرید این کالا پاک می‌شوند.",
                confirmLabel = "حذف کالا",
                onConfirm = {
                    viewModel.deleteInventory(deleteItem)
                    pendingDeleteItemId = 0L
                    if (editingItemId == deleteItem.id) {
                        showInventoryDialog = false
                        editingItemId = 0L
                    }
                    if (expandedItemId == deleteItem.id) expandedItemId = 0L
                },
                onDismiss = { pendingDeleteItemId = 0L }
            )
        }

        if (pendingShoppingDeleteId != 0L && shoppingDelete != null) {
            ConfirmDialog(
                title = "حذف از خرید",
                body = "«${shoppingDelete.name}» از لیست خرید حذف شود؟ موجودی انبار تغییر نمی‌کند.",
                confirmLabel = "حذف از خرید",
                onConfirm = {
                    viewModel.removeShopping(shoppingDelete.id)
                    pendingShoppingDeleteId = 0L
                },
                onDismiss = { pendingShoppingDeleteId = 0L }
            )
        }

        if (batchTargetItemId != 0L && batchTarget != null) {
            PurchaseBatchDialog(
                title = "ثبت خرید ${batchTarget.name}",
                initialQuantity = "1",
                onDismiss = { batchTargetItemId = 0L },
                onSave = { quantity, expiryDate ->
                    viewModel.addPurchaseBatch(batchTarget.id, quantity, expiryDate)
                    batchTargetItemId = 0L
                }
            )
        }

        LaunchedEffect(completingShoppingId, shoppingReady, completingShopping?.id) {
            if (completingShoppingId != 0L && shoppingReady && completingShopping == null) {
                completingShoppingId = 0L
            }
        }

        if (completingShoppingId != 0L && completingShopping != null) {
            PurchaseBatchDialog(
                title = "ثبت خرید ${completingShopping.name}",
                initialQuantity = formatQuantity(completingShopping.quantity),
                errorMessage = shoppingMessage,
                onDismiss = {
                    completingShoppingId = 0L
                    viewModel.clearShoppingMessage()
                },
                onSave = { quantity, expiryDate ->
                    viewModel.completeShopping(completingShopping.id, quantity, expiryDate) {
                        completingShoppingId = 0L
                    }
                }
            )
        }

        if (expiryBatchId != 0L && expiryBatch != null) {
            BatchExpiryDialog(
                currentExpiry = expiryBatch.expiryDate,
                onDismiss = { expiryBatchId = 0L },
                onSave = { expiry ->
                    viewModel.updateBatchExpiry(expiryBatch.id, expiry)
                    expiryBatchId = 0L
                }
            )
        }

        if (showShoppingDialog) {
            ManualShoppingDialog(
                onDismiss = { showShoppingDialog = false },
                onSave = { name, quantity, unit ->
                    viewModel.addManualShopping(name, quantity, unit)
                    showShoppingDialog = false
                }
            )
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = LocalHomeStockPalette.current.stock,
    selectedTextColor = LocalHomeStockPalette.current.stock,
    indicatorColor = LocalHomeStockPalette.current.selectedNav,
    unselectedIconColor = LocalHomeStockPalette.current.secondaryText,
    unselectedTextColor = LocalHomeStockPalette.current.secondaryText
)
