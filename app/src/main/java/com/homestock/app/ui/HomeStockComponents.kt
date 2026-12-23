package com.homestock.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScreenIntro(title: String, subtitle: String) {
    val palette = LocalHomeStockPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ink
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.secondaryText
        )
    }
}

@Composable
fun QuantityStepper(
    quantity: Double,
    unit: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean = quantity > 0.0
) {
    val palette = LocalHomeStockPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onMinus,
            enabled = minusEnabled,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                Icons.Default.Remove,
                contentDescription = "کم کردن تعداد",
                tint = if (minusEnabled) palette.ink else palette.secondaryText
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LtrText(
                text = formatQuantity(quantity),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.ink
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondaryText
            )
        }
        IconButton(
            onClick = onPlus,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "زیاد کردن تعداد",
                tint = palette.stock
            )
        }
    }
}

@Composable
fun LedgerDivider() {
    HorizontalDivider(color = LocalHomeStockPalette.current.divider, thickness = 1.dp)
}

@Composable
fun StatusLine(
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    when {
        loading -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = palette.stock)
                Text(
                    text = "در حال خواندن اطلاعات ذخیره‌شده",
                    color = palette.ink,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        error != null -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = error,
                    color = palette.danger,
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.stock,
                        contentColor = palette.onStock
                    )
                ) {
                    Text("تلاش دوباره")
                }
            }
        }
    }
}

@Composable
fun EmptyBlock(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val palette = LocalHomeStockPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.ink)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = palette.secondaryText)
        Button(
            onClick = onAction,
            modifier = Modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.stock,
                contentColor = palette.onStock
            )
        ) {
            Text(actionLabel)
        }
    }
}

@Composable
fun PrimaryActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LocalHomeStockPalette.current.stock,
    contentColor: Color = LocalHomeStockPalette.current.onStock
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = LocalHomeStockPalette.current.divider,
            disabledContentColor = LocalHomeStockPalette.current.secondaryText
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(label)
    }
}

@Composable
fun SecondaryActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalHomeStockPalette.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        border = BorderStroke(1.dp, palette.ink),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(label)
    }
}

@Composable
fun DangerTextButton(
    label: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(label, color = LocalHomeStockPalette.current.danger)
    }
}

@Composable
fun QuietTextButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(label, color = LocalHomeStockPalette.current.ink)
    }
}

@Composable
fun CountStrip(
    itemCount: Int,
    shortageCount: Int,
    shoppingCount: Int
) {
    val palette = LocalHomeStockPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CountCell(modifier = Modifier.weight(1f), value = itemCount.toString(), label = "کالا")
        CountCell(modifier = Modifier.weight(1f), value = shortageCount.toString(), label = "کمبود")
        CountCell(modifier = Modifier.weight(1f), value = shoppingCount.toString(), label = "ردیف خرید")
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = "این سه عدد از موجودی و لیست خرید همین دستگاه خوانده می‌شوند.",
        style = MaterialTheme.typography.bodySmall,
        color = palette.secondaryText
    )
}

@Composable
private fun CountCell(
    modifier: Modifier,
    value: String,
    label: String
) {
    val palette = LocalHomeStockPalette.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        LtrText(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.ink
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.secondaryText)
    }
}

@Composable
fun FieldGap() {
    Spacer(Modifier.height(8.dp))
}

@Composable
fun InlineGap() {
    Spacer(Modifier.width(8.dp))
}
