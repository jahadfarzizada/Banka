package com.example.banka.presentation.screen.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.banka.R
import com.example.banka.domain.model.Workspace
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaLogo
import com.example.banka.presentation.ui.format.toMonthYear
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow
import java.time.YearMonth

@Composable
fun HomeHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(top = BankaTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaLogo()
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun WorkspaceMonthBar(
    workspaceName: String,
    workspaces: List<Workspace>,
    currentWorkspaceId: Long?,
    month: YearMonth,
    onWorkspaceSelect: (Long) -> Unit,
    onManageWorkspaces: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = BankaTheme.spacing.xs, vertical = BankaTheme.spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WorkspaceSwitcher(
            workspaceName = workspaceName,
            workspaces = workspaces,
            currentWorkspaceId = currentWorkspaceId,
            onSelect = onWorkspaceSelect,
            onManage = onManageWorkspaces,
            modifier = Modifier.weight(1f, fill = false)
        )
        MonthChip(
            month = month,
            onClick = onMonthClick,
            modifier = Modifier.padding(end = BankaTheme.spacing.xs)
        )
    }
}

@Composable
private fun WorkspaceSwitcher(
    workspaceName: String,
    workspaces: List<Workspace>,
    currentWorkspaceId: Long?,
    onSelect: (Long) -> Unit,
    onManage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val switchLabel = stringResource(R.string.home_workspace_switch)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.DropdownList) { expanded = true }
                .semantics { contentDescription = switchLabel }
                .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(
                icon = painterResource(R.drawable.ic_domain),
                size = BankaTheme.sizes.workspaceIcon,
                iconSize = BankaTheme.sizes.iconXs,
                shape = MaterialTheme.shapes.small,
                containerColor = colors.surfaceContainerHighest,
                contentColor = colors.primary
            )
            Text(
                text = stringResource(R.string.home_workspace_label),
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondary
            )
            Text(
                text = workspaceName,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(BankaTheme.sizes.iconXs)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium
        ) {
            workspaces.forEach { workspace ->
                val isCurrent = workspace.id == currentWorkspaceId
                DropdownMenuItem(
                    text = {
                        Text(
                            text = workspace.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_domain),
                            contentDescription = null,
                            tint = if (isCurrent) colors.primaryContainer else colors.secondary
                        )
                    },
                    trailingIcon = if (isCurrent) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = colors.primaryContainer
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        if (!isCurrent) onSelect(workspace.id)
                    }
                )
            }
            HorizontalDivider(color = BankaTheme.colors.border)
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.home_workspace_manage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primaryContainer
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = null,
                        tint = colors.primaryContainer
                    )
                },
                onClick = {
                    expanded = false
                    onManage()
                }
            )
        }
    }
}

@Composable
private fun MonthChip(month: YearMonth, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .bankaShadow(BankaShadows.card, CircleShape)
            .clip(CircleShape)
            .background(colors.surfaceContainerLowest)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_calendar_month),
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(BankaTheme.sizes.iconXxs)
        )
        Text(
            text = month.toMonthYear(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
        Icon(
            painter = painterResource(R.drawable.ic_expand_more),
            contentDescription = null,
            tint = colors.outline,
            modifier = Modifier.size(BankaTheme.sizes.iconXxs)
        )
    }
}