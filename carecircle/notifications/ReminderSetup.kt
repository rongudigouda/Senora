package com.example.carecircle.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.carecircle.data.CareRepository
import com.example.carecircle.data.CheckIn

@Composable
fun ReminderSetup(checkIns: List<CheckIn>, elderName: String) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // Android 13+ needs the user's permission to show notifications
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Re-plan alarms whenever the check-in list or the elder's name changes
    LaunchedEffect(checkIns, elderName) {
        CareRepository.currentCircleId { circleId ->
            if (circleId != null) {
                ReminderScheduler.syncAll(context, circleId, checkIns, elderName)
            }
        }
    }
}