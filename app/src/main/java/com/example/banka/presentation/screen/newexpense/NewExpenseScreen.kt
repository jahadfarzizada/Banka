package com.example.banka.presentation.newexpense

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun NewExpenseScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.padding(20.dp)) {
        Text("Yeni xərc", style = MaterialTheme.typography.headlineMedium)
        TextButton(onClick = onBack) {
            Text("Geri")
        }
    }
}

@Preview(name = "Yeni xərc", showBackground = true)
@Composable
private fun NewExpenseScreenPreview() {
    BankaTheme {
        NewExpenseScreen(onBack = {})
    }
}