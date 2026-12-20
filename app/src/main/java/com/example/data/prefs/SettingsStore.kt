package com.example.data.prefs

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

data class AppSettings(
    val currency: String = "CUP",
    val defaultUnit: String = "m", // "m" or "cm"
    val defaultWastePercent: Double = 10.0,
    val defaultBlockLengthCm: Double = 40.0,
    val defaultBlockHeightCm: Double = 20.0,
    val defaultBlockThicknessCm: Double = 15.0,
    val defaultCementBagPrice: Double = 0.0,
    val defaultSandM3Price: Double = 0.0,
    val defaultBlockPrice: Double = 0.0,
    val defaultTilePrice: Double = 0.0,
    val defaultPaintLiterPrice: Double = 0.0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sampleDataSeeded: Boolean = false
)

class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("construyeia_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val themeStr = prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        val theme = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        return AppSettings(
            currency = prefs.getString("currency", "CUP") ?: "CUP",
            defaultUnit = prefs.getString("default_unit", "m") ?: "m",
            defaultWastePercent = prefs.getFloat("waste_percent", 10f).toDouble(),
            defaultBlockLengthCm = prefs.getFloat("block_len_cm", 40f).toDouble(),
            defaultBlockHeightCm = prefs.getFloat("block_h_cm", 20f).toDouble(),
            defaultBlockThicknessCm = prefs.getFloat("block_t_cm", 15f).toDouble(),
            defaultCementBagPrice = prefs.getFloat("price_cement", 0f).toDouble(),
            defaultSandM3Price = prefs.getFloat("price_sand", 0f).toDouble(),
            defaultBlockPrice = prefs.getFloat("price_block", 0f).toDouble(),
            defaultTilePrice = prefs.getFloat("price_tile", 0f).toDouble(),
            defaultPaintLiterPrice = prefs.getFloat("price_paint", 0f).toDouble(),
            themeMode = theme,
            sampleDataSeeded = prefs.getBoolean("sample_seeded", false)
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        prefs.edit()
            .putString("currency", updated.currency.trim().ifEmpty { "CUP" })
            .putString("default_unit", if (updated.defaultUnit == "cm") "cm" else "m")
            .putFloat("waste_percent", updated.defaultWastePercent.coerceIn(0.0, 50.0).toFloat())
            .putFloat("block_len_cm", updated.defaultBlockLengthCm.coerceIn(10.0, 100.0).toFloat())
            .putFloat("block_h_cm", updated.defaultBlockHeightCm.coerceIn(5.0, 60.0).toFloat())
            .putFloat("block_t_cm", updated.defaultBlockThicknessCm.coerceIn(5.0, 40.0).toFloat())
            .putFloat("price_cement", updated.defaultCementBagPrice.coerceAtLeast(0.0).toFloat())
            .putFloat("price_sand", updated.defaultSandM3Price.coerceAtLeast(0.0).toFloat())
            .putFloat("price_block", updated.defaultBlockPrice.coerceAtLeast(0.0).toFloat())
            .putFloat("price_tile", updated.defaultTilePrice.coerceAtLeast(0.0).toFloat())
            .putFloat("price_paint", updated.defaultPaintLiterPrice.coerceAtLeast(0.0).toFloat())
            .putString("theme_mode", updated.themeMode.name)
            .putBoolean("sample_seeded", updated.sampleDataSeeded)
            .apply()
        _settings.value = updated
    }

    fun markSampleSeeded() {
        update { it.copy(sampleDataSeeded = true) }
    }
}
