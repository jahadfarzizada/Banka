package com.example.banka.domain.usecase

import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingEntry
import com.example.banka.domain.model.SavingEntryType
import com.example.banka.domain.repository.SavingRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class SetSavingMonthSkippedUseCase @Inject constructor(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(savingId: Long, month: YearMonth, skipped: Boolean, note: String = "") {
        val saving = repository.observeById(savingId).first() ?: return
        val existing = saving.entries.filter { it.type == SavingEntryType.SKIP && it.month == month }

        if (skipped && existing.isEmpty()) {
            repository.addEntry(
                SavingEntry(
                    id = 0,
                    savingId = savingId,
                    type = SavingEntryType.SKIP,
                    date = month.atDay(1),
                    amount = Money.Zero,
                    note = note.trim()
                )
            )
        } else if (!skipped) {
            existing.forEach { repository.deleteEntry(it.id) }
        }
    }
}