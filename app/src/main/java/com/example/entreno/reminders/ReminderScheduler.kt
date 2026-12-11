package com.example.entreno.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    /** Programa el próximo aviso. Si no hay días elegidos, cancela los avisos. */
    fun schedule(days: Set<Int>, hour: Int, minute: Int) {
        val intent = pendingIntent()
        alarmManager.cancel(intent)
        if (days.isEmpty()) return
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTime(days, hour, minute),
            intent,
        )
    }

    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Busca, desde ahora, el primer día elegido a la hora elegida. */
    private fun nextTime(days: Set<Int>, hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val candidate = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        repeat(8) {
            if (candidate.get(Calendar.DAY_OF_WEEK) in days && candidate.after(now)) {
                return candidate.timeInMillis
            }
            candidate.add(Calendar.DAY_OF_YEAR, 1)
        }
        return candidate.timeInMillis
    }
}