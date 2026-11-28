package com.example.banka.presentation.screen.settings

import com.example.banka.domain.model.Workspace

sealed interface WorkspaceEditor {
    val name: String

    data class Create(
        override val name: String = "",
        val makeDefault: Boolean = false
    ) : WorkspaceEditor

    data class Rename(
        val workspaceId: Long,
        override val name: String
    ) : WorkspaceEditor
}

data class SettingsState(
    val workspaces: List<Workspace> = emptyList(),
    val currentWorkspaceId: Long? = null,
    val editor: WorkspaceEditor? = null,
    val pendingDelete: Workspace? = null,
    val isLoading: Boolean = true
) {
    val canDelete: Boolean
        get() = workspaces.size > 1

    val isEditorNameTaken: Boolean
        get() {
            val current = editor ?: return false
            val name = current.name.trim()
            val selfId = (current as? WorkspaceEditor.Rename)?.workspaceId
            return workspaces.any { it.id != selfId && it.name.equals(name, ignoreCase = true) }
        }

    val canConfirmEditor: Boolean
        get() = editor?.name?.isNotBlank() == true && !isEditorNameTaken
}

sealed interface SettingsIntent {
    data object AddWorkspaceClicked : SettingsIntent
    data class RenameClicked(val workspace: Workspace) : SettingsIntent
    data class EditorNameChanged(val value: String) : SettingsIntent
    data class EditorDefaultToggled(val makeDefault: Boolean) : SettingsIntent
    data object EditorConfirmed : SettingsIntent
    data object EditorDismissed : SettingsIntent
    data class SetDefaultClicked(val workspaceId: Long) : SettingsIntent
    data class DeleteClicked(val workspace: Workspace) : SettingsIntent
    data object DeleteConfirmed : SettingsIntent
    data object DeleteDismissed : SettingsIntent
}