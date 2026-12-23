package com.focusloop.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FocusWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        for (id in appWidgetIds) appWidgetManager.updateAppWidget(id, views)
    }

    companion object {
        /** Redraw every Focus widget on the home screen from the latest snapshot. */
        fun refresh(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, FocusWidget::class.java))
            if (ids.isEmpty()) return
            val views = build(ctx)
            for (id in ids) mgr.updateAppWidget(id, views)
        }

        fun clock(ms: Long): String {
            val s = (ms + 999) / 1000
            val h = s / 3600
            val m = (s % 3600) / 60
            val sec = s % 60
            return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, sec)
            else String.format(Locale.US, "%02d:%02d", m, sec)
        }

        private fun mins(m: Int): String {
            val h = m / 60
            val r = m % 60
            return if (h > 0) String.format(Locale.US, "%dh %02dm", h, r) else "${r}m"
        }

        private fun pending(ctx: Context, code: Int, toggle: Boolean): PendingIntent {
            val i = Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (toggle) i.action = MainActivity.ACTION_TOGGLE
            return PendingIntent.getActivity(
                ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun build(ctx: Context): RemoteViews {
            val s = FocusState.load(ctx)
            val rv = RemoteViews(ctx.packageName, R.layout.widget_focus)
            val now = System.currentTimeMillis()

            val running = s?.optBoolean("running", false) ?: false
            val endAt = s?.optLong("endAt", 0L) ?: 0L
            val finished = running && endAt <= now
            val live = running && !finished
            val phase = s?.optString("phase", "work") ?: "work"
            val remaining = s?.optLong("remaining", 25L * 60000L) ?: 25L * 60000L
            val label = s?.optString("label", "Focus") ?: "Focus"
            val goal = s?.optInt("goal", 0) ?: 0
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val today = if (s != null && s.optString("day") == todayKey) s.optInt("today", 0) else 0

            val phaseName = when (phase) {
                "short" -> "Short break"
                "long" -> "Long break"
                else -> "Focus"
            }
            rv.setTextViewText(R.id.w_label, if (phase == "work") "$label · $phaseName" else phaseName)
            if (phase == "work") {
                try {
                    rv.setTextColor(R.id.w_label, Color.parseColor(s?.optString("color", "") ?: ""))
                } catch (_: Exception) { }
            }

            if (live) {
                rv.setViewVisibility(R.id.w_chrono, View.VISIBLE)
                rv.setViewVisibility(R.id.w_time, View.GONE)
                rv.setChronometerCountDown(R.id.w_chrono, true)
                rv.setChronometer(R.id.w_chrono, SystemClock.elapsedRealtime() + (endAt - now), null, true)
            } else {
                rv.setViewVisibility(R.id.w_chrono, View.GONE)
                rv.setViewVisibility(R.id.w_time, View.VISIBLE)
                rv.setTextViewText(R.id.w_time, if (finished) "Done" else clock(remaining))
            }
            rv.setImageViewResource(R.id.w_btn, if (live) R.drawable.ic_widget_pause else R.drawable.ic_widget_play)

            if (goal > 0) {
                rv.setViewVisibility(R.id.w_prog, View.VISIBLE)
                rv.setProgressBar(R.id.w_prog, goal, minOf(today, goal), false)
                rv.setTextViewText(R.id.w_goal, "${mins(today)} / ${mins(goal)} today")
            } else {
                rv.setViewVisibility(R.id.w_prog, View.GONE)
                rv.setTextViewText(R.id.w_goal, "${mins(today)} focused today")
            }

            // Tapping the widget opens Focus. The round button also starts or pauses the timer,
            // except after a session ended in the background, when the app has to catch up first.
            rv.setOnClickPendingIntent(R.id.w_root, pending(ctx, 10, false))
            rv.setOnClickPendingIntent(R.id.w_btn, pending(ctx, 11, s != null && !finished))
            return rv
        }
    }
}
