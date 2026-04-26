package com.example.nextpill.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.nextpill.MainActivity

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getLongExtra("MEDICINE_ID", -1)
        if (medicineId == -1L) return

        // Debug Toast to confirm receiver was called
        android.widget.Toast.makeText(context, "Reminder Triggered for Med ID: $medicineId", android.widget.Toast.LENGTH_LONG).show()

        showNotification(context, medicineId)
    }

    private fun showNotification(context: Context, medicineId: Long) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "nextpill_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Main Intent
        val mainIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Notification Builder
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Using safe system alarm icon
            .setContentTitle("Time for your medicine!")
            .setContentText("Tap to mark as taken.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL) // Force sound and vibration
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Actions: Take, Skip, Snooze would be handled by other broadcast receivers or Activity intents
        val takeIntent = Intent(context, MainActivity::class.java).apply { putExtra("ACTION", "TAKE") }
        val takePending = PendingIntent.getActivity(context, 1, takeIntent, PendingIntent.FLAG_IMMUTABLE)
        
        val snoozeIntent = Intent(context, SnoozeReceiver::class.java).apply { putExtra("MEDICINE_ID", medicineId) }
        val snoozePending = PendingIntent.getBroadcast(context, 2, snoozeIntent, PendingIntent.FLAG_IMMUTABLE)
        
        builder.addAction(android.R.drawable.ic_menu_add, "Mark Taken", takePending)
        builder.addAction(android.R.drawable.ic_popup_reminder, "Snooze (15m)", snoozePending)

        notificationManager.notify(medicineId.toInt(), builder.build())
    }
}
