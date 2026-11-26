package com.example.banka.presentation.screen.expensedetail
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
fun ExpenseDetailScreen(expenseId: Long, onBack: () -> Unit) {
    Column(modifier = Modifier.padding(20.dp)) {
        Text("Xərc detalları", style = MaterialTheme.typography.headlineMedium)
        Text("Xərc №$expenseId")
        TextButton(onClick = onBack) {
            Text("Geri")
        }
    }
}

@Preview(name = "Xərc detalları", showBackground = true)
@Composable
private fun ExpenseDetailScreenPreview() {
    BankaTheme {
        ExpenseDetailScreen(expenseId = 42L, onBack = {})
    }
}