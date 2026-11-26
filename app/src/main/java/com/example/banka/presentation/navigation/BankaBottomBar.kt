package com.example.banka.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow

@Composable
fun BankaBottomBar(
    selected: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.large.copy(
        bottomStart = CornerSize(0),
        bottomEnd = CornerSize(0)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .bankaShadow(BankaShadows.floating, shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.sm)
            .selectableGroup()
    ) {
        TopLevelDestination.entries.forEach { destination ->
            BankaBottomBarItem(
                label = stringResource(destination.labelRes),
                icon = painterResource(destination.iconRes),
                selected = destination == selected,
                onClick = { onSelect(destination) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BankaBottomBarItem(
    label: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.secondary,
        label = "navContent"
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer.copy(alpha = 0.1f) else Color.Transparent,
        label = "navIndicator"
    )

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(vertical = BankaTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
    ) {
        Box(
            modifier = Modifier
                .size(BankaTheme.sizes.navIndicatorWidth, BankaTheme.sizes.navIndicatorHeight)
                .clip(CircleShape)
                .background(indicatorColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor
        )
    }
}

@Preview(name = "Alt menyu", showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun BankaBottomBarPreview() {
    BankaTheme {
        BankaBottomBar(selected = TopLevelDestination.Home, onSelect = {})
    }
}