package com.example.banka.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Immutable
data class BankaShadow(
    val ambient: Shadow,
    val key: Shadow
)

internal object BankaShadows {
    val card = BankaShadow(
        ambient = Shadow(
            radius = 20.dp,
            color = Color(0x0A004625),
            spread = (-2).dp,
            offset = DpOffset(0.dp, 4.dp)
        ),
        key = Shadow(
            radius = 6.dp,
            color = Color(0x081A1D1A),
            spread = (-1).dp,
            offset = DpOffset(0.dp, 2.dp)
        )
    )

    val floating = BankaShadow(
        ambient = Shadow(
            radius = 32.dp,
            color = Color(0x14004625),
            spread = (-4).dp,
            offset = DpOffset(0.dp, 12.dp)
        ),
        key = Shadow(
            radius = 12.dp,
            color = Color(0x0A1A1D1A),
            spread = (-2).dp,
            offset = DpOffset(0.dp, 4.dp)
        )
    )
}

fun Modifier.bankaShadow(shadow: BankaShadow, shape: Shape): Modifier =
    dropShadow(shape, shadow.ambient).dropShadow(shape, shadow.key)