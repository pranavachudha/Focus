package com.focusloop.app

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class FocusTileService : TileService() {

    override fun onStartListening() {
        update()
    }

    override fun onClick() {
        val i = Intent(this, MainActivity::class.java)
            .setAction(MainActivity.ACTION_TOGGLE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(
                    this, 12, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            startActivityAndCollapse(i)
        }
    }

    private fun update() {
        val tile = qsTile ?: return
        val s = FocusState.load(this)
        val now = System.currentTimeMillis()
        val running = s?.optBoolean("running", false) ?: false
        val endAt = s?.optLong("endAt", 0L) ?: 0L
        val live = running && endAt > now
        tile.label = "Focus"
        tile.state = if (live) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= 29) {
            tile.subtitle = if (live) FocusWidget.clock(endAt - now) + " left" else "Tap to start"
        }
        tile.updateTile()
    }

    companion object {
        fun refresh(ctx: Context) {
            try {
                TileService.requestListeningState(ctx, ComponentName(ctx, FocusTileService::class.java))
            } catch (_: Exception) { }
        }
    }
}
