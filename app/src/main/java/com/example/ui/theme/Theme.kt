package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SofraLightColorScheme = lightColorScheme(
    primary = SofraTerracotta,
    onPrimary = Color.White,
    primaryContainer = SofraTerracottaSoft,
    onPrimaryContainer = SofraTerracottaDark,
    secondary = SofraOlive,
    onSecondary = Color.White,
    secondaryContainer = SofraOliveSoft,
    onSecondaryContainer = SofraOliveDeep,
    tertiary = SofraGold,
    onTertiary = Color.White,
    tertiaryContainer = SofraGoldSoft,
    onTertiaryContainer = SofraInk,
    background = SofraCream,
    onBackground = SofraInk,
    surface = SofraCard,
    onSurface = SofraInk,
    surfaceVariant = SofraSand,
    onSurfaceVariant = SofraSlate,
    outline = SofraSandDark,
    outlineVariant = SofraSandDark,
    error = SofraError,
    onError = Color.White,
    errorContainer = SofraErrorSoft,
    onErrorContainer = SofraError
)

private val SofraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SofraTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SofraLightColorScheme,
            typography = SofraTypography,
            shapes = SofraShapes,
            content = content
        )
    }
}
