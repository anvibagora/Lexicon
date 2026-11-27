package com.lexicon.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SurfaceVariant = Color(0xFFF5EEE7)

private val LexiconColorScheme = lightColorScheme(
    primary              = Olive,
    onPrimary            = Cream,
    primaryContainer     = Sage,
    onPrimaryContainer   = Ink,
    secondary            = Coral,
    onSecondary          = Cream,
    secondaryContainer   = Lilac,
    onSecondaryContainer = Ink,
    tertiary             = Ember,
    onTertiary           = Cream,
    background           = Cream,
    onBackground         = Ink,
    surface              = Cream,
    onSurface            = Ink,
    surfaceVariant       = SurfaceVariant,
    onSurfaceVariant     = InkLight,
    outline              = Sage,
    error                = Coral
)

@Composable
fun LexiconTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LexiconColorScheme,
        typography  = LexiconTypography,
        content     = content
    )
}
