package com.example.banka.domain.usecase

import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingEntry
import com.example.banka.domain.model.SavingEntryType
import com.example.banka.domain.repository.SavingRepository
import java.time.LocalDate
import javax.inject.Inject

class AddSavingDepositUseCase @Inject constructor(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(savingId: Long, amount: Money, date: LocalDate, note: String) {
        repository.addEntry(
            SavingEntry(
                id = 0,
                savingId = savingId,
                type = SavingEntryType.DEPOSIT,
                date = date,
                amount = amount,
                note = note.trim()
            )
        )
    }
}