package com.android.systemui.theme.shishufied

import android.content.res.Resources
import com.android.internal.R
import com.android.systemui.monet.PureColorPaletteSpec
import com.google.ux.material.libmonet.hct.Hct

object UIStyleSpecResolver {

    fun resolve(uiStyleResources: Resources): UIStyleSpec = UIStyleSpec(
        uiStyleLightColor = uiStyleResources.getColor(
            R.color.uistyle_color_light, null),
        uiStyleDarkColor = uiStyleResources.getColor(
            R.color.uistyle_color_dark, null),
        uiStyleColorProfile = UIStyleColorProfile.fromValue(
            uiStyleResources.getInteger(R.integer.uistyle_color_profile)),
    )

    /**
     * Resuelve el estilo desde el APK del RRO elegido. Mientras ese overlay no esta habilitado,
     * [Resources] solo entrega el valor por defecto del framework (perfil DISABLED), asi que el
     * estilo se aplicaria recien en el siguiente reevaluate. Leer el paquete del RRO permite
     * aplicarlo en la misma escritura del picker.
     */
    fun resolve(uiStyleResources: Resources, packageName: String): UIStyleSpec {
        fun colorId(name: String): Int =
            uiStyleResources.getIdentifier(name, "color", packageName)
        fun integerId(name: String): Int =
            uiStyleResources.getIdentifier(name, "integer", packageName)

        val lightId = colorId("uistyle_color_light")
        val darkId = colorId("uistyle_color_dark")
        val alphaId = integerId("uistyle_surface_alpha")
        val hasCustomAlpha = alphaId != 0 && uiStyleResources.getInteger(alphaId) < 255
        if (lightId == 0 && darkId == 0) {
            if (!hasCustomAlpha) {
                // No es un overlay ESTAILO; el framework deja el perfil en DISABLED.
                return resolve(Resources.getSystem())
            }
            val profileId = integerId("uistyle_color_profile")
            val profile = if (profileId != 0) {
                UIStyleColorProfile.fromValue(uiStyleResources.getInteger(profileId))
            } else {
                UIStyleColorProfile.BOTH
            }
            return UIStyleSpec(
                uiStyleLightColor = 0,
                uiStyleDarkColor = 0,
                uiStyleColorProfile = profile,
            )
        }
        val light = if (lightId != 0) uiStyleResources.getColor(lightId, null) else 0
        val dark = if (darkId != 0) uiStyleResources.getColor(darkId, null) else 0
        val profileId = integerId("uistyle_color_profile")
        val profile =
            if (profileId != 0) {
                UIStyleColorProfile.fromValue(uiStyleResources.getInteger(profileId))
            } else {
                when {
                    lightId != 0 && darkId != 0 -> UIStyleColorProfile.BOTH
                    darkId != 0 -> UIStyleColorProfile.DARK_ONLY
                    else -> UIStyleColorProfile.LIGHT_ONLY
                }
            }
        return UIStyleSpec(
            // Mismo fallback que UIStyleOption: si falta un modo, se usa el otro.
            uiStyleLightColor = if (light != 0) light else dark,
            uiStyleDarkColor = if (dark != 0) dark else light,
            uiStyleColorProfile = profile,
        )
    }

    fun resolveContrastLevel(uiStyleResources: Resources, packageName: String): Int {
        val contrastId =
            uiStyleResources.getIdentifier("uistyle_contrast_level", "integer", packageName)
        return if (contrastId != 0) {
            uiStyleResources.getInteger(contrastId)
        } else {
            Resources.getSystem().getInteger(R.integer.uistyle_contrast_level)
        }
    }

    fun resolveSurfaceAlpha(uiStyleResources: Resources, packageName: String): Int {
        val alphaId =
            uiStyleResources.getIdentifier("uistyle_surface_alpha", "integer", packageName)
        val rawAlpha = if (alphaId != 0) {
            uiStyleResources.getInteger(alphaId)
        } else {
            Resources.getSystem().getInteger(R.integer.uistyle_surface_alpha)
        }
        return rawAlpha.coerceIn(0, 255)
    }

    fun injectNeutralSeed(
        uiStyleResources: Resources,
        pureColorSpec: PureColorPaletteSpec,
        uiStyleIsNightMode: Boolean,
    ): PureColorPaletteSpec = injectNeutralSeed(
        resolve(uiStyleResources), pureColorSpec, uiStyleIsNightMode)

    fun injectNeutralSeed(
        uiStyleResources: Resources,
        packageName: String,
        pureColorSpec: PureColorPaletteSpec,
        uiStyleIsNightMode: Boolean,
    ): PureColorPaletteSpec = injectNeutralSeed(
        resolve(uiStyleResources, packageName), pureColorSpec, uiStyleIsNightMode)

    private fun injectNeutralSeed(
        spec: UIStyleSpec,
        pureColorSpec: PureColorPaletteSpec,
        uiStyleIsNightMode: Boolean,
    ): PureColorPaletteSpec {
        if (!spec.uiStyleColorProfile.usesUIStyleIn(uiStyleIsNightMode)) {
            return pureColorSpec
        }
        val uiStyleNeutral = if (uiStyleIsNightMode) {
            spec.uiStyleDarkColor
        } else {
            spec.uiStyleLightColor
        }
        if (uiStyleNeutral == 0) {
            // Transparency-only ESTAILO: keep Monet/BOALS neutral surfaces untouched.
            return pureColorSpec
        }
        return pureColorSpec.withNeutralSeed(
            uiStyleNeutral,
            Hct.fromInt(uiStyleNeutral).chroma,
            uiStyleNeutral,
        )
    }
}