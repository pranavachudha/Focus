package com.focusloop.app

import android.content.Context
import org.json.JSONObject

/** The timer snapshot the web app pushes to Android, read by the widget and the quick tile. */
object FocusState {
    private const val PREFS = "focus_state"

    fun save(ctx: Context, json: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("json", json).apply()
    }

    fun load(ctx: Context): JSONObject? = try {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("json", null)
        if (raw == null) null else JSONObject(raw)
    } catch (_: Exception) {
        null
    }
}
