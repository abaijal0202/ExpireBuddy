package com.expirebuddy.app.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.expirebuddy.app.R

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineName = intent.getStringExtra("MEDICINE_NAME") ?: "Medicine"
        val dosageDetails = intent.getStringExtra("MEDICINE_DOSAGE")
        val medicineId = intent.getLongExtra("MEDICINE_ID", 0L)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val contentText = if (!dosageDetails.isNullOrEmpty()) {
            "Time to take $medicineName. Dosage: $dosageDetails"
        } else {
            "Time to take $medicineName"
        }

        val notification = NotificationCompat.Builder(context, "MEDICINE_REMINDER_CHANNEL")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Medicine Reminder")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(medicineId.toInt(), notification)
    }
}
