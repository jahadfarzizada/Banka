package com.example.banka.presentation.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.presentation.ui.theme.BankaTheme

private const val ICON_GRID = 108f
private const val ARTWORK_SIZE = 60f

@Composable
fun BankaLogo(
    modifier: Modifier = Modifier,
    size: Dp = BankaTheme.sizes.badgeSmall
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(size * (ICON_GRID / ARTWORK_SIZE))
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BankaLogoPreview() {
    BankaTheme {
        BankaLogo()
    }
}