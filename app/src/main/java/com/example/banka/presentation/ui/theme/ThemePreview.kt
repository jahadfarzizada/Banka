package com.example.banka.presentation.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Banka theme", showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun BankaThemePreview() {
    BankaTheme {
        Column(
            modifier = Modifier.padding(BankaTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
        ) {
            Text("1 060 ₼", style = BankaTheme.typography.amountDisplay)
            Text("1 800 ₼", style = BankaTheme.typography.amountCard, color = MaterialTheme.colorScheme.primaryContainer)
            Text("Xərclər", style = MaterialTheme.typography.headlineMedium)
            Text("Qaz və elektrik", style = MaterialTheme.typography.bodyLarge)
            Text("18 noyabr", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            Button(
                onClick = {},
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BankaTheme.sizes.buttonHeight)
            ) {
                Text("Yadda saxla", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}