
package com.homestock.app.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ExpiryReminderScheduler {
    private const val UNIQUE_WORK_NAME = "home_stock_expiry_daily_custom_time"
    private const val LEGACY_WORK_NAME = "home_stock_expiry_daily_09"
    private const val PREFS = "home_stock_notification_settings"
    private const val KEY_HOUR = "expiry_hour"
    private const val KEY_MINUTE = "expiry_minute"
    private const val KEY_GENERATION = "schedule_generation"
    const val INPUT_GENERATION = "schedule_generation"

    fun getSelectedTime(context: Context): Pair<Int, Int> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return (prefs.getInt(KEY_HOUR, 9) to prefs.getInt(KEY_MINUTE, 0))
    }

    fun getSelectedTimeLabel(context: Context): String {
        val (hour, minute) = getSelectedTime(context)
        return "%02d:%02d".format(hour, minute)
    }

    fun updateSelectedTime(context: Context, hour: Int, minute: Int) {
        require(hour in 0..23 && minute in 0..59)
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val nextGeneration = prefs.getLong(KEY_GENERATION, 0L) + 1L
        prefs.edit()
            .putInt(KEY_HOUR, hour)
            .putInt(KEY_MINUTE, minute)
            .putLong(KEY_GENERATION, nextGeneration)
            .apply()

        // Replace the pending run immediately; a generation token prevents an older worker
        // from appending another run after the user has changed the time.
        WorkManager.getInstance(appContext).cancelUniqueWork(LEGACY_WORK_NAME)
        enqueueNext(appContext, ExistingWorkPolicy.REPLACE, nextGeneration)
    }

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        val generation = currentGeneration(appContext)
        WorkManager.getInstance(appContext).cancelUniqueWork(LEGACY_WORK_NAME)
        enqueueNext(appContext, ExistingWorkPolicy.KEEP, generation)
    }

    fun scheduleNext(context: Context, expectedGeneration: Long) {
        val appContext = context.applicationContext
        if (currentGeneration(appContext) != expectedGeneration) return
        enqueueNext(appContext, ExistingWorkPolicy.APPEND_OR_REPLACE, expectedGeneration)
    }

    private fun currentGeneration(context: Context): Long {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_GENERATION, 0L)
    }

    private fun enqueueNext(
        context: Context,
        policy: ExistingWorkPolicy,
        generation: Long
    ) {
        if (currentGeneration(context) != generation) return

        val (hour, minute) = getSelectedTime(context)
        val now = ZonedDateTime.now()
        var nextRun = now.toLocalDate().atTime(hour, minute).atZone(now.zone)
        if (!nextRun.isAfter(now)) nextRun = nextRun.plusDays(1)

        val delayMillis = Duration.between(now, nextRun).toMillis().coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<ExpiryReminderWorker>()
            .setInputData(Data.Builder().putLong(INPUT_GENERATION, generation).build())
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(UNIQUE_WORK_NAME, policy, request)
    }
}
