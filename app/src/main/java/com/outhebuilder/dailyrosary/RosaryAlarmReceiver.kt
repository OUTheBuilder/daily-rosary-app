package com.outhebuilder.dailyrosary

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class RosaryAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(MainActivity.KEY_SCHEDULED, false)) return

        schedule(context, prefs.getInt(MainActivity.KEY_HOUR, 8), prefs.getInt(MainActivity.KEY_MINUTE, 0))
        val playIntent = Intent(context, RosaryPlaybackService::class.java).apply {
            action = RosaryPlaybackService.ACTION_PLAY
            putExtra(
                RosaryPlaybackService.EXTRA_VOICE_NAME,
                prefs.getString(MainActivity.KEY_VOICE, null)
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(playIntent)
        else context.startService(playIntent)
    }

    companion object {
        private const val REQUEST_CODE = 4107

        fun schedule(context: Context, hour: Int, minute: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = pendingIntent(context)
            val next = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pendingIntent)
            } else {
                // Android may defer inexact alarms to save battery when exact-alarm access is unavailable.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pendingIntent)
            }
        }

        fun cancel(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent(context))
            context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(MainActivity.KEY_SCHEDULED, false).apply()
        }

        private fun pendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, RosaryAlarmReceiver::class.java)
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(MainActivity.KEY_SCHEDULED, false)) {
            RosaryAlarmReceiver.schedule(
                context,
                prefs.getInt(MainActivity.KEY_HOUR, 8),
                prefs.getInt(MainActivity.KEY_MINUTE, 0)
            )
        }
    }
}
