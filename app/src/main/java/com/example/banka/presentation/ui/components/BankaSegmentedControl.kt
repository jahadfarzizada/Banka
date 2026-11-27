package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.example.banka.presentation.ui.theme.BankaTheme

enum class BankaSegmentedStyle { Filled, Elevated }

@Composable
fun <T> BankaSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    style: BankaSegmentedStyle = BankaSegmentedStyle.Filled,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    val outerShape = if (compact) shapes.small else shapes.medium
    val innerShape = if (compact) shapes.extraSmall else shapes.small

    Row(
        modifier = modifier
            .clip(outerShape)
            .background(colors.surfaceContainer)
            .padding(if (compact) BankaTheme.spacing.xxs else BankaTheme.spacing.xs)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val (containerColor, contentColor) = when {
                !isSelected -> Color.Transparent to colors.secondary
                style == BankaSegmentedStyle.Filled -> colors.primaryContainer to colors.onPrimary
                else -> colors.surfaceContainerLowest to colors.onSurface
            }

            Box(
                modifier = Modifier
                    .then(if (compact) Modifier else Modifier.weight(1f))
                    .clip(innerShape)
                    .background(containerColor)
                    .selectable(
                        selected = isSelected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton
                    )
                    .padding(
                        horizontal = if (compact) BankaTheme.spacing.sm else BankaTheme.spacing.md,
                        vertical = if (compact) BankaTheme.spacing.xs else BankaTheme.spacing.sm
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(option),
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
            }
        }
    }
}