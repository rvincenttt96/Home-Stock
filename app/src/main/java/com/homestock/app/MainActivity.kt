
package com.homestock.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.homestock.app.data.HomeStockDatabase
import com.homestock.app.data.HomeStockRepository
import com.homestock.app.notifications.ExpiryReminderScheduler
import com.homestock.app.notifications.HomeStockNotifications
import com.homestock.app.ui.HomeStockApp
import com.homestock.app.ui.HomeStockTheme
import com.homestock.app.ui.HomeStockViewModel

class MainActivity : ComponentActivity() {
    private lateinit var homeStockViewModel: HomeStockViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        HomeStockNotifications(this).createChannels()
        ExpiryReminderScheduler.schedule(this)

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }

        val repository = HomeStockRepository(
            HomeStockDatabase.getInstance(applicationContext),
            applicationContext
        )
        homeStockViewModel = ViewModelProvider(
            this,
            HomeStockViewModel.Factory(repository)
        )[HomeStockViewModel::class.java]
        homeStockViewModel.refreshStockNotifications()

        setContent {
            HomeStockTheme {
                HomeStockApp(
                    viewModel = homeStockViewModel,
                    onScanBarcode = { onResult ->
                        GmsBarcodeScanning.getClient(this)
                            .startScan()
                            .addOnSuccessListener { barcode ->
                                barcode.rawValue?.let(onResult)
                            }
                            .addOnCanceledListener {
                                // کاربر اسکن را لغو کرده است.
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    this,
                                    "اسکن بارکد انجام نشد. دوباره تلاش کن.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (
            requestCode == 1001 &&
            grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            homeStockViewModel.refreshStockNotifications()
        }
    }
}
