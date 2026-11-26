package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.banka.R
import com.example.banka.presentation.ui.theme.BankaTheme

enum class BankaTagStyle { Category, Attribute }

@Composable
fun BankaTag(
    text: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    style: BankaTagStyle = BankaTagStyle.Attribute,

) {
    val colors = MaterialTheme.colorScheme
    val (containerColor, contentColor) = when (style) {
        BankaTagStyle.Category -> colors.surfaceContainerHigh to colors.onSurfaceVariant
        BankaTagStyle.Attribute -> colors.surfaceContainerLow to colors.secondary
    }

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .padding(
                horizontal = BankaTheme.spacing.tagHorizontal,
                vertical = BankaTheme.spacing.xxs
            ),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(BankaTheme.sizes.iconTag)
            )
        }
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = contentColor)
    }
}

@Preview(name = "Teqlər", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BankaTagPreview() {
    BankaTheme {
        Row(
            modifier = Modifier.padding(BankaTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
        ) {
            BankaTag(
                text = "Kommunal",
                icon = painterResource(R.drawable.ic_bolt),
                style = BankaTagStyle.Category,
            )
            BankaTag(text = "Aylıq")
            BankaTag(text = "Dəyişən")
        }
    }
}