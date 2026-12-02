package com.android.systemui.theme.shishufied

import com.google.ux.material.libmonet.hct.Hct

fun argbOrNull(hexColor: String?): Int? {
    if (hexColor.isNullOrBlank() || hexColor == "null") return null
    val normalized = if (hexColor.startsWith("#")) hexColor else "#$hexColor"
    return runCatching { android.graphics.Color.parseColor(normalized) }.getOrNull()
}

fun argb(hexColor: String): Int {
    return argbOrNull(hexColor)
        ?: throw IllegalArgumentException("Invalid PURE_COLOR color: $hexColor")
}

fun hex(argbColor: Int): String =
    String.format("#%06X", 0xFFFFFF and argbColor).lowercase()

fun tone(hexColor: String): Double =
    Hct.fromInt(argb(hexColor)).tone

fun hctWith(hexColor: String, hueDelta: Double, chromaFactor: Double, tone: Double): String {
    val hct = Hct.fromInt(argb(hexColor))
    val h = ((hct.hue + hueDelta) % 360 + 360) % 360
    return hex(Hct.from(h, hct.chroma * chromaFactor, tone).toInt())
}

/** Derived tertiary seed by using H+delta, C×factor, T50. */
fun derivePureColorTertiary(
    accentColor: String,
    hueDelta: Double,
    chromaFactor: Double,
): String = hctWith(accentColor, hueDelta, chromaFactor, 50.0)

/** Tonal accent: keeps H, shortens C and move T according to the ui mode. */
fun pureColorTonalAccent(
    accentColor: String,
    hueShift: Double,
    chromaGain: Double,
    chromaCap: Double,
    lightToneDrop: Double,
    darkToneLift: Double,
    isDark: Boolean,
): String {
    val hct = Hct.fromInt(argb(accentColor))
    val h = ((hct.hue + hueShift) % 360 + 360) % 360
    val c = minOf(hct.chroma * chromaGain, chromaCap)
    val t = if (isDark) {
        minOf(maxOf(hct.tone + darkToneLift, 68.0), 88.0)
    } else {
        maxOf(minOf(hct.tone - lightToneDrop, 82.0), 40.0)
    }
    return hex(Hct.from(h, c, t).toInt())
}
