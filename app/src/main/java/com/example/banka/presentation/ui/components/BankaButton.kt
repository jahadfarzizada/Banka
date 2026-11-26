package com.example.banka.presentation.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.presentation.ui.theme.BankaTheme

enum class BankaButtonSize { Large, Small }

@Composable
fun BankaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    size: BankaButtonSize = BankaButtonSize.Large,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val containerColor = if (isPressed) {
        BankaTheme.colors.primaryPressed
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    Button(
        onClick = onClick,
        modifier = modifier.height(size.height()),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = size.contentPadding(),
        interactionSource = interactionSource
    ) {
        BankaButtonContent(text = text, icon = icon, textStyle = size.textStyle())
    }
}

@Composable
fun BankaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    size: BankaButtonSize = BankaButtonSize.Large,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val containerColor = if (isPressed) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(size.height()),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(Dp.Hairline, BankaTheme.colors.border),
        contentPadding = size.contentPadding(),
        interactionSource = interactionSource
    ) {
        BankaButtonContent(text = text, icon = icon, textStyle = size.textStyle())
    }
}

@Composable
private fun BankaButtonContent(text: String, icon: Painter?, textStyle: TextStyle) {
    if (icon != null) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(BankaTheme.sizes.iconSmall)
        )
        Spacer(Modifier.width(BankaTheme.spacing.xs))
    }
    Text(text = text, style = textStyle, maxLines = 1)
}

@Composable
@ReadOnlyComposable
private fun BankaButtonSize.height(): Dp = when (this) {
    BankaButtonSize.Large -> BankaTheme.sizes.buttonHeight
    BankaButtonSize.Small -> BankaTheme.sizes.buttonHeightSmall
}

@Composable
@ReadOnlyComposable
private fun BankaButtonSize.contentPadding(): PaddingValues = when (this) {
    BankaButtonSize.Large -> PaddingValues(horizontal = BankaTheme.spacing.lg)
    BankaButtonSize.Small -> PaddingValues(horizontal = BankaTheme.spacing.gutter)
}

@Composable
@ReadOnlyComposable
private fun BankaButtonSize.textStyle(): TextStyle = when (this) {
    BankaButtonSize.Large -> MaterialTheme.typography.labelLarge
    BankaButtonSize.Small -> MaterialTheme.typography.labelMedium
}

@Preview(name = "Düymələr", showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun BankaButtonsPreview() {
    BankaTheme {
        Column(
            modifier = Modifier.padding(BankaTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
        ) {
            BankaPrimaryButton(
                text = "Yadda saxla",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            BankaSecondaryButton(
                text = "Ləğv et",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
                BankaSecondaryButton(
                    text = "+ Plansız xərc",
                    onClick = {},
                    icon = painterResource(R.drawable.ic_bolt),
                    size = BankaButtonSize.Small
                )
                BankaPrimaryButton(
                    text = "Xərc",
                    onClick = {},
                    icon = painterResource(R.drawable.ic_add),
                    size = BankaButtonSize.Small
                )
            }
        }
    }
}