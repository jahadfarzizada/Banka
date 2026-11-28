package com.example.banka.presentation.screen.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.banka.R
import com.example.banka.domain.model.Workspace
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaTag
import com.example.banka.presentation.ui.component.BankaTagStyle
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun WorkspaceListCard(
    workspaces: List<Workspace>,
    currentWorkspaceId: Long?,
    canDelete: Boolean,
    onRename: (Workspace) -> Unit,
    onSetDefault: (Workspace) -> Unit,
    onDelete: (Workspace) -> Unit,
    modifier: Modifier = Modifier
) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = BankaTheme.spacing.xs)
    ) {
        workspaces.forEachIndexed { index, workspace ->
            if (index > 0) {
                HorizontalDivider(
                    color = BankaTheme.colors.border,
                    modifier = Modifier.padding(horizontal = BankaTheme.spacing.md)
                )
            }
            WorkspaceRow(
                workspace = workspace,
                isCurrent = workspace.id == currentWorkspaceId,
                canDelete = canDelete,
                onRename = { onRename(workspace) },
                onSetDefault = { onSetDefault(workspace) },
                onDelete = { onDelete(workspace) }
            )
        }
    }
}

@Composable
private fun WorkspaceRow(
    workspace: Workspace,
    isCurrent: Boolean,
    canDelete: Boolean,
    onRename: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = BankaTheme.spacing.md, end = BankaTheme.spacing.xs, top = BankaTheme.spacing.sm, bottom = BankaTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaIconBadge(
            icon = painterResource(R.drawable.ic_domain),
            containerColor = if (isCurrent) BankaTheme.colors.iconContainer else MaterialTheme.colorScheme.surfaceContainerLow
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
        ) {
            Text(
                text = workspace.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (workspace.isDefault || isCurrent) {
                Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
                    if (workspace.isDefault) {
                        BankaTag(
                            text = stringResource(R.string.settings_workspace_default),
                            icon = painterResource(R.drawable.ic_check),
                            style = BankaTagStyle.Category
                        )
                    }
                    if (isCurrent) {
                        BankaTag(text = stringResource(R.string.settings_workspace_current))
                    }
                }
            }
        }
        WorkspaceMenu(
            showMakeDefault = !workspace.isDefault,
            showDelete = canDelete,
            onRename = onRename,
            onSetDefault = onSetDefault,
            onDelete = onDelete
        )
    }
}

@Composable
private fun WorkspaceMenu(
    showMakeDefault: Boolean,
    showDelete: Boolean,
    onRename: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val errorColor = MaterialTheme.colorScheme.error

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_horiz),
                contentDescription = stringResource(R.string.settings_workspace_menu),
                tint = MaterialTheme.colorScheme.secondary
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings_workspace_rename)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) },
                onClick = {
                    expanded = false
                    onRename()
                }
            )
            if (showMakeDefault) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.settings_workspace_make_default)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_check), contentDescription = null) },
                    onClick = {
                        expanded = false
                        onSetDefault()
                    }
                )
            }
            if (showDelete) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.common_delete), color = errorColor) },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.ic_delete), contentDescription = null, tint = errorColor)
                    },
                    onClick = {
                        expanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}