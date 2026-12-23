package com.homestock.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.ProductLookupResult

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = LocalHomeStockPalette.current.ink,
    unfocusedTextColor = LocalHomeStockPalette.current.ink,
    focusedLabelColor = LocalHomeStockPalette.current.secondaryText,
    unfocusedLabelColor = LocalHomeStockPalette.current.secondaryText,
    cursorColor = LocalHomeStockPalette.current.stock,
    focusedBorderColor = LocalHomeStockPalette.current.stock,
    unfocusedBorderColor = LocalHomeStockPalette.current.secondaryText,
    errorBorderColor = LocalHomeStockPalette.current.danger,
    errorLabelColor = LocalHomeStockPalette.current.danger,
    focusedContainerColor = LocalHomeStockPalette.current.surface,
    unfocusedContainerColor = LocalHomeStockPalette.current.surface
)

@Composable
fun WaitDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { QuietTextButton(label = "بستن", onClick = onDismiss) }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            PrimaryActionButton(
                label = confirmLabel,
                onClick = onConfirm,
                containerColor = palette.danger,
                contentColor = palette.onDanger
            )
        },
        dismissButton = {
            QuietTextButton(label = "انصراف", onClick = onDismiss)
        }
    )
}

@Composable
fun InventoryDialog(
    item: InventoryItemEntity?,
    initialBarcode: String,
    lookupResult: ProductLookupResult?,
    saveMessage: String?,
    onScanBarcode: ((String) -> Unit) -> Unit,
    onLookupBarcode: (String) -> Unit,
    onClearLookup: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (InventoryItemEntity) -> Unit,
    onDelete: (InventoryItemEntity) -> Unit
) {
    val palette = LocalHomeStockPalette.current
    val formKey = item?.id ?: 0L
    var name by rememberSaveable(formKey) { mutableStateOf(item?.name.orEmpty()) }
    var barcode by rememberSaveable(formKey) { mutableStateOf(item?.barcode ?: initialBarcode) }
    var quantity by rememberSaveable(formKey) {
        mutableStateOf(item?.quantity?.let(::formatQuantity) ?: "1")
    }
    var unit by rememberSaveable(formKey) { mutableStateOf(item?.unit ?: "عدد") }
    var minQuantity by rememberSaveable(formKey) {
        mutableStateOf(item?.minQuantity?.let(::formatQuantity) ?: "1")
    }
    var expiryDate by rememberSaveable(formKey) { mutableStateOf("") }
    var autoAdd by rememberSaveable(formKey) { mutableStateOf(item?.autoAddToShopping ?: true) }

    LaunchedEffect(initialBarcode) {
        if (item == null && initialBarcode.isNotBlank() && barcode.isBlank()) {
            barcode = initialBarcode
        }
    }

    LaunchedEffect(lookupResult?.barcode, lookupResult?.found, barcode) {
        if (lookupResult?.found == true && lookupResult.barcode == barcode && name.isBlank()) {
            name = lookupResult.name
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = {
            Text(
                if (item == null) "ثبت کالا" else "ویرایش کالا",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام کالا") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text("بارکد") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            colors = fieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    IconButton(
                        onClick = {
                            onScanBarcode { code ->
                                barcode = code
                                onLookupBarcode(code)
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = "اسکن بارکد",
                            tint = palette.stock
                        )
                    }
                }
                if (barcode.isNotBlank()) {
                    QuietTextButton(
                        label = "جست‌وجوی نام از روی بارکد",
                        onClick = { onLookupBarcode(barcode) }
                    )
                }
                if (lookupResult?.barcode == barcode) {
                    when {
                        lookupResult.loading -> Text(
                            "در حال جست‌وجوی مشخصات محصول",
                            color = palette.secondaryText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        lookupResult.found -> {
                            Text(
                                "محصول پیدا شد",
                                color = palette.stock,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            ItemNameText(name = lookupResult.name)
                        }
                        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                lookupResult.message?.ifBlank { null }
                                    ?: "جست‌وجوی محصول انجام نشد.",
                                color = palette.danger,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            QuietTextButton(
                                label = "جست‌وجوی دوباره",
                                onClick = { onLookupBarcode(barcode) }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("موجودی") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        isError = parseQuantity(quantity) == null,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("واحد") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = minQuantity,
                    onValueChange = { minQuantity = it },
                    label = { Text("حداقل موجودی برای هشدار") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = parseQuantity(minQuantity) == null,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (item == null) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("انقضای این نوبت خرید") },
                            placeholder = { LtrText("yyyy-MM-dd", color = palette.secondaryText) },
                            isError = expiryDate.isNotBlank() && !isValidIsoDate(expiryDate),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        "تاریخ را میلادی و به شکل سال-ماه-روز بنویس. اگر روی بسته نیست، خالی بگذار.",
                        color = palette.secondaryText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Checkbox(checked = autoAdd, onCheckedChange = { autoAdd = it })
                    Text(
                        "اگر موجودی کم شد، به لیست خرید اضافه شود",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink
                    )
                }
                if (!saveMessage.isNullOrBlank()) {
                    Text(
                        saveMessage,
                        color = palette.danger,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            PrimaryActionButton(
                label = if (item == null) "ثبت کالا" else "ذخیره تغییرات",
                onClick = {
                    val qty = parseQuantity(quantity) ?: return@PrimaryActionButton
                    val min = parseQuantity(minQuantity) ?: return@PrimaryActionButton
                    onSave(
                        InventoryItemEntity(
                            id = item?.id ?: 0,
                            name = name.trim(),
                            barcode = barcode.trim().ifBlank { null },
                            quantity = qty,
                            unit = unit.trim().ifBlank { "عدد" },
                            minQuantity = min,
                            autoAddToShopping = autoAdd,
                            expiryDate = if (item == null) expiryDate.trim().ifBlank { null } else null
                        )
                    )
                },
                enabled = name.isNotBlank() &&
                    parseQuantity(quantity) != null &&
                    parseQuantity(minQuantity) != null &&
                    (item != null || expiryDate.isBlank() || isValidIsoDate(expiryDate))
            )
        },
        dismissButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (item != null) {
                    DangerTextButton(label = "حذف کالا", onClick = { onDelete(item) })
                }
                QuietTextButton(
                    label = "انصراف",
                    onClick = {
                        onClearLookup()
                        onDismiss()
                    }
                )
            }
        }
    )
}

@Composable
fun PurchaseBatchDialog(
    title: String,
    initialQuantity: String,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onSave: (Double, String?) -> Unit
) {
    val palette = LocalHomeStockPalette.current
    var quantity by rememberSaveable(title, initialQuantity) { mutableStateOf(initialQuantity) }
    var expiryDate by rememberSaveable(title, initialQuantity) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("تعداد خرید") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("تاریخ انقضای همین نوبت") },
                        placeholder = { LtrText("yyyy-MM-dd", color = palette.secondaryText) },
                        isError = expiryDate.isNotBlank() && !isValidIsoDate(expiryDate),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    "تاریخ میلادی را به شکل سال-ماه-روز بنویس. اگر روی بسته نیست، خالی بگذار.",
                    color = palette.secondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        errorMessage,
                        color = palette.danger,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            PrimaryActionButton(
                label = "ثبت خرید",
                onClick = {
                    val amount = parseQuantity(quantity) ?: return@PrimaryActionButton
                    onSave(amount, expiryDate.trim().ifBlank { null })
                },
                enabled = (parseQuantity(quantity) ?: 0.0) > 0.0 &&
                    (expiryDate.isBlank() || isValidIsoDate(expiryDate))
            )
        },
        dismissButton = { QuietTextButton(label = "انصراف", onClick = onDismiss) }
    )
}

@Composable
fun BatchExpiryDialog(
    currentExpiry: String?,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit
) {
    val palette = LocalHomeStockPalette.current
    var expiryDate by rememberSaveable(currentExpiry) { mutableStateOf(currentExpiry.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text("اصلاح تاریخ انقضا", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("تاریخ انقضا") },
                        placeholder = { LtrText("yyyy-MM-dd", color = palette.secondaryText) },
                        isError = expiryDate.isNotBlank() && !isValidIsoDate(expiryDate),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    "برای پاک کردن تاریخ، این قسمت را خالی بگذار.",
                    color = palette.secondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            PrimaryActionButton(
                label = "ذخیره انقضا",
                onClick = { onSave(expiryDate.trim().ifBlank { null }) },
                enabled = expiryDate.isBlank() || isValidIsoDate(expiryDate)
            )
        },
        dismissButton = { QuietTextButton(label = "انصراف", onClick = onDismiss) }
    )
}

@Composable
fun ManualShoppingDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit
) {
    val palette = LocalHomeStockPalette.current
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var unit by rememberSaveable { mutableStateOf("عدد") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text("افزودن به خرید", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام کالا") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("تعداد") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("واحد") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            PrimaryActionButton(
                label = "افزودن به خرید",
                onClick = {
                    val amount = parseQuantity(quantity) ?: return@PrimaryActionButton
                    if (amount <= 0.0) return@PrimaryActionButton
                    onSave(
                        name.trim(),
                        amount,
                        unit.trim().ifBlank { "عدد" }
                    )
                },
                enabled = name.isNotBlank() && (parseQuantity(quantity) ?: 0.0) > 0.0
            )
        },
        dismissButton = { QuietTextButton(label = "انصراف", onClick = onDismiss) }
    )
}

@Composable
fun SettingsDialog(
    notificationTime: String,
    darkTheme: Boolean,
    onPickTime: () -> Unit,
    onToggleTheme: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text("تنظیمات", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("یادآوری تاریخ انقضا", style = MaterialTheme.typography.titleMedium)
                Text(
                    "یادآوری ۷، ۳ و ۱ روز قبل از انقضا و در روز انقضا فرستاده می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.secondaryText
                )
                Text("ساعت ارسال اعلان‌ها", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LtrText(
                        text = notificationTime,
                        fontSize = 22.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    )
                    SecondaryActionButton(label = "انتخاب ساعت", onClick = onPickTime)
                }
                Text(
                    "هشدار کمبود و اتمام موجودی همان لحظه تغییر موجودی فرستاده می‌شود و به این ساعت وابسته نیست.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.secondaryText
                )
                Text("ظاهر صفحه", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (darkTheme) "تم تیره روشن است." else "تم روشن پیش‌فرض است.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.secondaryText
                )
                SecondaryActionButton(
                    label = if (darkTheme) "رفتن به تم روشن" else "رفتن به تم تیره",
                    onClick = onToggleTheme
                )
            }
        },
        confirmButton = { QuietTextButton(label = "بستن تنظیمات", onClick = onDismiss) }
    )
}
