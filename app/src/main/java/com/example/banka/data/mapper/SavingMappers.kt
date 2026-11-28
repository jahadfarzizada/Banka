package com.example.banka.data.mapper

import com.example.banka.data.local.entity.SavingEntity
import com.example.banka.data.local.entity.SavingEntryEntity
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingEntry
import com.example.banka.domain.model.SavingGoal
import java.time.LocalDate
import java.time.YearMonth

fun SavingEntity.toDomain() = SavingGoal(
    id = id,
    workspaceId = workspaceId,
    title = title,
    icon = icon,
    note = note,
    target = Money(targetMinor),
    monthlyAmount = Money(monthlyMinor),
    startDate = LocalDate.ofEpochDay(startEpochDay),
    pausedFrom = pausedFromEpochDay?.let { YearMonth.from(LocalDate.ofEpochDay(it)) }
)

fun SavingGoal.toEntity() = SavingEntity(
    id = id,
    workspaceId = workspaceId,
    title = title,
    icon = icon,
    note = note,
    targetMinor = target.minorUnits,
    monthlyMinor = monthlyAmount.minorUnits,
    startEpochDay = startDate.toEpochDay(),
    pausedFromEpochDay = pausedFrom?.atDay(1)?.toEpochDay()
)

fun SavingEntryEntity.toDomain() = SavingEntry(
    id = id,
    savingId = savingId,
    type = type,
    date = LocalDate.ofEpochDay(epochDay),
    amount = Money(amountMinor),
    note = note
)

fun SavingEntry.toEntity() = SavingEntryEntity(
    id = id,
    savingId = savingId,
    type = type,
    epochDay = date.toEpochDay(),
    amountMinor = amount.minorUnits,
    note = note
)