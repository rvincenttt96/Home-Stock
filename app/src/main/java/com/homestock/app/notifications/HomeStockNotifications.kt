
package com.homestock.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.homestock.app.MainActivity
import com.homestock.app.data.InventoryItemEntity
import com.homestock.app.data.StockBatchEntity

class HomeStockNotifications(context: Context) {
    private val appContext = context.applicationContext
    private val manager = NotificationManagerCompat.from(appContext)

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val systemManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        systemManager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_EXPIRY,
                "یادآوری تاریخ انقضا",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "یادآوری تاریخ انقضای هر نوبت خرید در انبار خانه"
            }
        )
        systemManager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_STOCK,
                "هشدار موجودی انبار",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "هشدار کم شدن یا تمام شدن موجودی کالاها"
            }
        )
    }

    fun canPostNotifications(): Boolean {
        if (!manager.areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Sends only on a state transition: normal -> low -> empty.
     * Returning above the threshold resets the state for the next transition.
     */
    fun notifyStockState(item: InventoryItemEntity) {
        if (!canPostNotifications()) return

        val state = when {
            item.quantity <= 0.0 -> "empty"
            item.quantity <= item.minQuantity -> "low"
            else -> "normal"
        }
        val prefs = appContext.getSharedPreferences(STOCK_PREFS, Context.MODE_PRIVATE)
        val key = "item_${item.id}_state"
        val previous = prefs.getString(key, "normal") ?: "normal"

        if (state == previous) return

        if (state == "normal") {
            manager.cancel(stockNotificationId(item.id, "low"))
            manager.cancel(stockNotificationId(item.id, "empty"))
            prefs.edit().putString(key, state).apply()
            return
        }

        val isEmpty = state == "empty"
        val title = if (isEmpty) "موجودی کالا تمام شد" else "موجودی کالا رو به اتمام است"
        val message = if (isEmpty) {
            "${item.name} در انبار موجودی ندارد."
        } else {
            "موجودی ${item.name} به ${item.quantity} ${item.unit} رسیده است؛ حداقل تعیین‌شده ${item.minQuantity} ${item.unit} است."
        }

        val notification = NotificationCompat.Builder(appContext, CHANNEL_STOCK)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(stockNotificationId(item.id, state)))
            .build()

        try {
            manager.notify(stockNotificationId(item.id, state), notification)
            manager.cancel(stockNotificationId(item.id, if (isEmpty) "low" else "empty"))
            prefs.edit().putString(key, state).apply()
        } catch (_: SecurityException) {
            // Notification permission may have been denied or revoked.
        }
    }

    fun notifyExpiry(batch: StockBatchEntity, productName: String, daysLeft: Int): Boolean {
        if (!canPostNotifications()) return false

        val title = when (daysLeft) {
            7 -> "۷ روز تا انقضای محصول"
            3 -> "۳ روز تا انقضای محصول"
            1 -> "فردا تاریخ انقضای محصول است"
            0 -> "امروز تاریخ انقضای محصول است"
            else -> "یادآوری تاریخ انقضا"
        }
        val expiryText = batch.expiryDate.orEmpty()
        val message = "$productName؛ ${batch.quantity} ${batch.unit} از این نوبت خرید، تاریخ انقضای $expiryText دارد."

        val notificationId = "expiry_${batch.id}_${batch.expiryDate}_$daysLeft".hashCode()
        val notification = NotificationCompat.Builder(appContext, CHANNEL_EXPIRY)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(notificationId))
            .build()

        return try {
            manager.notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun stockNotificationId(itemId: Long, state: String): Int {
        return ("stock_${itemId}_$state").hashCode()
    }

    private fun openAppPendingIntent(requestCode: Int): PendingIntent {
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            appContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val CHANNEL_EXPIRY = "home_stock_expiry"
        const val CHANNEL_STOCK = "home_stock_stock"
        const val STOCK_PREFS = "home_stock_stock_notification_state"
        const val EXPIRY_PREFS = "home_stock_expiry_notification_state"
    }
}
