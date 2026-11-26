package com.example.banka.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val BankaLightColorScheme = lightColorScheme(
    primary = Color(0xFF002D16),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF004625),
    onPrimaryContainer = Color(0xFF77B489),
    inversePrimary = Color(0xFF96D5A8),
    secondary = Color(0xFF5C5F5B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE1E3DE),
    onSecondaryContainer = Color(0xFF626561),
    tertiary = Color(0xFF1F2820),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF353E35),
    onTertiaryContainer = Color(0xFF9FA99E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF7FAF5),
    onBackground = Color(0xFF181C1A),
    surface = Color(0xFFF7FAF5),
    onSurface = Color(0xFF181C1A),
    surfaceVariant = Color(0xFFE0E3DF),
    onSurfaceVariant = Color(0xFF404941),
    surfaceTint = Color(0xFF2E6A45),
    inverseSurface = Color(0xFF2D312E),
    inverseOnSurface = Color(0xFFEFF2ED),
    outline = Color(0xFF707971),
    outlineVariant = Color(0xFFC0C9BF),
    surfaceBright = Color(0xFFF7FAF5),
    surfaceDim = Color(0xFFD8DBD6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4EF),
    surfaceContainer = Color(0xFFECEFEA),
    surfaceContainerHigh = Color(0xFFE6E9E4),
    surfaceContainerHighest = Color(0xFFE0E3DF),
    primaryFixed = Color(0xFFB1F1C2),
    primaryFixedDim = Color(0xFF96D5A8),
    onPrimaryFixed = Color(0xFF00210F),
    onPrimaryFixedVariant = Color(0xFF11512F),
    secondaryFixed = Color(0xFFE1E3DE),
    secondaryFixedDim = Color(0xFFC5C7C2),
    onSecondaryFixed = Color(0xFF191C19),
    onSecondaryFixedVariant = Color(0xFF454744),
    tertiaryFixed = Color(0xFFDBE5D9),
    tertiaryFixedDim = Color(0xFFBFC9BD),
    onTertiaryFixed = Color(0xFF151E16),
    onTertiaryFixedVariant = Color(0xFF404940)
)

@Immutable
data class BankaColors(
    val border: Color,
    val primaryPressed: Color,
    val success: Color,
    val iconContainer: Color
)

internal val BankaLightColors = BankaColors(
    border = Color(0xFFE8EFE5),
    primaryPressed = Color(0xFF00321A),
    success = Color(0xFF1D7C4D),
    iconContainer = Color(0xFFB1F1C2).copy(alpha = 0.3f)
)