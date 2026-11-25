package com.example.banka.presentation.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.banka.presentation.ui.theme.BankaTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItem
@Composable
fun HomeRoute(
    onNavigateToNewExpense: () -> Unit,
    onNavigateToExpenseDetail: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val openNewExpense by rememberUpdatedState(onNavigateToNewExpense)
    val openExpenseDetail by rememberUpdatedState(onNavigateToExpenseDetail)

    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    HomeEffect.NavigateToNewExpense -> openNewExpense()
                    is HomeEffect.NavigateToExpenseDetail -> {
                        openExpenseDetail(effect.expenseId)
                    }
                }
            }
        }
    }

    HomeScreen(state = state, onIntent = viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ana ekran", style = MaterialTheme.typography.headlineMedium)

            Button(
                onClick = { onIntent(HomeIntent.UnplannedExpenseClicked) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Planlanmamış xərc")
            }

            OutlinedButton(
                onClick = { onIntent(HomeIntent.NewExpenseClicked) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Yeni xərc")
            }
        }
    }

    if (state.isUnplannedExpenseOpen) {
        val dismiss = { onIntent(HomeIntent.UnplannedExpenseDismissed) }

        ModalBottomSheet(onDismissRequest = dismiss) {
            UnplannedExpenseSheetContent(onDismiss = dismiss)
        }
    }
}

@Composable
private fun UnplannedExpenseSheetContent(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Planlanmamış xərc",
            style = MaterialTheme.typography.titleLarge
        )
        TextButton(onClick = onDismiss) {
            Text("Bağla")
        }
    }
}

@Preview(name = "Ana ekran", showBackground = true)
@Composable
private fun HomeScreenPreview() {
    BankaTheme {
        HomeScreen(
            state = HomeState(
                expenses = listOf(
                    HomeExpenseItem(id = 1L, title = "Qaz və elektrik"),
                    HomeExpenseItem(id = 2L, title = "İpoteka krediti")
                )
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "Planlanmamış xərc — panel", showBackground = true, widthDp = 360)
@Composable
private fun UnplannedExpenseSheetPreview() {
    BankaTheme {
        Surface {
            UnplannedExpenseSheetContent(onDismiss = {})
        }
    }
}