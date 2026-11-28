package com.example.banka.presentation.screen.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.banka.R
import com.example.banka.presentation.screen.settings.WorkspaceEditor
import com.example.banka.presentation.ui.component.BankaTextField
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun WorkspaceEditorDialog(
    editor: WorkspaceEditor,
    isNameTaken: Boolean,
    canConfirm: Boolean,
    onNameChange: (String) -> Unit,
    onDefaultToggle: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = {
            Text(
                stringResource(
                    when (editor) {
                        is WorkspaceEditor.Create -> R.string.settings_workspace_new_title
                        is WorkspaceEditor.Rename -> R.string.settings_workspace_rename_title
                    }
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
                BankaTextField(
                    value = editor.name,
                    onValueChange = onNameChange,
                    placeholder = stringResource(R.string.settings_workspace_name_placeholder),
                    isError = isNameTaken,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canConfirm) onConfirm() }),
                    modifier = Modifier.focusRequester(focusRequester)
                )
                if (isNameTaken) {
                    Text(
                        text = stringResource(R.string.settings_workspace_name_taken),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (editor is WorkspaceEditor.Create) {
                    DefaultCheckRow(checked = editor.makeDefault, onToggle = onDefaultToggle)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = canConfirm) {
                Text(stringResource(R.string.common_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )
}

@Composable
private fun DefaultCheckRow(checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onToggle, role = Role.Checkbox),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primaryContainer)
        )
        Text(text = stringResource(R.string.settings_workspace_default_check), style = MaterialTheme.typography.bodyMedium)
    }
}