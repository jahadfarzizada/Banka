package com.example.banka.presentation.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.R
import com.example.banka.domain.model.Workspace
import com.example.banka.presentation.screen.settings.component.WorkspaceEditorDialog
import com.example.banka.presentation.screen.settings.component.WorkspaceListCard
import com.example.banka.presentation.ui.component.BankaConfirmDialog
import com.example.banka.presentation.ui.component.BankaSecondaryButton
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun SettingsRoute(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = BankaTheme.spacing.screenMargin,
                end = BankaTheme.spacing.screenMargin,
                bottom = BankaTheme.spacing.xl
            ),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            item(key = "title") {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = BankaTheme.spacing.md)
                )
            }
            item(key = "workspaces_header") {
                Column(
                    modifier = Modifier.padding(horizontal = BankaTheme.spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
                ) {
                    Text(
                        text = stringResource(R.string.settings_workspaces),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.settings_workspaces_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            if (!state.isLoading) {
                item(key = "workspaces") {
                    WorkspaceListCard(
                        workspaces = state.workspaces,
                        currentWorkspaceId = state.currentWorkspaceId,
                        canDelete = state.canDelete,
                        onRename = { onIntent(SettingsIntent.RenameClicked(it)) },
                        onSetDefault = { onIntent(SettingsIntent.SetDefaultClicked(it.id)) },
                        onDelete = { onIntent(SettingsIntent.DeleteClicked(it)) }
                    )
                }
            }
            item(key = "add") {
                BankaSecondaryButton(
                    text = stringResource(R.string.settings_workspace_add),
                    onClick = { onIntent(SettingsIntent.AddWorkspaceClicked) },
                    icon = painterResource(R.drawable.ic_add),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    state.editor?.let { editor ->
        WorkspaceEditorDialog(
            editor = editor,
            isNameTaken = state.isEditorNameTaken,
            canConfirm = state.canConfirmEditor,
            onNameChange = { onIntent(SettingsIntent.EditorNameChanged(it)) },
            onDefaultToggle = { onIntent(SettingsIntent.EditorDefaultToggled(it)) },
            onConfirm = { onIntent(SettingsIntent.EditorConfirmed) },
            onDismiss = { onIntent(SettingsIntent.EditorDismissed) }
        )
    }

    state.pendingDelete?.let { workspace ->
        BankaConfirmDialog(
            title = stringResource(R.string.settings_workspace_delete_title),
            message = stringResource(R.string.settings_workspace_delete_message, workspace.name),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = { onIntent(SettingsIntent.DeleteConfirmed) },
            onDismiss = { onIntent(SettingsIntent.DeleteDismissed) },
            destructive = true
        )
    }
}

private val PreviewWorkspaces = listOf(
    Workspace(id = 1, name = "Home", isDefault = true),
    Workspace(id = 2, name = "Sinif"),
    Workspace(id = 3, name = "İş")
)

@Preview(name = "Ayarlar", showBackground = true, heightDp = 700)
@Composable
private fun SettingsScreenPreview() {
    BankaTheme {
        SettingsScreen(
            state = SettingsState(workspaces = PreviewWorkspaces, currentWorkspaceId = 2, isLoading = false),
            onIntent = {}
        )
    }
}

@Preview(name = "Ayarlar — yeni iş sahəsi", showBackground = true, heightDp = 700)
@Composable
private fun SettingsEditorPreview() {
    BankaTheme {
        SettingsScreen(
            state = SettingsState(
                workspaces = PreviewWorkspaces,
                currentWorkspaceId = 1,
                editor = WorkspaceEditor.Create(name = "sinif", makeDefault = true),
                isLoading = false
            ),
            onIntent = {}
        )
    }
}