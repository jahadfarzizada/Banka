package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow

enum class BankaFieldStyle { Prominent, Subtle }

private const val DISABLED_ALPHA = 0.38f

@Composable
fun BankaPickerField(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: Painter? = null,
    trailingIcon: Painter? = painterResource(R.drawable.ic_expand_more),
    style: BankaFieldStyle = BankaFieldStyle.Prominent,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val isProminent = style == BankaFieldStyle.Prominent
    val shape = if (isProminent) MaterialTheme.shapes.medium else MaterialTheme.shapes.small
    val contentAlpha = if (enabled) 1f else DISABLED_ALPHA

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isProminent) BankaTheme.sizes.inputHeight else BankaTheme.sizes.fieldHeightSmall)
            .then(if (isProminent) Modifier.bankaShadow(BankaShadows.card, shape) else Modifier)
            .clip(shape)
            .background(if (isProminent) colors.surfaceContainerLowest else colors.surfaceContainer)
            .border(Dp.Hairline, if (isError) colors.error else Color.Transparent, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = BankaTheme.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                painter = leadingIcon,
                contentDescription = null,
                tint = (if (isProminent) colors.primaryContainer else colors.secondary).copy(alpha = contentAlpha),
                modifier = Modifier.size(if (isProminent) BankaTheme.sizes.navIcon else BankaTheme.sizes.iconSmall)
            )
        }
        Text(
            text = text,
            style = if (isProminent) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            color = colors.onSurface.copy(alpha = contentAlpha),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingIcon != null) {
            Icon(
                painter = trailingIcon,
                contentDescription = null,
                tint = colors.secondary.copy(alpha = contentAlpha),
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
        }
    }
}