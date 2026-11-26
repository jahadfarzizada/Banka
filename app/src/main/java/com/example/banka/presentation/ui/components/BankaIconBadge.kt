package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun BankaIconBadge(
    icon: Painter,
    modifier: Modifier = Modifier,
    size: Dp = BankaTheme.sizes.listIcon,
    iconSize: Dp = BankaTheme.sizes.icon,
    shape: Shape = MaterialTheme.shapes.medium,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Preview(name = "İkon qutuları", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BankaIconBadgePreview() {
    BankaTheme {
        Row(
            modifier = Modifier.padding(BankaTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(icon = painterResource(R.drawable.ic_bolt))
            BankaIconBadge(
                icon = painterResource(R.drawable.ic_bolt),
                size = BankaTheme.sizes.detailIcon,
                iconSize = BankaTheme.sizes.topBarAction,
                shape = CircleShape,
                containerColor = BankaTheme.colors.iconContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}