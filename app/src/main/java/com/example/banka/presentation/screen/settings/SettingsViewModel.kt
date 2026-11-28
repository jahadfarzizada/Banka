package com.example.banka.presentation.screen.settings

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.AddWorkspaceUseCase
import com.example.banka.domain.usecase.DeleteWorkspaceUseCase
import com.example.banka.domain.usecase.ObserveCurrentWorkspaceUseCase
import com.example.banka.domain.usecase.ObserveWorkspacesUseCase
import com.example.banka.domain.usecase.RenameWorkspaceUseCase
import com.example.banka.domain.usecase.SetDefaultWorkspaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeWorkspaces: ObserveWorkspacesUseCase,
    observeCurrentWorkspace: ObserveCurrentWorkspaceUseCase,
    private val addWorkspace: AddWorkspaceUseCase,
    private val renameWorkspace: RenameWorkspaceUseCase,
    private val setDefaultWorkspace: SetDefaultWorkspaceUseCase,
    private val deleteWorkspace: DeleteWorkspaceUseCase
) : MviViewModel<SettingsState, SettingsIntent, Nothing>(
    initialState = SettingsState()
) {
    init {
        combine(observeWorkspaces(), observeCurrentWorkspace()) { workspaces, current ->
            workspaces to current.id
        }
            .onEach { (workspaces, currentId) ->
                setState { copy(workspaces = workspaces, currentWorkspaceId = currentId, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.AddWorkspaceClicked -> setState { copy(editor = WorkspaceEditor.Create()) }
            is SettingsIntent.RenameClicked -> setState {
                copy(editor = WorkspaceEditor.Rename(intent.workspace.id, intent.workspace.name))
            }
            is SettingsIntent.EditorNameChanged -> updateEditorName(intent.value.take(MAX_NAME_LENGTH))
            is SettingsIntent.EditorDefaultToggled -> setState {
                copy(editor = (editor as? WorkspaceEditor.Create)?.copy(makeDefault = intent.makeDefault) ?: editor)
            }
            SettingsIntent.EditorConfirmed -> confirmEditor()
            SettingsIntent.EditorDismissed -> setState { copy(editor = null) }
            is SettingsIntent.SetDefaultClicked -> viewModelScope.launch { setDefaultWorkspace(intent.workspaceId) }
            is SettingsIntent.DeleteClicked -> setState { copy(pendingDelete = intent.workspace) }
            SettingsIntent.DeleteConfirmed -> confirmDelete()
            SettingsIntent.DeleteDismissed -> setState { copy(pendingDelete = null) }
        }
    }

    private fun updateEditorName(name: String) {
        setState {
            copy(
                editor = when (val current = editor) {
                    is WorkspaceEditor.Create -> current.copy(name = name)
                    is WorkspaceEditor.Rename -> current.copy(name = name)
                    null -> null
                }
            )
        }
    }

    private fun confirmEditor() {
        val state = currentState
        val editor = state.editor ?: return
        if (!state.canConfirmEditor) return

        setState { copy(editor = null) }
        viewModelScope.launch {
            when (editor) {
                is WorkspaceEditor.Create -> addWorkspace(editor.name, editor.makeDefault)
                is WorkspaceEditor.Rename -> renameWorkspace(editor.workspaceId, editor.name)
            }
        }
    }

    private fun confirmDelete() {
        val workspace = currentState.pendingDelete ?: return
        setState { copy(pendingDelete = null) }
        viewModelScope.launch { deleteWorkspace(workspace.id) }
    }

    private companion object {
        const val MAX_NAME_LENGTH = 24
    }
}