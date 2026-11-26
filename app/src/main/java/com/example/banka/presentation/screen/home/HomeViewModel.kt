package com.example.banka.presentation.screen.home

import com.example.banka.R
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val clock: Clock
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(
    initialState = HomeState(
        workspaceName = DEFAULT_WORKSPACE,
        month = YearMonth.now(clock)
    )
) {
    private var nextLocalId = 1L

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.UnplannedExpenseClicked -> {
                setState { copy(unplannedForm = UnplannedExpenseForm()) }
            }

            HomeIntent.UnplannedExpenseDismissed -> {
                setState { copy(unplannedForm = null) }
            }

            is HomeIntent.UnplannedAmountChanged -> updateForm {
                if (AMOUNT_INPUT.matches(intent.value)) copy(amount = intent.value) else this
            }

            is HomeIntent.UnplannedNoteChanged -> updateForm {
                copy(note = intent.value.take(MAX_NOTE_LENGTH))
            }

            HomeIntent.UnplannedExpenseSaved -> saveUnplannedExpense()

            HomeIntent.NewExpenseClicked -> sendEffect(HomeEffect.NavigateToNewExpense)

            is HomeIntent.ExpenseClicked -> {
                sendEffect(HomeEffect.NavigateToExpenseDetail(intent.expenseId))
            }
        }
    }

    private fun updateForm(reducer: UnplannedExpenseForm.() -> UnplannedExpenseForm) {
        setState { copy(unplannedForm = unplannedForm?.reducer()) }
    }

    private fun saveUnplannedExpense() {
        val form = currentState.unplannedForm ?: return
        val amount = form.parsedAmount ?: return
        val title = form.note.trim()
            .takeIf { it.isNotEmpty() }
            ?.let(UiText::Dynamic)
            ?: UiText.Resource(R.string.home_unplanned_expense)

        val expense = HomeExpenseItem(
            id = nextLocalId++,
            title = title,
            iconRes = R.drawable.ic_bolt,
            date = LocalDate.now(clock),
            category = HomeExpenseCategory(
                label = UiText.Resource(R.string.category_unplanned),
                iconRes = R.drawable.ic_bolt
            ),
            attributes = listOf(UiText.Resource(R.string.attribute_one_time)),
            amount = amount
        )

        setState {
            copy(
                expenses = listOf(expense) + expenses,
                summary = summary.copy(expenses = summary.expenses + amount),
                unplannedForm = null
            )
        }
    }

    private companion object {
        const val DEFAULT_WORKSPACE = "Home"
        const val MAX_NOTE_LENGTH = 60
        val AMOUNT_INPUT = Regex("""^\d{0,9}([.,]\d{0,2})?$""")
    }
}