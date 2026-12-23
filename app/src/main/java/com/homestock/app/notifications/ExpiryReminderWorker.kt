
package com.homestock.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.homestock.app.data.HomeStockDatabase
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class ExpiryReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val scheduleGeneration = inputData.getLong(ExpiryReminderScheduler.INPUT_GENERATION, -1L)
        if (scheduleGeneration < 0L) return Result.success()
        try {
            val dao = HomeStockDatabase.getInstance(context).homeStockDao()
            val notifier = HomeStockNotifications(context)
            notifier.createChannels()

            if (notifier.canPostNotifications()) {
                val prefs = context.getSharedPreferences(
                    HomeStockNotifications.EXPIRY_PREFS,
                    Context.MODE_PRIVATE
                )
                val today = LocalDate.now()

                for (batch in dao.getAllBatchesWithExpiry()) {
                    if (batch.quantity <= 0.0) continue
                    val expiryText = batch.expiryDate ?: continue
                    val expiry = runCatching { LocalDate.parse(expiryText) }.getOrNull()
                        ?: continue
                    val daysLeft = ChronoUnit.DAYS.between(today, expiry).toInt()
                    if (daysLeft !in setOf(7, 3, 1, 0)) continue

                    // The date is part of the key, so editing a lot's expiry creates a fresh reminder cycle.
                    val sentKey = "batch_${batch.id}_${batch.expiryDate}_$daysLeft"
                    if (prefs.getBoolean(sentKey, false)) continue

                    val product = dao.getInventoryById(batch.inventoryItemId) ?: continue
                    if (notifier.notifyExpiry(batch, product.name, daysLeft)) {
                        prefs.edit().putBoolean(sentKey, true).apply()
                    }
                }
            }
        } catch (_: Exception) {
            // A transient database/system problem should not permanently stop future daily checks.
        } finally {
            ExpiryReminderScheduler.scheduleNext(context, scheduleGeneration)
        }
        return Result.success()
    }
}
