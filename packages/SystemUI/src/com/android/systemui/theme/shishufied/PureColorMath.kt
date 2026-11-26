package com.android.systemui.theme.shishufied

import com.google.ux.material.libmonet.hct.Hct

fun argb(hexColor: String): Int {
    val normalized = if (hexColor.startsWith("#")) hexColor else "#$hexColor"
    return android.graphics.Color.parseColor(normalized)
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

/** Sets the tone by keeping H and C; the offset is coming from the defined resource. */
fun adaptTone(hexColor: String, targetTone: Double): String {
    val hct = Hct.fromInt(argb(hexColor))
    return hex(Hct.from(hct.hue, hct.chroma, targetTone).toInt())
}

/** Derived tertiary seed by using H+delta, C×factor, T50. */
fun derivePureColorTertiary(
    accentColor: String,
    hueDelta: Double,
    chromaFactor: Double,
): String = hctWith(accentColor, hueDelta, chromaFactor, 50.0)

/** shade = 1000 - 10 × tone. */
fun naturalShade(hexColor: String): Int =
    (1000 - 10 * tone(hexColor)).toInt()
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
