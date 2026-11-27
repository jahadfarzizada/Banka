package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.banka.R
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun WorkspaceBadge(name: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(BankaTheme.spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BankaIconBadge(
                    icon = painterResource(R.drawable.ic_roofing),
                    size = BankaTheme.sizes.iconBox,
                    iconSize = BankaTheme.sizes.navIcon,
                    shape = MaterialTheme.shapes.small
                )
                Column {
                    Text(
                        text = stringResource(R.string.new_expense_workspace),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondary
                    )
                    Text(text = name, style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surfaceContainer)
                    .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(BankaTheme.sizes.dot)
                        .clip(CircleShape)
                        .background(colors.primaryContainer)
                )
                Text(
                    text = stringResource(R.string.new_expense_active),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}
