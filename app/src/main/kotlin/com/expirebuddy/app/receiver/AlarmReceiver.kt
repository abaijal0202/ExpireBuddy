package com.expirebuddy.app.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.expirebuddy.app.R
import com.expirebuddy.app.util.AlarmScheduler
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getLongExtra(AlarmScheduler.EXTRA_MEDICINE_ID, 0L)
        val medicineName = intent.getStringExtra(AlarmScheduler.EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosageDetails = intent.getStringExtra(AlarmScheduler.EXTRA_MEDICINE_DOSAGE)
        val hour = intent.getIntExtra(AlarmScheduler.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(AlarmScheduler.EXTRA_MINUTE, -1)
        val requestCode = intent.getIntExtra(AlarmScheduler.EXTRA_REQUEST_CODE, medicineId.toInt())

        showNotification(context, medicineId, medicineName, dosageDetails)

        if (hour in 0..23 && minute in 0..59) {
            alarmScheduler.rescheduleNextOccurrence(
                requestCode = requestCode,
                medicineId = medicineId,
                medicineName = medicineName,
                dosageDetails = dosageDetails,
                hour = hour,
                minute = minute,
            )
        }
    }

    private fun showNotification(
        context: Context,
        medicineId: Long,
        medicineName: String,
        dosageDetails: String?,
    ) {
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
