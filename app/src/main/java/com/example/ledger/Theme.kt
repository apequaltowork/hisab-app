package com.example.ledger

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

class Seeds(val pri: Long, val onPri: Long, val pc: Long, val onPc: Long, val bg: Long, val card: Long)
class Palette(val name: String, val light: Seeds, val dark: Seeds)

val Palettes = listOf(
    Palette(
        "Teal",
        Seeds(0xFF0F766E, 0xFFFFFFFF, 0xFFCCEBE6, 0xFF00201D, 0xFFF4F7F6, 0xFFFFFFFF),
        Seeds(0xFF4FD1C5, 0xFF003732, 0xFF004F49, 0xFFB2F0E8, 0xFF0F1413, 0xFF182020)
    ),
    Palette(
        "Indigo",
        Seeds(0xFF4338CA, 0xFFFFFFFF, 0xFFE0E7FF, 0xFF1E1B4B, 0xFFF5F5FB, 0xFFFFFFFF),
        Seeds(0xFFA5B4FC, 0xFF1E1B4B, 0xFF312E81, 0xFFE0E7FF, 0xFF101019, 0xFF1A1A26)
    ),
    Palette(
        "Forest",
        Seeds(0xFF166534, 0xFFFFFFFF, 0xFFDCFCE7, 0xFF052E16, 0xFFF3F8F3, 0xFFFFFFFF),
        Seeds(0xFF86EFAC, 0xFF052E16, 0xFF14532D, 0xFFDCFCE7, 0xFF0E1410, 0xFF172019)
    ),
    Palette(
        "Amber",
        Seeds(0xFFB45309, 0xFFFFFFFF, 0xFFFEF3C7, 0xFF451A03, 0xFFFBF7F0, 0xFFFFFFFF),
        Seeds(0xFFFBBF24, 0xFF451A03, 0xFF78350F, 0xFFFEF3C7, 0xFF17130D, 0xFF221C13)
    ),
    Palette(
        "Plum",
        Seeds(0xFF86198F, 0xFFFFFFFF, 0xFFFAE8FF, 0xFF4A044E, 0xFFFAF5FB, 0xFFFFFFFF),
        Seeds(0xFFF0ABFC, 0xFF4A044E, 0xFF701A75, 0xFFFAE8FF, 0xFF150F16, 0xFF211822)
    ),
    Palette(
        "Slate",
        Seeds(0xFF1E293B, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF0F172A, 0xFFF4F6F8, 0xFFFFFFFF),
        Seeds(0xFFCBD5E1, 0xFF0F172A, 0xFF334155, 0xFFE2E8F0, 0xFF0F1318, 0xFF1A2029)
    )
)

/** Red = I owe, green = I will receive. These two never change with the theme. */
@Immutable
class Pal(val pay: Color, val get: Color)

val LocalPal = staticCompositionLocalOf { Pal(Color(0xFFB91C1C), Color(0xFF15803D)) }
val LocalHide = staticCompositionLocalOf { false }

/** True when the phone's animations are switched off (Developer options / "Remove animations"). */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Logo orange: bright on dark backgrounds, deeper on light ones so it stays readable. */
val BrandOrange = Color(0xFFF5A524)
val BrandOrangeDeep = Color(0xFFD9820B)

@Composable
fun resolveDark(mode: Int): Boolean = when (mode) {
    1 -> false
    2 -> true
    else -> isSystemInDarkTheme()
}

private fun buildScheme(s: Seeds, dark: Boolean, pay: Color): ColorScheme {
    val tx = if (dark) Color(0xFFE1E8E6) else Color(0xFF161C1B)
    val tx2 = if (dark) Color(0xFFA9B6B3) else Color(0xFF55615F)
    val ol = if (dark) Color(0xFF3A4745) else Color(0xFFD0DAD8)
    val bg = Color(s.bg)
    val card = Color(s.card)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = Color(s.pri),
        onPrimary = Color(s.onPri),
        primaryContainer = Color(s.pc),
        onPrimaryContainer = Color(s.onPc),
        secondaryContainer = Color(s.pc),
        onSecondaryContainer = Color(s.onPc),
        background = bg,
        onBackground = tx,
        surface = card,
        onSurface = tx,
        onSurfaceVariant = tx2,
        surfaceVariant = tx.copy(alpha = 0.08f).compositeOver(bg),
        outline = ol,
        outlineVariant = ol,
        error = pay,
        surfaceContainerLowest = card,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = card,
        surfaceContainerHighest = card
    )
}

@Composable
fun HisabTheme(settings: Settings, content: @Composable () -> Unit) {
    val dark = resolveDark(settings.mode)
    val palette = Palettes[settings.theme.coerceIn(0, Palettes.lastIndex)]
    val seeds = if (dark) palette.dark else palette.light
    val pal = Pal(
        pay = if (dark) Color(0xFFFF8A80) else Color(0xFFB91C1C),
        get = if (dark) Color(0xFF7DDB9A) else Color(0xFF15803D)
    )
    CompositionLocalProvider(
        LocalPal provides pal,
        LocalHide provides settings.hide,
        LocalStr provides strings(settings.lang)
    ) {
        MaterialTheme(colorScheme = buildScheme(seeds, dark, pal.pay), content = content)
    }
}
