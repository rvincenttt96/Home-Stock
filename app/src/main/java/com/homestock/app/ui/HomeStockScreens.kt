package com.homestock.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.homestock.app.data.ActivityLogEntity
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.ShoppingItemEntity
import com.homestock.app.data.StockBatchEntity

private val ScreenPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp)
private val ScreenPaddingWithFab = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp)

@Composable
fun HomeDashboard(
    inventory: List<InventoryItemEntity>,
    batches: List<StockBatchEntity>,
    shoppingCount: Int,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onAdjust: (Long, Double) -> Unit,
    onOpenInventory: () -> Unit,
    onAddItem: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    val attention = inventory.filter { it.quantity <= it.minQuantity }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenIntro(
                title = "نیازمند توجه",
                subtitle = "اول کالاهایی که کم یا تمام شده‌اند. بعد شمارش انبار."
            )
        }
        item { StatusLine(loading = loading, error = error, onRetry = onRetry) }
        if (!loading && error == null) {
            if (attention.isEmpty()) {
                item {
                    EmptyBlock(
                        title = if (inventory.isEmpty()) "هنوز کالایی ثبت نشده" else "کمبودی در انبار نیست",
                        body = if (inventory.isEmpty()) {
                            "اولین کالا را ثبت کن تا موجودی خانه اینجا دیده شود."
                        } else {
                            "وقتی موجودی کالایی به حداقل برسد، همین فهرست آن را نشان می‌دهد."
                        },
                        actionLabel = if (inventory.isEmpty()) "ثبت کالا" else "باز کردن انبار",
                        onAction = if (inventory.isEmpty()) onAddItem else onOpenInventory
                    )
                }
            } else {
                items(attention, key = { "home-${it.id}" }) { item ->
                    AttentionRow(
                        item = item,
                        nearestExpiry = nearestExpiry(item, batches),
                        onAdjust = { delta -> onAdjust(item.id, delta) },
                        onOpenInventory = onOpenInventory
                    )
                    LedgerDivider()
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "شمارش انبار",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink
                )
                Spacer(Modifier.height(8.dp))
                CountStrip(
                    itemCount = inventory.size,
                    shortageCount = attention.size,
                    shoppingCount = shoppingCount
                )
            }
        }
    }
}

@Composable
private fun AttentionRow(
    item: InventoryItemEntity,
    nearestExpiry: String?,
    onAdjust: (Double) -> Unit,
    onOpenInventory: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onOpenInventory)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemNameText(name = item.name, modifier = Modifier.weight(1f))
            Text(
                text = stockStatusLabel(item),
                color = stockStatusColor(item),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "حداقل ${formatQuantity(item.minQuantity)} ${item.unit}",
                    color = palette.secondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
                if (nearestExpiry != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "نزدیک‌ترین انقضا ",
                            color = palette.secondaryText,
                            style = MaterialTheme.typography.bodySmall
                        )
                        LtrText(
                            text = nearestExpiry,
                            color = palette.secondaryText,
                            fontSize = MaterialTheme.typography.bodySmall.fontSize
                        )
                    }
                }
            }
            QuantityStepper(
                quantity = item.quantity,
                unit = item.unit,
                onMinus = { onAdjust(-1.0) },
                onPlus = { onAdjust(1.0) }
            )
        }
    }
}

@Composable
fun InventoryScreen(
    inventory: List<InventoryItemEntity>,
    batches: List<StockBatchEntity>,
    loading: Boolean,
    error: String?,
    expandedItemId: Long,
    onExpandedChange: (Long) -> Unit,
    onRetry: () -> Unit,
    onAdjust: (Long, Double) -> Unit,
    onEdit: (InventoryItemEntity) -> Unit,
    onDelete: (InventoryItemEntity) -> Unit,
    onAddBatch: (InventoryItemEntity) -> Unit,
    onCorrectExpiry: (StockBatchEntity) -> Unit,
    onAddItem: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPaddingWithFab,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            ScreenIntro(
                title = "انبار",
                subtitle = "هر ردیف نام، مقدار، نزدیک‌ترین انقضا و وضعیت را نشان می‌دهد. ردیف را باز کن تا بچ‌ها دیده شوند."
            )
            Spacer(Modifier.height(12.dp))
        }
        item { StatusLine(loading = loading, error = error, onRetry = onRetry) }
        if (!loading && error == null) {
            if (inventory.isEmpty()) {
                item {
                    EmptyBlock(
                        title = "انبار خالی است",
                        body = "کالا را دستی ثبت کن یا بارکد را اسکن کن.",
                        actionLabel = "ثبت کالا",
                        onAction = onAddItem
                    )
                }
            } else {
                items(inventory, key = { it.id }) { item ->
                    InventoryLedgerRow(
                        item = item,
                        batches = batches.filter { it.inventoryItemId == item.id },
                        expanded = expandedItemId == item.id,
                        onToggle = {
                            onExpandedChange(if (expandedItemId == item.id) 0L else item.id)
                        },
                        onAdjust = { delta -> onAdjust(item.id, delta) },
                        onEdit = { onEdit(item) },
                        onDelete = { onDelete(item) },
                        onAddBatch = { onAddBatch(item) },
                        onCorrectExpiry = onCorrectExpiry
                    )
                    LedgerDivider()
                }
            }
        }
    }
}

@Composable
private fun InventoryLedgerRow(
    item: InventoryItemEntity,
    batches: List<StockBatchEntity>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAdjust: (Double) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddBatch: () -> Unit,
    onCorrectExpiry: (StockBatchEntity) -> Unit
) {
    val palette = LocalHomeStockPalette.current
    val expiry = nearestExpiry(item, batches)
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                ItemNameText(name = item.name, modifier = Modifier.weight(1f).padding(end = 8.dp))
                Text(
                    text = stockStatusLabel(item),
                    color = stockStatusColor(item),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LtrText(
                            text = formatQuantity(item.quantity),
                            fontWeight = FontWeight.SemiBold,
                            color = palette.ink
                        )
                        Text(
                            text = " ${item.unit}",
                            color = palette.ink,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (expiry != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "نزدیک‌ترین انقضا ",
                                color = palette.secondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                            LtrText(
                                text = expiry,
                                color = palette.secondaryText,
                                fontSize = MaterialTheme.typography.bodySmall.fontSize
                            )
                        }
                    } else {
                        Text(
                            text = "تاریخ انقضا ثبت نشده",
                            color = palette.secondaryText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = if (expanded) "بستن جزئیات" else "نمایش بچ‌ها",
                        color = palette.stock,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                QuantityStepper(
                    quantity = item.quantity,
                    unit = item.unit,
                    onMinus = { onAdjust(-1.0) },
                    onPlus = { onAdjust(1.0) }
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "نوبت‌های خرید",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink
                )
                if (batches.isEmpty()) {
                    Text(
                        text = "برای این کالا نوبت خرید جدا ثبت نشده. مقدار فعلی از اصلاح دستی آمده است.",
                        color = palette.secondaryText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    batches.forEach { batch ->
                        BatchRow(batch = batch, onCorrectExpiry = { onCorrectExpiry(batch) })
                    }
                }
                if (!item.barcode.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "بارکد ",
                            color = palette.secondaryText,
                            style = MaterialTheme.typography.bodySmall
                        )
                        LtrText(
                            text = item.barcode,
                            color = palette.secondaryText,
                            fontSize = MaterialTheme.typography.bodySmall.fontSize
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryActionButton(
                        label = "ویرایش کالا",
                        onClick = onEdit,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        label = "ثبت خرید",
                        onClick = onAddBatch,
                        modifier = Modifier.weight(1f)
                    )
                }
                DangerTextButton(label = "حذف کالا", onClick = onDelete)
            }
        }
    }
}

@Composable
private fun BatchRow(
    batch: StockBatchEntity,
    onCorrectExpiry: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LtrText(text = formatQuantity(batch.quantity), fontWeight = FontWeight.Medium)
            Text(" ${batch.unit}", color = palette.ink, style = MaterialTheme.typography.bodyMedium)
        }
        if (batch.expiryDate.isNullOrBlank()) {
            Text(
                text = "بدون تاریخ انقضا",
                color = palette.secondaryText,
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            LtrText(
                text = batch.expiryDate,
                color = palette.secondaryText,
                fontSize = MaterialTheme.typography.bodySmall.fontSize
            )
        }
        QuietTextButton(label = "اصلاح انقضا", onClick = onCorrectExpiry)
    }
}

@Composable
fun ShoppingScreen(
    shopping: List<ShoppingItemEntity>,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onComplete: (ShoppingItemEntity) -> Unit,
    onDelete: (ShoppingItemEntity) -> Unit,
    onQuantityChange: (Long, Double) -> Unit,
    onAddManual: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPaddingWithFab,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            ScreenIntro(
                title = "خرید",
                subtitle = "ردیف‌های واقعی لیست خرید. ثبت خرید، کالا را با تاریخ انقضا وارد انبار می‌کند."
            )
            Spacer(Modifier.height(12.dp))
        }
        item { StatusLine(loading = loading, error = error, onRetry = onRetry) }
        if (!loading && error == null) {
            if (shopping.isEmpty()) {
                item {
                    EmptyBlock(
                        title = "لیست خرید خالی است",
                        body = "کالای دستی اضافه کن، یا صبر کن تا کمبود انبار ردیف بسازد.",
                        actionLabel = "افزودن به خرید",
                        onAction = onAddManual
                    )
                }
            } else {
                items(shopping, key = { it.id }) { item ->
                    ShoppingLedgerRow(
                        item = item,
                        onComplete = { onComplete(item) },
                        onDelete = { onDelete(item) },
                        onQuantityChange = { qty -> onQuantityChange(item.id, qty) }
                    )
                    LedgerDivider()
                }
            }
        }
    }
}

@Composable
private fun ShoppingLedgerRow(
    item: ShoppingItemEntity,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onQuantityChange: (Double) -> Unit
) {
    val palette = LocalHomeStockPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ItemNameText(name = item.name)
        Text(
            text = if (item.sourceInventoryId != null) "از کمبود انبار" else "افزوده‌شده دستی",
            color = palette.secondaryText,
            style = MaterialTheme.typography.bodySmall
        )
        QuantityStepper(
            quantity = item.quantity,
            unit = item.unit,
            minusEnabled = item.quantity > 0.1,
            onMinus = { onQuantityChange((item.quantity - 1.0).coerceAtLeast(0.1)) },
            onPlus = { onQuantityChange(item.quantity + 1.0) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryActionButton(
                label = "ثبت خرید",
                onClick = onComplete,
                modifier = Modifier.weight(1f)
            )
            SecondaryActionButton(
                label = "حذف از خرید",
                onClick = onDelete,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private data class PendingLogDeletion(
    val ids: List<Long> = emptyList(),
    val deleteAll: Boolean = false
)

@Composable
fun ReportsScreen(
    logs: List<ActivityLogEntity>,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onDeleteOne: (Long) -> Unit,
    onDeleteMany: (List<Long>) -> Unit,
    onDeleteAll: () -> Unit,
    onOpenInventory: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedCsv by rememberSaveable { mutableStateOf("") }
    var pendingDeleteAll by rememberSaveable { mutableStateOf(false) }
    var pendingCsv by rememberSaveable { mutableStateOf("") }
    val selectedIds = selectedCsv.split(',').mapNotNull { it.toLongOrNull() }
    val pendingIds = pendingCsv.split(',').mapNotNull { it.toLongOrNull() }

    val pending = when {
        pendingDeleteAll -> PendingLogDeletion(deleteAll = true)
        pendingIds.isNotEmpty() -> PendingLogDeletion(ids = pendingIds)
        else -> null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ScreenIntro(
                title = "گزارش",
                subtitle = "خط زمانی خرید، مصرف و اصلاح موجودی. حذف سابقه، موجودی انبار را عوض نمی‌کند."
            )
        }
        item { StatusLine(loading = loading, error = error, onRetry = onRetry) }
        if (!loading && error == null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuietTextButton(
                        label = if (selectionMode) "لغو انتخاب" else "انتخاب چند سابقه",
                        onClick = {
                            selectionMode = !selectionMode
                            selectedCsv = ""
                        },
                        enabled = logs.isNotEmpty()
                    )
                    if (selectionMode) {
                        PrimaryActionButton(
                            label = "حذف انتخاب‌شده",
                            onClick = {
                                if (selectedIds.isNotEmpty()) pendingCsv = selectedCsv
                            },
                            enabled = selectedIds.isNotEmpty(),
                            containerColor = palette.danger,
                            contentColor = if (palette.darkTheme) palette.paper else palette.surface
                        )
                    } else {
                        if (logs.isNotEmpty()) {
                            DangerTextButton(
                                label = "حذف همه سوابق",
                                onClick = { pendingDeleteAll = true }
                            )
                        }
                    }
                }
            }
            if (logs.isEmpty()) {
                item {
                    EmptyBlock(
                        title = "سابقه‌ای ثبت نشده",
                        body = "خرید یا تغییر موجودی که انجام بدهی، در این خط زمانی می‌آید.",
                        actionLabel = "باز کردن انبار",
                        onAction = onOpenInventory
                    )
                }
            } else {
                items(logs, key = { it.id }) { log ->
                    ReportTimelineRow(
                        log = log,
                        selectionMode = selectionMode,
                        selected = selectedIds.contains(log.id),
                        onToggleSelection = {
                            selectedCsv = if (selectedIds.contains(log.id)) {
                                (selectedIds - log.id).joinToString(",")
                            } else {
                                (selectedIds + log.id).joinToString(",")
                            }
                        },
                        onDelete = { pendingCsv = log.id.toString() }
                    )
                    LedgerDivider()
                }
            }
        }
    }

    pending?.let { request ->
        val count = if (request.deleteAll) logs.size else request.ids.size
        ConfirmDialog(
            title = "تأیید حذف سوابق",
            body = if (request.deleteAll) {
                "تمام $count سابقه گزارش حذف شود؟ موجودی انبار تغییر نمی‌کند."
            } else {
                "$count سابقه از گزارش حذف شود؟ موجودی انبار تغییر نمی‌کند."
            },
            confirmLabel = "حذف سوابق",
            onConfirm = {
                when {
                    request.deleteAll -> onDeleteAll()
                    request.ids.size == 1 -> onDeleteOne(request.ids.first())
                    else -> onDeleteMany(request.ids)
                }
                selectedCsv = ""
                selectionMode = false
                pendingDeleteAll = false
                pendingCsv = ""
            },
            onDismiss = {
                pendingDeleteAll = false
                pendingCsv = ""
            }
        )
    }
}

@Composable
private fun ReportTimelineRow(
    log: ActivityLogEntity,
    selectionMode: Boolean,
    selected: Boolean,
    onToggleSelection: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    val (label, tint) = when (log.actionType) {
        "PURCHASE" -> "خرید و ورود به انبار" to palette.stock
        "CONSUMPTION" -> "مصرف و کاهش موجودی" to palette.warning
        "ITEM_DELETED" -> "حذف کالا از انبار" to palette.danger
        else -> "اصلاح موجودی" to palette.ink
    }
    val deltaText = if (log.actionType == "ITEM_DELETED") {
        "حذف کالا"
    } else {
        val sign = if (log.quantityDelta >= 0.0) "+" else "-"
        "$sign${formatQuantity(kotlin.math.abs(log.quantityDelta))} ${log.unit}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selectionMode) Modifier.clickable(onClick = onToggleSelection) else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (selectionMode) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggleSelection() },
                modifier = Modifier.size(48.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ItemNameText(name = log.itemName)
            Text(label, color = tint, style = MaterialTheme.typography.labelLarge)
            if (log.note.isNotBlank()) {
                Text(
                    log.note,
                    color = palette.secondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            LtrText(
                text = formatLogTime(log.createdAt),
                color = palette.secondaryText,
                fontSize = MaterialTheme.typography.bodySmall.fontSize
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            if (log.actionType == "ITEM_DELETED") {
                Text(deltaText, color = tint, fontWeight = FontWeight.SemiBold)
            } else {
                LtrText(text = deltaText, color = tint, fontWeight = FontWeight.SemiBold)
            }
            if (!selectionMode) {
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "حذف سابقه",
                        tint = palette.danger
                    )
                }
            }
        }
    }
}
