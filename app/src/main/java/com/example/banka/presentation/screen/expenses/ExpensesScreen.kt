package com.example.banka.presentation.screen.expenses

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.banka.R
import com.example.banka.presentation.ui.component.BankaPlaceholderScreen
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun ExpensesScreen(modifier: Modifier = Modifier) {
    BankaPlaceholderScreen(title = stringResource(R.string.nav_expenses), modifier = modifier)
}

@Preview(name = "Xərclər", showBackground = true)
@Composable
private fun ExpensesScreenPreview() {
    BankaTheme { ExpensesScreen() }
}