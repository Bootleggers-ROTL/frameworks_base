package com.android.systemui.theme.shishufied

import android.content.res.Resources
import com.android.internal.R
import com.android.systemui.monet.PureColorPaletteSpec

enum class PureColorPurity(val value: String) {
    LIGHT("LIGHT"), DARK("DARK"), BOTH("BOTH"), INHERIT("INHERIT");

    fun isPureIn(pureColorIsNightMode: Boolean): Boolean = when (this) {
        LIGHT -> !pureColorIsNightMode
        DARK -> pureColorIsNightMode
        BOTH, INHERIT -> true
    }

    companion object {
        fun parse(value: String?): PureColorPurity =
            entries.find { it.value == value } ?: INHERIT
    }
}

class PureColorSpecResolver(private val pureColorSettingsReader: PureColorSettingsReader) {

    fun resolve(
        pureColorResources: Resources,
        wallpaperSeedColor: Int,
    ): PureColorPaletteSpec {
        val pureColorAccentSource = pureColorSettingsReader.accentSource()
        // Set the PURE_COLOR preset if only it's already defined.
        val preset = if (pureColorAccentSource == PureColorAccentSource.PURE_COLOR_BUNDLE)
            pureColorSettingsReader.preset()
        else null

        val defaultAccent = hex(pureColorResources.getColor(
            com.android.internal.R.color.pure_color_accent, null))
        val pureColorSeedLight = when (pureColorAccentSource) {
            PureColorAccentSource.USER_COLOR ->
                pureColorSettingsReader.accentColor()?.takeIf { argbOrNull(it) != null }
                    ?: defaultAccent
            PureColorAccentSource.PURE_COLOR_BUNDLE ->
                preset?.pureColorAccent?.takeIf { argbOrNull(it) != null }
                    ?: defaultAccent
            PureColorAccentSource.WALLPAPER -> hex(wallpaperSeedColor)
        }
        val pureColorPurity = PureColorPurity.parse(
            pureColorSettingsReader.accentAffinity() ?: preset?.pureColorPurity)
        val pureColorTertiaryPurity = PureColorPurity.parse(
            pureColorSettingsReader.tertiaryAffinity() ?: preset?.pureColorTertiaryPurity)


        val pureColorTertiaryDerived = pureColorSettingsReader.tertiaryColor()?.takeIf { argbOrNull(it) != null }
            ?: preset?.pureColorTertiary?.takeIf { argbOrNull(it) != null }
            ?: derivePureColorTertiary(
                pureColorSeedLight,
                pureColorResources.getInteger(
                    com.android.internal.R.integer.pure_color_tertiary_hue_delta).toDouble(),
                0.65)

        val pureColorAccentAnchorTone = tone(pureColorSeedLight)
        val pureColorTertiaryAnchorTone = tone(pureColorTertiaryDerived)
        val pureColorAutoTone = 55.0

        val pureColorTonalGain = preset?.pureColorTonalGain?.toDoubleOrNull() ?: 1000.0
        val pureColorTonalHueShift = preset?.pureColorTonalHueShift?.toDoubleOrNull() ?: 0.0

        // Calculating the seed in case we don't have any of these params defined
        val pureColorTonalDrop = preset?.pureColorTonalDrop?.toDoubleOrNull()
            ?: (pureColorAccentAnchorTone - pureColorAutoTone)
        val pureColorTonalLift = preset?.pureColorTonalLift?.toDoubleOrNull()
            ?: (pureColorAutoTone - pureColorAccentAnchorTone)

        val pureColorTonal = Pair(
            pureColorTonalAccent(pureColorSeedLight, pureColorTonalHueShift, pureColorTonalGain / 100.0,
                    56.0, pureColorTonalDrop, pureColorTonalLift, false),
            pureColorTonalAccent(pureColorSeedLight, pureColorTonalHueShift, pureColorTonalGain / 100.0,
                    56.0, pureColorTonalDrop, pureColorTonalLift, true))
        val tonalLightHex = pureColorTonal.first
        val tonalDarkHex = pureColorTonal.second

        return PureColorPaletteSpec(
            argb(pureColorSeedLight),
            argb(pureColorSeedLight),
            argb(pureColorTertiaryDerived),
            wallpaperSeedColor,
            pureColorAccentAnchorTone,
            pureColorTertiaryAnchorTone,
            pureColorResources.getInteger(
                com.android.internal.R.integer.pure_color_tertiary_hue_delta).toDouble(),
            0.65,
            0.0,
            0,
            0.0,
        ).apply {
            pureColorPurityValue = pureColorPurity.value
            pureColorTertiaryPurityValue = pureColorTertiaryPurity.value
            tonalAccent = PureColorPaletteSpec.TonalAccentSpec(
                lightArgb = argb(tonalLightHex),
                darkArgb = argb(tonalDarkHex),
                lightTone = tone(tonalLightHex),
                darkTone = tone(tonalDarkHex),
            )
        }
    }
}
