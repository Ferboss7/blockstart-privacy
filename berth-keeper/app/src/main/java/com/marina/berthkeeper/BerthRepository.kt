package com.marina.berthkeeper

import android.content.Context

/**
 * Persists the current berth code so it survives restarts, screen timeouts and reboots.
 *
 * SharedPreferences is used deliberately over DataStore: the read is synchronous, so at cold
 * start we can decide the initial screen (keypad vs. display) with no flicker.
 */
class BerthRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): String = prefs.getString(KEY_CODE, "").orEmpty()

    fun save(code: String) {
        prefs.edit().putString(KEY_CODE, code).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_CODE).apply()
    }

    private companion object {
        const val PREFS = "berth_keeper_prefs"
        const val KEY_CODE = "berth_code"
    }
}
