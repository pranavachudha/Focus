package com.focusloop.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object Alarm {
    const val CHANNEL = "focusloop_alarm"
    const val NOTIF_ID = 1

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) != null) return
        val channel = NotificationChannel(CHANNEL, "Session alerts", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Sounds when a focus session or break ends"
            enableVibration(true)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
        }
        nm.createNotificationChannel(channel)
    }

    private fun receiverIntent(ctx: Context) = Intent(ctx, AlarmReceiver::class.java)

    fun schedule(ctx: Context, endAt: Long, title: String, text: String) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val fire = PendingIntent.getBroadcast(
            ctx, 1,
            receiverIntent(ctx).putExtra("title", title).putExtra("text", text),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val show = PendingIntent.getActivity(
            ctx, 2, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        // setAlarmClock fires on time even in Doze and needs no special permission.
        am.setAlarmClock(AlarmManager.AlarmClockInfo(endAt, show), fire)
    }

    fun cancel(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        PendingIntent.getBroadcast(
            ctx, 1, receiverIntent(ctx),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let {
            am.cancel(it)
            it.cancel()
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(ctx: Context, intent: Intent) {
        try {
            FocusWidget.refresh(ctx)
            FocusTileService.refresh(ctx)
        } catch (_: Exception) { }
        // The web app plays its own sound when it is on screen.
        if (MainActivity.inForeground) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        Alarm.ensureChannel(ctx)
        val open = PendingIntent.getActivity(
            ctx, 3, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, Alarm.CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(intent.getStringExtra("title") ?: "Focus")
            .setContentText(intent.getStringExtra("text") ?: "")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(Alarm.NOTIF_ID, n)
    }
}
