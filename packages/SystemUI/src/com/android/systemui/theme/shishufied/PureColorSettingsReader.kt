package com.android.systemui.theme.shishufied

import org.json.JSONObject

class PureColorSettingsReader(private val readJson: () -> String?) {

    private fun pureColorKey(name: String): String? = try {
        val json = JSONObject(readJson() ?: "{}")
        val fullKey = "android.theme.customization.$name"
        if (json.isNull(fullKey)) null
        else json.optString(fullKey, "").takeIf { it.isNotEmpty() && it != "null" }
    } catch (e: Exception) {
        null
    }

    fun accentSource(): PureColorAccentSource = when (pureColorKey("pure_color_accent_source")) {
        "PURE_COLOR_BUNDLE" -> PureColorAccentSource.PURE_COLOR_BUNDLE
        "WALLPAPER" -> PureColorAccentSource.WALLPAPER
        else -> PureColorAccentSource.USER_COLOR
    }

    fun accentColor(): String? = pureColorKey("pure_color_accent_color")
    fun accentAffinity(): String? = pureColorKey("pure_color_accent_affinity")
    fun tertiaryColor(): String? = pureColorKey("pure_color_tertiary_color")
    fun tertiaryAffinity(): String? = pureColorKey("pure_color_tertiary_affinity")

    fun tonalGain(): String? = pureColorKey("pure_color_tonal_gain")
    fun tonalDrop(): String? = pureColorKey("pure_color_tonal_drop")
    fun tonalLift(): String? = pureColorKey("pure_color_tonal_lift")
    fun tonalHueShift(): String? = pureColorKey("pure_color_tonal_hue_shift")

    fun preset(): PureColorPreset? {
        val accent = accentColor() ?: return null
        return PureColorPreset(
            pureColorAccent = accent,
            pureColorPurity = accentAffinity(),
            pureColorTertiary = tertiaryColor(),
            pureColorTertiaryPurity = tertiaryAffinity(),
            pureColorTonalGain = tonalGain(),
            pureColorTonalDrop = tonalDrop(),
            pureColorTonalLift = tonalLift(),
            pureColorTonalHueShift = tonalHueShift(),
        )
    }
}

data class PureColorPreset(
    val pureColorAccent: String,
    val pureColorPurity: String?,
    val pureColorTertiary: String?,
    val pureColorTertiaryPurity: String?,
    val pureColorTonalGain: String?,
    val pureColorTonalDrop: String?,
    val pureColorTonalLift: String?,
    val pureColorTonalHueShift: String?,
)
