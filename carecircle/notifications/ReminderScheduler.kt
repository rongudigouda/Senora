package com.example.carecircle.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.carecircle.data.CheckIn

object ReminderScheduler {

    private const val BEFORE_MS = 15 * 60 * 1000L
    private const val MISSED_MS = 30 * 60 * 1000L

    // Sets or cancels alarms so they match the current list of check-ins
    fun syncAll(context: Context, circleId: String, checkIns: List<CheckIn>, elderName: String) {
        val prefs = context.getSharedPreferences("carecircle_settings", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("reminders", true)
        checkIns.forEach { c ->
            val active = enabled && c.status == "scheduled"
            schedule(context, circleId, c, elderName, "before", c.whenMillis - BEFORE_MS, active)
            schedule(context, circleId, c, elderName, "missed", c.whenMillis + MISSED_MS, active)
        }
    }

    private fun schedule(
        context: Context,
        circleId: String,
        c: CheckIn,
        elderName: String,
        kind: String,
        triggerAt: Long,
        active: Boolean
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("circleId", circleId)
            putExtra("checkInId", c.id)
            putExtra("kind", kind)
            putExtra("elderName", elderName)
            putExtra("when", c.whenMillis)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            (c.id + kind).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (active && triggerAt > System.currentTimeMillis()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            am.cancel(pi)
        }
    }
}