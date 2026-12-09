package com.ekoehler.expressivecutout.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * Fallback de backdropBlur para compileSdk < 37. Pinta el color semitransparente
 * en lugar del cristal esmerilado. Mantiene la firma original.
 */
fun Modifier.backdropBlur(color: Color, radius: Dp): Modifier {
    return drawWithCache {
        onDrawBehind {
            drawRect(color)
        }
    }
}

/**
 * Stub: en este build no existe la API 37.2 necesaria para el blur real,
 * así que siempre devolvemos false y todos los llamadores usan sus fallbacks.
 */
internal fun supportsBackdropBlur(): Boolean = false