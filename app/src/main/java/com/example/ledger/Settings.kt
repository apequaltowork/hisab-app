package com.example.ledger

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** theme = index into Palettes, mode: 0 = system, 1 = light, 2 = dark */
data class Settings(
    val theme: Int = 1,
    val mode: Int = 0,
    val hide: Boolean = false,
    val name: String = "Me"
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("hisab_settings", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        Settings(
            theme = prefs.getInt("theme", 1),
            mode = prefs.getInt("mode", 0),
            hide = prefs.getBoolean("hide", false),
            name = prefs.getString("name", "Me") ?: "Me"
        )
    )
    val state: StateFlow<Settings> = _state

    fun update(change: (Settings) -> Settings) {
        val n = change(_state.value)
        _state.value = n
        prefs.edit()
            .putInt("theme", n.theme)
            .putInt("mode", n.mode)
            .putBoolean("hide", n.hide)
            .putString("name", n.name)
            .apply()
    }
}
