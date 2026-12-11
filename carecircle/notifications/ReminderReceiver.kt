package com.example.carecircle.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.carecircle.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Don't notify if nobody is signed in on this phone
        if (FirebaseAuth.getInstance().currentUser == null) return

        val circleId = intent.getStringExtra("circleId") ?: return
        val checkInId = intent.getStringExtra("checkInId") ?: return
        val kind = intent.getStringExtra("kind") ?: "before"
        val elder = intent.getStringExtra("elderName") ?: "your loved one"
        val whenMillis = intent.getLongExtra("when", 0L)

        val pending = goAsync()
        FirebaseFirestore.getInstance()
            .collection("circles").document(circleId)
            .collection("checkins").document(checkInId)
            .get()
            .addOnCompleteListener { task ->
                try {
                    val snap = task.result
                    val shouldShow = if (task.isSuccessful && snap != null) {
                        snap.exists() && snap.getString("status") == "scheduled"
                    } else {
                        true // couldn't check (offline): better to remind than to stay silent
                    }
                    if (shouldShow) show(context, kind, elder, whenMillis, checkInId)
                } finally {
                    pending.finish()
                }
            }
    }

    private fun show(context: Context, kind: String, elder: String, whenMillis: Long, id: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val channelId = "checkin_reminders"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId, "Check-in reminders", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Reminders for scheduled wellness check-ins" }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(whenMillis))
        val (title, text) = if (kind == "missed") {
            "Check-in not logged yet" to "The $time check-in with $elder hasn't been logged. Please check in."
        } else {
            "Check-in coming up" to "Check-in with $elder at $time (in about 15 minutes)."
        }

        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()

        try {
            NotificationManagerCompat.from(context).notify((id + kind).hashCode(), notification)
        } catch (e: SecurityException) {
            // Permission was revoked, nothing to do
        }
    }
}