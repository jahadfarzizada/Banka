package com.example.banka.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalBankaColors = staticCompositionLocalOf { BankaLightColors }
private val LocalBankaTypography = staticCompositionLocalOf { BankaExtendedTypography }
private val LocalBankaSpacing = staticCompositionLocalOf { BankaSpacing() }
private val LocalBankaSizes = staticCompositionLocalOf { BankaSizes() }

@Composable
fun BankaTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalBankaColors provides BankaLightColors,
        LocalBankaTypography provides BankaExtendedTypography,
        LocalBankaSpacing provides BankaSpacing(),
        LocalBankaSizes provides BankaSizes()
    ) {
        MaterialTheme(
            colorScheme = BankaLightColorScheme,
            typography = BankaMaterialTypography,
            shapes = BankaShapes,
            content = content
        )
    }
}

object BankaTheme {
    val colors: BankaColors
        @Composable @ReadOnlyComposable get() = LocalBankaColors.current

    val typography: BankaTypography
        @Composable @ReadOnlyComposable get() = LocalBankaTypography.current

    val spacing: BankaSpacing
        @Composable @ReadOnlyComposable get() = LocalBankaSpacing.current

    val sizes: BankaSizes
        @Composable @ReadOnlyComposable get() = LocalBankaSizes.current
}