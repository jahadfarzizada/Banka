package com.example.banka.data.mapper

import com.example.banka.data.local.entity.ExpenseEntity
import com.example.banka.data.local.entity.IncomeEntity
import com.example.banka.data.local.entity.ScheduleType
import com.example.banka.data.local.entity.WorkspaceEntity
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.model.Workspace
import java.time.LocalDate

fun WorkspaceEntity.toDomain() = Workspace(id = id, name = name, isDefault = isDefault)
fun IncomeEntity.toDomain() = Income(
    id = id,
    workspaceId = workspaceId,
    title = title,
    category = category,
    amount = Money(amountMinor),
    schedule = scheduleOf(scheduleType, startEpochDay, paymentDay, endEpochDay)
)

fun Income.toEntity(): IncomeEntity {
    val columns = schedule.toColumns()
    return IncomeEntity(
        id = id,
        workspaceId = workspaceId,
        title = title,
        category = category,
        amountMinor = amount.minorUnits,
        scheduleType = columns.type,
        startEpochDay = columns.startEpochDay,
        paymentDay = columns.paymentDay,
        endEpochDay = columns.endEpochDay
    )
}

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    workspaceId = workspaceId,
    title = title,
    icon = icon,
    category = category,
    amount = Money(amountMinor),
    schedule = scheduleOf(scheduleType, startEpochDay, paymentDay, endEpochDay),
    amountType = amountType,
    term = term
)

fun Expense.toEntity(): ExpenseEntity {
    val columns = schedule.toColumns()
    return ExpenseEntity(
        id = id,
        workspaceId = workspaceId,
        title = title,
        icon = icon,
        category = category,
        amountMinor = amount.minorUnits,
        scheduleType = columns.type,
        startEpochDay = columns.startEpochDay,
        paymentDay = columns.paymentDay,
        endEpochDay = columns.endEpochDay,
        amountType = amountType,
        term = term
    )
}

private data class ScheduleColumns(
    val type: ScheduleType,
    val startEpochDay: Long,
    val paymentDay: Int?,
    val endEpochDay: Long?
)

private fun Schedule.toColumns(): ScheduleColumns = when (this) {
    is Schedule.OneTime -> ScheduleColumns(
        type = ScheduleType.ONE_TIME,
        startEpochDay = date.toEpochDay(),
        paymentDay = null,
        endEpochDay = null
    )
    is Schedule.Monthly -> ScheduleColumns(
        type = ScheduleType.MONTHLY,
        startEpochDay = startDate.toEpochDay(),
        paymentDay = paymentDay,
        endEpochDay = endDate?.toEpochDay()
    )
}

private fun scheduleOf(
    type: ScheduleType,
    startEpochDay: Long,
    paymentDay: Int?,
    endEpochDay: Long?
): Schedule {
    val start = LocalDate.ofEpochDay(startEpochDay)
    return when (type) {
        ScheduleType.ONE_TIME -> Schedule.OneTime(start)
        ScheduleType.MONTHLY -> Schedule.Monthly(
            startDate = start,
            paymentDay = paymentDay ?: start.dayOfMonth,
            endDate = endEpochDay?.let(LocalDate::ofEpochDay)
        )
    }
}