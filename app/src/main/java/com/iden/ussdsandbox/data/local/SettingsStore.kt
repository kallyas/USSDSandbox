package com.iden.ussdsandbox.data.local

import android.content.Context
import com.google.gson.Gson
import com.iden.ussdsandbox.domain.model.SimulatorSettings

/**
 * Persists the live [SimulatorSettings] (selected protocol, endpoint, identity
 * and interceptor knobs) so the tester's configuration survives app restarts and
 * doesn't have to be re-entered every session. Backed by SharedPreferences with
 * a single Gson-serialised blob.
 */
class SettingsStore(context: Context, private val gson: Gson) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Returns the last-saved settings, or sensible defaults on first run. */
    fun load(): SimulatorSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return SimulatorSettings()
        return runCatching { gson.fromJson(raw, SimulatorSettings::class.java) }
            .getOrNull() ?: SimulatorSettings()
    }

    fun save(settings: SimulatorSettings) {
        prefs.edit().putString(KEY_SETTINGS, gson.toJson(settings)).apply()
    }

    private companion object {
        const val PREFS = "ussd_simulator_settings"
        const val KEY_SETTINGS = "active_settings"
    }
}
