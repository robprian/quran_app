package com.quran.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ─── Extra neumorphic colors passed via CompositionLocal ──────────────────
data class NeuColors(
    val background: Color,
    val lightShadow: Color,
    val darkShadow: Color,
    val gold: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textHint: Color,
)

val LocalNeuColors = staticCompositionLocalOf {
    NeuColors(
        background   = NeuBackground,
        lightShadow  = NeuLightShadow,
        darkShadow   = NeuDarkShadow,
        gold         = IslamicGold,
        surface      = CardSurface,
        textPrimary  = TextPrimary,
        textSecondary = TextSecondary,
        textHint     = TextHint,
    )
}

private val LightColorScheme = lightColorScheme(
    primary          = IslamicGold,
    onPrimary        = Color.White,
    primaryContainer = IslamicGoldLight,
    onPrimaryContainer = TextPrimary,
    secondary        = NeuDarkShadow,
    onSecondary      = Color.White,
    background       = NeuBackground,
    surface          = NeuBackground,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    surfaceVariant   = CardSurface,
)

private val DarkColorScheme = darkColorScheme(
    primary          = NeuDarkGold,
    onPrimary        = NeuDarkBackground,
    primaryContainer = IslamicGoldDark,
    onPrimaryContainer = TextDarkPrimary,
    secondary        = NeuDarkLightShadow,
    onSecondary      = TextDarkPrimary,
    background       = NeuDarkBackground,
    surface          = NeuDarkBackground,
    onBackground     = TextDarkPrimary,
    onSurface        = TextDarkPrimary,
    surfaceVariant   = NeuDarkSurface,
)

@Composable
fun QuranAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val neuColors = if (darkTheme) {
        NeuColors(
            background    = NeuDarkBackground,
            lightShadow   = NeuDarkLightShadow,
            darkShadow    = NeuDarkDarkShadow,
            gold          = NeuDarkGold,
            surface       = NeuDarkSurface,
            textPrimary   = TextDarkPrimary,
            textSecondary = TextDarkSecondary,
            textHint      = TextDarkHint,
        )
    } else {
        NeuColors(
            background    = NeuBackground,
            lightShadow   = NeuLightShadow,
            darkShadow    = NeuDarkShadow,
            gold          = IslamicGold,
            surface       = CardSurface,
            textPrimary   = TextPrimary,
            textSecondary = TextSecondary,
            textHint      = TextHint,
        )
    }

    CompositionLocalProvider(LocalNeuColors provides neuColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = QuranTypography,
            content     = content
        )
    }
}

/** Shortcut to access neumorphic colors from any composable */
val MaterialTheme.neu: NeuColors
    @Composable get() = LocalNeuColors.current
