package com.expirebuddy.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.expirebuddy.app.domain.model.Medicine
import com.expirebuddy.app.receiver.AlarmReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject

class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun scheduleMedicineAlarms(medicine: Medicine) {
        medicine.reminderTimes.forEachIndexed { index, timeStr ->
            val (hour, minute) = parseTime(timeStr) ?: return@forEachIndexed
            schedule(
                requestCode = requestCodeFor(medicine.id, index),
                medicineId = medicine.id,
                medicineName = medicine.name,
                dosageDetails = medicine.dosageDetails,
                hour = hour,
                minute = minute,
                triggerAtMillis = nextTriggerMillis(hour, minute),
            )
        }
    }

    fun cancelMedicineAlarms(medicine: Medicine) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        medicine.reminderTimes.forEachIndexed { index, _ ->
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCodeFor(medicine.id, index),
                Intent(context, AlarmReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    /**
     * Alarms are one-shot ([AlarmManager.setExactAndAllowWhileIdle] is not repeating), so the
     * receiver calls this after firing to arm the next day's occurrence.
     */
    fun rescheduleNextOccurrence(
        requestCode: Int,
        medicineId: Long,
        medicineName: String,
        dosageDetails: String?,
        hour: Int,
        minute: Int,
    ) {
        schedule(
            requestCode = requestCode,
            medicineId = medicineId,
            medicineName = medicineName,
            dosageDetails = dosageDetails,
            hour = hour,
            minute = minute,
            triggerAtMillis = nextTriggerMillis(hour, minute, forceFuture = true),
        )
    }

    private fun schedule(
        requestCode: Int,
        medicineId: Long,
        medicineName: String,
        dosageDetails: String?,
        hour: Int,
        minute: Int,
        triggerAtMillis: Long,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_MEDICINE_ID, medicineId)
            putExtra(EXTRA_MEDICINE_NAME, medicineName)
            putExtra(EXTRA_MEDICINE_DOSAGE, dosageDetails)
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val canScheduleExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()

        try {
            if (canScheduleExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun parseTime(timeStr: String): Pair<Int, Int>? {
        val parts = timeStr.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour to minute
    }

    private fun nextTriggerMillis(hour: Int, minute: Int, forceFuture: Boolean = false): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (forceFuture || calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    companion object {
        const val EXTRA_MEDICINE_ID = "MEDICINE_ID"
        const val EXTRA_MEDICINE_NAME = "MEDICINE_NAME"
        const val EXTRA_MEDICINE_DOSAGE = "MEDICINE_DOSAGE"
        const val EXTRA_HOUR = "HOUR"
        const val EXTRA_MINUTE = "MINUTE"
        const val EXTRA_REQUEST_CODE = "REQUEST_CODE"

        /**
         * Packs (medicineId, reminderIndex) into a single request code so PendingIntents for
         * different medicines don't collide (previously `id.hashCode() + index` could alias
         * across medicines, e.g. id=6/index=0 vs id=5/index=1).
         */
        fun requestCodeFor(medicineId: Long, index: Int): Int =
            ((medicineId % 100_000L) * 100 + index).toInt()
    }
}
