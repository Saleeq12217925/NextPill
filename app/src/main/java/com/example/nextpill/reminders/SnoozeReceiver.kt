package com.example.nextpill.reminders

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class SnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getLongExtra("MEDICINE_ID", -1)
        if (medicineId == -1L) return

        // Clear existing notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(medicineId.toInt())

        // Reschedule for 15 minutes
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val timeInMillis = System.currentTimeMillis() + (15 * 60 * 1000)

        val reminderIntent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("MEDICINE_ID", medicineId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (medicineId * 100 + 99).toInt(), // unique snooze request code
            reminderIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        }

        Toast.makeText(context, "Snoozed for 15 minutes!", Toast.LENGTH_SHORT).show()
    }
}
