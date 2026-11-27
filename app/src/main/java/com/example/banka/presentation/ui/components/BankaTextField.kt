package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow

@Composable
fun BankaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suffix: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    prominent: Boolean = false,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor = when {
        isError -> colors.error
        isFocused -> colors.primary
        else -> Color.Transparent
    }
    val containerColor = when {
        prominent || isFocused -> colors.surfaceContainerLowest
        else -> colors.surfaceContainerLow
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = textStyle.copy(color = colors.onSurface),
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.primary),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .heightIn(min = if (prominent) BankaTheme.sizes.inputHeight else Dp.Unspecified)
                    .then(if (prominent) Modifier.bankaShadow(BankaShadows.card, shape) else Modifier)
                    .clip(shape)
                    .background(containerColor)
                    .border(Dp.Hairline, borderColor, shape)
                    .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.gutter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(text = placeholder, style = textStyle, color = colors.outline)
                    }
                    innerTextField()
                }
                if (suffix != null) {
                    Text(text = suffix, style = textStyle, color = colors.secondary)
                }
            }
        }
    )
}

@Composable
fun BankaFieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    hint: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val hintStyle = MaterialTheme.typography.bodySmall.toSpanStyle().copy(color = colors.secondary)

    Text(
        text = buildAnnotatedString {
            append(text)
            if (required) withStyle(SpanStyle(color = colors.error)) { append(" *") }
            if (hint != null) withStyle(hintStyle) { append(" $hint") }
        },
        style = MaterialTheme.typography.labelMedium,
        color = colors.onSurfaceVariant,
        modifier = modifier
    )
}

@Preview(name = "Input", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BankaTextFieldPreview() {
    BankaTheme {
        Column(
            modifier = Modifier.padding(BankaTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
        ) {
            BankaFieldLabel(text = "Məbləğ", required = true)
            BankaTextField(
                value = "",
                onValueChange = {},
                placeholder = "0.00",
                suffix = "₼",
                textStyle = BankaTheme.typography.amountCard
            )
            BankaFieldLabel(text = "Qeyd", hint = "(istəyə bağlı)")
            BankaTextField(value = "Təcili təmir", onValueChange = {})
        }
    }
}