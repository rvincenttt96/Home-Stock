package com.homestock.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import android.app.TimePickerDialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homestock.app.data.ActivityLogEntity
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.ProductLookupResult
import com.homestock.app.data.ShoppingItemEntity
import com.homestock.app.notifications.ExpiryReminderScheduler
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import java.time.LocalDate

private enum class HomeTab { HOME, INVENTORY, SHOPPING, REPORTS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeStockApp(
    viewModel: HomeStockViewModel,
    onScanBarcode: ((String) -> Unit) -> Unit
) {
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val shopping by viewModel.shopping.collectAsStateWithLifecycle()
    val activityLogs by viewModel.activityLogs.collectAsStateWithLifecycle()
    val lookupResult by viewModel.lookupResult.collectAsStateWithLifecycle()
    val saveMessage by viewModel.saveMessage.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.HOME) }
    var showInventoryDialog by rememberSaveable { mutableStateOf(false) }
    var showShoppingDialog by rememberSaveable { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var batchTargetItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var completingShopping by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var showNotificationSettings by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    var notificationTime by rememberSaveable {
        mutableStateOf(ExpiryReminderScheduler.getSelectedTimeLabel(context))
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "HOME STOCK",
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.8.sp,
                                fontSize = 19.sp
                            )
                            Text(
                                "مدیریت هوشمند انبار خانه",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showNotificationSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "تنظیمات اعلان‌ها")
                        }
                        if (selectedTab == HomeTab.INVENTORY) {
                            IconButton(
                                onClick = {
                                    editingItem = null
                                    showInventoryDialog = true
                                }
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "اسکن بارکد")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF111715),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.HOME,
                        onClick = { selectedTab = HomeTab.HOME },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("خانه") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.INVENTORY,
                        onClick = { selectedTab = HomeTab.INVENTORY },
                        icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                        label = { Text("انبار") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.SHOPPING,
                        onClick = { selectedTab = HomeTab.SHOPPING },
                        icon = {
                            Box {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                                if (shopping.isNotEmpty()) {
                                    Badge(
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Text(shopping.size.toString())
                                    }
                                }
                            }
                        },
                        label = { Text("لیست خرید") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == HomeTab.REPORTS,
                        onClick = { selectedTab = HomeTab.REPORTS },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("گزارش") }
                    )
                }
            },
            floatingActionButton = {
                when (selectedTab) {
                    HomeTab.INVENTORY -> ExtendedFloatingActionButton(
                        onClick = {
                            editingItem = null
                            showInventoryDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("افزودن کالا", fontWeight = FontWeight.Bold) }
                    )
                    HomeTab.SHOPPING -> ExtendedFloatingActionButton(
                        onClick = { showShoppingDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("افزودن به خرید", fontWeight = FontWeight.Bold) }
                    )
                    else -> {}
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 12 })
                        .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 16 })
                },
                label = "main-tab-transition"
            ) { tab ->
                when (tab) {
                    HomeTab.HOME -> HomeDashboard(
                        inventory = inventory,
                        shoppingCount = shopping.size,
                        onOpenInventory = { selectedTab = HomeTab.INVENTORY },
                        onOpenShopping = { selectedTab = HomeTab.SHOPPING }
                    )
                    HomeTab.INVENTORY -> InventoryScreen(
                        inventory = inventory,
                        onAdjust = viewModel::adjustQuantity,
                        onEdit = {
                            editingItem = it
                            showInventoryDialog = true
                        },
                        onDelete = viewModel::deleteInventory,
                        onAddBatch = { batchTargetItem = it }
                    )
                    HomeTab.SHOPPING -> ShoppingScreen(
                        shopping = shopping,
                        onComplete = { boughtItem ->
                            if (boughtItem.sourceInventoryId != null) {
                                completingShopping = boughtItem
                            } else {
                                viewModel.removeShopping(boughtItem.id)
                            }
                        },
                        onDelete = viewModel::removeShopping
                    )
                    HomeTab.REPORTS -> ReportsScreen(
                        logs = activityLogs,
                        onDeleteOne = viewModel::deleteActivityLog,
                        onDeleteMany = viewModel::deleteActivityLogs,
                        onDeleteAll = viewModel::clearActivityLogs
                    )
                }
            }
        }

        if (showNotificationSettings) {
            AlertDialog(
                onDismissRequest = { showNotificationSettings = false },
                containerColor = Color(0xFF17201B),
                title = { Text("تنظیمات اعلان‌ها", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "یادآوری تاریخ انقضا",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("۷، ۳ و ۱ روز قبل از انقضا و همچنین روز انقضا")
                        Text(
                            "ساعت ارسال اعلان‌ها",
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF24332C),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    notificationTime,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFBDF4D2)
                                )
                                Button(
                                    onClick = {
                                        val (hour, minute) =
                                            ExpiryReminderScheduler.getSelectedTime(context)
                                        TimePickerDialog(
                                            context,
                                            { _, selectedHour, selectedMinute ->
                                                ExpiryReminderScheduler.updateSelectedTime(
                                                    context,
                                                    selectedHour,
                                                    selectedMinute
                                                )
                                                notificationTime =
                                                    ExpiryReminderScheduler.getSelectedTimeLabel(context)
                                            },
                                            hour,
                                            minute,
                                            true
                                        ).show()
                                    }
                                ) {
                                    Text("انتخاب ساعت")
                                }
                            }
                        }
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        Text(
                            "هشدار کمبود و اتمام موجودی بلافاصله پس از تغییر موجودی ارسال می‌شود و از این ساعت مستقل است.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showNotificationSettings = false }) {
                        Text("بستن")
                    }
                }
            )
        }

        if (showInventoryDialog) {
            InventoryDialog(
                item = editingItem,
                lookupResult = lookupResult,
                onScanBarcode = onScanBarcode,
                onLookupBarcode = viewModel::lookupBarcode,
                onClearLookup = viewModel::clearLookup,
                onDismiss = {
                    showInventoryDialog = false
                    editingItem = null
                    viewModel.clearLookup()
                    viewModel.clearSaveMessage()
                },
                saveMessage = saveMessage,
                onSave = {
                    viewModel.saveInventory(it) {
                        showInventoryDialog = false
                        editingItem = null
                        viewModel.clearLookup()
                    }
                },
                onDelete = { item ->
                    viewModel.deleteInventory(item)
                    showInventoryDialog = false
                    editingItem = null
                }
            )
        }

        if (batchTargetItem != null) {
            val target = batchTargetItem!!
            PurchaseBatchDialog(
                title = "ثبت نوبت خرید جدید",
                initialQuantity = "1",
                onDismiss = { batchTargetItem = null },
                onSave = { quantity, expiryDate ->
                    viewModel.addPurchaseBatch(target.id, quantity, expiryDate)
                    batchTargetItem = null
                }
            )
        }

        if (completingShopping != null) {
            val boughtItem = completingShopping!!
            PurchaseBatchDialog(
                title = "ثبت خرید ${boughtItem.name}",
                initialQuantity = formatQuantity(boughtItem.quantity),
                onDismiss = { completingShopping = null },
                onSave = { quantity, expiryDate ->
                    viewModel.completeShopping(boughtItem.id, quantity, expiryDate)
                    completingShopping = null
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
private fun HomeDashboard(
    inventory: List<InventoryItemEntity>,
    shoppingCount: Int,
    onOpenInventory: () -> Unit,
    onOpenShopping: () -> Unit
) {
    val lowStock = inventory.filter { it.quantity <= it.minQuantity }
    val totalQuantity = inventory.sumOf { it.quantity }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 18.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "همه‌چیز تحت کنترله.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "وضعیت موجودی خانه در یک نگاه",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    value = inventory.size.toString(),
                    label = "نوع کالا",
                    accent = MaterialTheme.colorScheme.primary
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    value = lowStock.size.toString(),
                    label = "موجودی کم",
                    accent = Color(0xFFFFB45C)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    value = formatQuantity(totalQuantity),
                    label = "مجموع تعداد",
                    accent = Color(0xFF8CB8FF)
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    value = shoppingCount.toString(),
                    label = "در لیست خرید",
                    accent = Color(0xFFD4A85C)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenInventory,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Inventory2, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("مشاهده انبار")
                }
                Button(
                    onClick = onOpenShopping,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25352D),
                        contentColor = Color(0xFFBDF4D2)
                    )
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("لیست خرید")
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = Color(0xFFFFB45C)
                )
                Spacer(Modifier.width(8.dp))
                Text("نیازمند توجه", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    "${lowStock.size} کالا",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
        if (lowStock.isEmpty()) {
            item {
                EmptyState(
                    title = "فعلاً کمبودی نداری",
                    subtitle = "وقتی موجودی کالایی به حداقل برسد، اینجا نمایش داده می‌شود."
                )
            }
        } else {
            items(lowStock.take(5), key = { "low-${it.id}" }) { item ->
                InventoryItemCard(
                    item = item,
                    onClick = onOpenInventory,
                    onAdjust = { delta -> /* تغییر از صفحه انبار انجام می‌شود */ }
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    accent: Color
) {
    Card(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151D19))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = accent
            )
            Text(
                label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun InventoryScreen(
    inventory: List<InventoryItemEntity>,
    onAdjust: (Long, Double) -> Unit,
    onEdit: (InventoryItemEntity) -> Unit,
    onDelete: (InventoryItemEntity) -> Unit,
    onAddBatch: (InventoryItemEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 14.dp,
            bottom = 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("انبار خانه", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "برای اصلاح مشخصات، روی کالا بزن. برای تغییر تعداد از دکمه‌ها استفاده کن.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
        if (inventory.isEmpty()) {
            item {
                EmptyState(
                    title = "انبار هنوز خالیه",
                    subtitle = "اولین کالا را دستی ثبت کن یا بارکد آن را اسکن کن."
                )
            }
        } else {
            items(inventory, key = { it.id }) { item ->
                InventoryItemCard(
                    item = item,
                    onClick = { onEdit(item) },
                    onAdjust = { delta -> onAdjust(item.id, delta) },
                    onDelete = { onDelete(item) },
                    onAddBatch = { onAddBatch(item) }
                )
            }
        }
    }
}

@Composable
private fun InventoryItemCard(
    item: InventoryItemEntity,
    onClick: () -> Unit,
    onAdjust: (Double) -> Unit,
    onDelete: (() -> Unit)? = null,
    onAddBatch: (() -> Unit)? = null
) {
    val isLow = item.quantity <= item.minQuantity
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151D19))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isLow) Color(0xFF3B2B1D) else Color(0xFF1E382B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isLow) Icons.Default.WarningAmber else Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = if (isLow) Color(0xFFFFB45C) else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "حداقل: ${formatQuantity(item.minQuantity)} ${item.unit}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
                if (item.quantity <= 0.0) {
                    Text(
                        "اتمام موجودی",
                        color = Color(0xFFFF7777),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else if (isLow) {
                    Text(
                        "موجودی کم",
                        color = Color(0xFFFFB45C),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(onClick = { onAdjust(-1.0) }) {
                Icon(Icons.Default.Remove, contentDescription = "کاهش موجودی")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = item.quantity,
                    transitionSpec = {
                        (fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 2 })
                            .togetherWith(fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 2 })
                    },
                    label = "quantity-number"
                ) { quantity ->
                    Text(
                        formatQuantity(quantity),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isLow) Color(0xFFFFB45C) else MaterialTheme.colorScheme.primary
                    )
                }
                Text(item.unit, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onAdjust(1.0) }) {
                Icon(Icons.Default.Add, contentDescription = "افزایش موجودی", tint = MaterialTheme.colorScheme.primary)
            }
            if (onAddBatch != null) {
                IconButton(onClick = onAddBatch) {
                    Icon(
                        Icons.Default.AddShoppingCart,
                        contentDescription = "ثبت نوبت خرید جدید",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف کالا", tint = Color(0xFFFF7777))
                }
            }
        }
    }
}

@Composable
private fun ShoppingScreen(
    shopping: List<ShoppingItemEntity>,
    onComplete: (ShoppingItemEntity) -> Unit,
    onDelete: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 14.dp,
            bottom = 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("لیست خرید", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "کالاهای کم‌موجودی به‌صورت خودکار اینجا اضافه می‌شوند.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
        if (shopping.isEmpty()) {
            item {
                EmptyState(
                    title = "لیست خرید خالیه",
                    subtitle = "وقتی موجودی کالایی کم شود یا خودت کالایی اضافه کنی، اینجا می‌بینی."
                )
            }
        } else {
            items(shopping, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151D19))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(item.name, fontWeight = FontWeight.Bold)
                            Text(
                                "${formatQuantity(item.quantity)} ${item.unit}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { onComplete(item) }) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "ثبت خرید و افزودن به انبار",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDelete(item.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "حذف از لیست",
                                tint = Color(0xFFFF7777)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A17))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.Inventory2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun InventoryDialog(
    item: InventoryItemEntity?,
    lookupResult: ProductLookupResult?,
    onScanBarcode: ((String) -> Unit) -> Unit,
    onLookupBarcode: (String) -> Unit,
    onClearLookup: () -> Unit,
    saveMessage: String?,
    onDismiss: () -> Unit,
    onSave: (InventoryItemEntity) -> Unit,
    onDelete: (InventoryItemEntity) -> Unit
) {
    var name by remember(item?.id) { mutableStateOf(item?.name.orEmpty()) }
    var barcode by remember(item?.id) { mutableStateOf(item?.barcode.orEmpty()) }
    var quantity by remember(item?.id) { mutableStateOf(item?.quantity?.let(::formatQuantity) ?: "1") }
    var unit by remember(item?.id) { mutableStateOf(item?.unit ?: "عدد") }
    var minQuantity by remember(item?.id) { mutableStateOf(item?.minQuantity?.let(::formatQuantity) ?: "1") }
    var expiryDate by remember(item?.id) { mutableStateOf(item?.expiryDate.orEmpty()) }
    var autoAdd by remember(item?.id) { mutableStateOf(item?.autoAddToShopping ?: true) }

    LaunchedEffect(lookupResult?.barcode, lookupResult?.found) {
        if (lookupResult?.found == true && lookupResult.barcode == barcode) {
            if (name.isBlank()) name = lookupResult.name
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17201B),
        title = {
            Text(
                if (item == null) "ثبت کالای جدید" else "ویرایش کالا",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام کالا") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("بارکد") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            onScanBarcode { code ->
                                barcode = code
                                onLookupBarcode(code)
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = "اسکن بارکد",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (lookupResult?.barcode == barcode) {
                    Text(
                        when {
                            lookupResult.loading -> "در حال جست‌وجوی مشخصات محصول..."
                            lookupResult.found -> "محصول پیدا شد: ${lookupResult.name}"
                            else -> lookupResult.message.orEmpty()
                        },
                        color = if (lookupResult.found) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("موجودی") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("واحد") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = minQuantity,
                    onValueChange = { minQuantity = it },
                    label = { Text("حداقل موجودی برای هشدار") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (item == null) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("انقضای این نوبت خرید (yyyy-MM-dd)") },
                        isError = expiryDate.isNotBlank() && !isValidIsoDate(expiryDate),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoAdd, onCheckedChange = { autoAdd = it })
                    Text("افزودن خودکار به لیست خرید هنگام کمبود", fontSize = 12.sp)
                }
                if (!saveMessage.isNullOrBlank()) {
                    Text(
                        saveMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantity.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val min = minQuantity.replace(',', '.').toDoubleOrNull() ?: 1.0
                    onSave(
                        InventoryItemEntity(
                            id = item?.id ?: 0,
                            name = name.trim(),
                            barcode = barcode.trim().ifBlank { null },
                            quantity = qty.coerceAtLeast(0.0),
                            unit = unit.trim().ifBlank { "عدد" },
                            minQuantity = min.coerceAtLeast(0.0),
                            autoAddToShopping = autoAdd,
                            expiryDate = if (item == null) expiryDate.trim().ifBlank { null } else null
                        )
                    )
                },
                enabled = name.isNotBlank() && (item != null || expiryDate.isBlank() || isValidIsoDate(expiryDate))
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item != null) {
                    TextButton(onClick = { onDelete(item) }) {
                        Text("حذف", color = Color(0xFFFF7777))
                    }
                }
                TextButton(onClick = {
                    onClearLookup()
                    onDismiss()
                }) {
                    Text("انصراف")
                }
            }
        }
    )
}


@Composable
private fun PurchaseBatchDialog(
    title: String,
    initialQuantity: String,
    onDismiss: () -> Unit,
    onSave: (Double, String?) -> Unit
) {
    var quantity by remember(title, initialQuantity) { mutableStateOf(initialQuantity) }
    var expiryDate by remember(title, initialQuantity) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17201B),
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("تعداد خرید") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text("تاریخ انقضای همین نوبت (yyyy-MM-dd)") },
                    isError = expiryDate.isNotBlank() && !isValidIsoDate(expiryDate),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "تاریخ را به میلادی و با قالب سال-ماه-روز وارد کن؛ مثلاً 2027-03-25. اگر تاریخ روی بسته درج نشده، این قسمت را خالی بگذار.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = quantity.replace(',', '.').toDoubleOrNull() ?: 0.0
                    onSave(amount, expiryDate.trim().ifBlank { null })
                },
                enabled = (quantity.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0.0 &&
                    (expiryDate.isBlank() || isValidIsoDate(expiryDate))
            ) { Text("ثبت خرید") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun ManualShoppingDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("عدد") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF17201B),
        title = { Text("افزودن به لیست خرید", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام کالا") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("تعداد") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("واحد") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.trim(),
                        quantity.replace(',', '.').toDoubleOrNull() ?: 1.0,
                        unit.trim().ifBlank { "عدد" }
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("افزودن") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

private fun isValidIsoDate(value: String): Boolean {
    return runCatching { LocalDate.parse(value) }.isSuccess
}

private fun formatQuantity(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}



private data class PendingLogDeletion(
    val ids: List<Long> = emptyList(),
    val deleteAll: Boolean = false
)

@Composable
private fun ReportsScreen(
    logs: List<ActivityLogEntity>,
    onDeleteOne: (Long) -> Unit,
    onDeleteMany: (List<Long>) -> Unit,
    onDeleteAll: () -> Unit
) {
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingDeletion by remember { mutableStateOf<PendingLogDeletion?>(null) }

    val purchaseCount = logs.count { it.actionType == "PURCHASE" }
    val consumptionCount = logs.count { it.actionType == "CONSUMPTION" }
    val adjustmentCount = logs.count {
        it.actionType == "ADJUSTMENT" || it.actionType == "ITEM_DELETED"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("گزارش‌ها و سوابق", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(
                "تاریخچه خرید، مصرف و تغییرات موجودی انبار",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportSummaryCard(
                modifier = Modifier.weight(1f),
                label = "خرید",
                count = purchaseCount,
                tint = Color(0xFF78D9A5)
            )
            ReportSummaryCard(
                modifier = Modifier.weight(1f),
                label = "مصرف",
                count = consumptionCount,
                tint = Color(0xFFFFC078)
            )
            ReportSummaryCard(
                modifier = Modifier.weight(1f),
                label = "تغییرات",
                count = adjustmentCount,
                tint = Color(0xFF80B6FF)
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17201B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "حذف سوابق فقط اطلاعات گزارش را پاک می‌کند و موجودی فعلی انبار را تغییر نمی‌دهد.",
                modifier = Modifier.padding(12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    selectionMode = !selectionMode
                    selectedIds = emptySet()
                },
                enabled = logs.isNotEmpty()
            ) {
                Text(if (selectionMode) "لغو انتخاب" else "انتخاب چندگانه")
            }

            if (selectionMode) {
                Button(
                    onClick = {
                        if (selectedIds.isNotEmpty()) {
                            pendingDeletion = PendingLogDeletion(ids = selectedIds.toList())
                        }
                    },
                    enabled = selectedIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9E3D3D)
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("حذف انتخاب‌شده (${selectedIds.size})")
                }
            } else {
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { pendingDeletion = PendingLogDeletion(deleteAll = true) },
                    enabled = logs.isNotEmpty()
                ) {
                    Text("حذف همه سوابق", color = Color(0xFFFF7777))
                }
            }
        }

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("هنوز سابقه‌ای ثبت نشده است", fontWeight = FontWeight.SemiBold)
                    Text(
                        "خرید یا تغییر موجودی که انجام بدهی، اینجا نمایش داده می‌شود.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(logs, key = { it.id }) { log ->
                    ActivityLogCard(
                        log = log,
                        selectionMode = selectionMode,
                        selected = selectedIds.contains(log.id),
                        onToggleSelection = {
                            selectedIds = if (selectedIds.contains(log.id)) {
                                selectedIds - log.id
                            } else {
                                selectedIds + log.id
                            }
                        },
                        onDelete = {
                            pendingDeletion = PendingLogDeletion(ids = listOf(log.id))
                        }
                    )
                }
            }
        }
    }

    pendingDeletion?.let { request ->
        val count = if (request.deleteAll) logs.size else request.ids.size
        AlertDialog(
            onDismissRequest = { pendingDeletion = null },
            containerColor = Color(0xFF17201B),
            title = { Text("تأیید حذف سوابق", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (request.deleteAll) {
                        "تمام $count سابقه گزارش حذف شود؟ موجودی انبار تغییر نمی‌کند."
                    } else {
                        "$count سابقه انتخاب‌شده از گزارش حذف شود؟ موجودی انبار تغییر نمی‌کند."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            request.deleteAll -> onDeleteAll()
                            request.ids.size == 1 -> onDeleteOne(request.ids.first())
                            else -> onDeleteMany(request.ids)
                        }
                        selectedIds = emptySet()
                        selectionMode = false
                        pendingDeletion = null
                    }
                ) {
                    Text("بله، حذف شود", color = Color(0xFFFF7777))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletion = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun ReportSummaryCard(
    modifier: Modifier,
    label: String,
    count: Int,
    tint: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF17201B))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text(count.toString(), color = tint, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("سابقه", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ActivityLogCard(
    log: ActivityLogEntity,
    selectionMode: Boolean,
    selected: Boolean,
    onToggleSelection: () -> Unit,
    onDelete: () -> Unit
) {
    val (label, tint) = when (log.actionType) {
        "PURCHASE" -> "خرید / ورود به انبار" to Color(0xFF78D9A5)
        "CONSUMPTION" -> "مصرف / کاهش موجودی" to Color(0xFFFFC078)
        "ITEM_DELETED" -> "حذف کالا از انبار" to Color(0xFFFF7777)
        else -> "اصلاح موجودی" to Color(0xFF80B6FF)
    }
    val dateText = remember(log.createdAt) {
        SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.getDefault()).format(Date(log.createdAt))
    }
    val deltaText = if (log.actionType == "ITEM_DELETED") {
        "—"
    } else {
        val sign = if (log.quantityDelta >= 0.0) "+" else "−"
        "$sign${formatQuantity(kotlin.math.abs(log.quantityDelta))} ${log.unit}"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selectionMode) Modifier.clickable(onClick = onToggleSelection) else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFF263B31) else Color(0xFF17201B)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(checked = selected, onCheckedChange = { onToggleSelection() })
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(log.itemName, fontWeight = FontWeight.SemiBold)
                Text(label, color = tint, fontSize = 11.sp)
                if (log.note.isNotBlank()) {
                    Text(
                        log.note,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    dateText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(deltaText, color = tint, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (!selectionMode) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "حذف سابقه",
                            tint = Color(0xFFFF7777)
                        )
                    }
                }
            }
        }
    }
}
