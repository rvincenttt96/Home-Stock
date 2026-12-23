package com.homestock.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.StockBatchEntity
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

fun isValidIsoDate(value: String): Boolean {
    return runCatching { LocalDate.parse(value) }.isSuccess
}

fun parseQuantity(raw: String): Double? {
    val normalized = raw.trim()
        .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3').replace('۴', '4')
        .replace('۵', '5').replace('۶', '6').replace('۷', '7').replace('۸', '8').replace('۹', '9')
        .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3').replace('٤', '4')
        .replace('٥', '5').replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9')
        .replace(',', '.')
        .replace('٫', '.')
    val value = normalized.toDoubleOrNull() ?: return null
    if (!value.isFinite() || value < 0.0) return null
    return value
}

fun formatQuantity(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

fun formatLogTime(createdAt: Long): String {
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(createdAt))
}

fun looksLatinToken(value: String): Boolean {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return false
    val hasLatin = trimmed.any { it in 'A'..'Z' || it in 'a'..'z' }
    val hasPersian = trimmed.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.ARABIC }
    return hasLatin && !hasPersian
}

fun nearestExpiry(
    item: InventoryItemEntity,
    batches: List<StockBatchEntity>
): String? {
    val fromBatches = batches
        .filter { it.inventoryItemId == item.id }
        .mapNotNull { it.expiryDate?.takeIf(String::isNotBlank) }
        .minOrNull()
    return fromBatches ?: item.expiryDate?.takeIf { it.isNotBlank() }
}

fun stockStatusLabel(item: InventoryItemEntity): String {
    return when {
        item.quantity <= 0.0 -> "اتمام موجودی"
        item.quantity <= item.minQuantity -> "موجودی کم"
        else -> "موجودی کافی"
    }
}

@Composable
fun stockStatusColor(item: InventoryItemEntity): Color {
    val palette = LocalHomeStockPalette.current
    return when {
        item.quantity <= 0.0 -> palette.danger
        item.quantity <= item.minQuantity -> palette.warning
        else -> palette.stock
    }
}

@Composable
fun LtrText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalHomeStockPalette.current.ink,
    fontSize: TextUnit = MaterialTheme.typography.bodyMedium.fontSize,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Left
        )
    }
}

@Composable
fun ItemNameText(
    name: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Medium,
    maxLines: Int = 2
) {
    if (looksLatinToken(name)) {
        LtrText(
            text = name,
            modifier = modifier,
            fontWeight = fontWeight,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            maxLines = maxLines
        )
    } else {
        Text(
            text = name,
            modifier = modifier,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            color = LocalHomeStockPalette.current.ink
        )
    }
}
