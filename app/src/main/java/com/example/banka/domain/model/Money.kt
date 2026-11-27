package com.example.banka.domain.model

import java.math.BigDecimal

@JvmInline
value class Money(val minorUnits: Long) : Comparable<Money> {

    val isNegative: Boolean
        get() = minorUnits < 0

    operator fun plus(other: Money): Money = Money(minorUnits + other.minorUnits)

    operator fun minus(other: Money): Money = Money(minorUnits - other.minorUnits)

    override fun compareTo(other: Money): Int = minorUnits.compareTo(other.minorUnits)

    operator fun unaryMinus(): Money = Money(-minorUnits)
    fun toBigDecimal(): BigDecimal = BigDecimal.valueOf(minorUnits, MINOR_SCALE)

    companion object {
        private const val MINOR_SCALE = 2
        private const val MINOR_IN_MAJOR = 100L

        val Zero = Money(0)

        fun ofMajor(amount: Long): Money = Money(amount * MINOR_IN_MAJOR)

        fun parse(input: String): Money? =
            input.replace(',', '.')
                .toBigDecimalOrNull()
                ?.takeIf { it.signum() > 0 && it.scale() <= MINOR_SCALE }
                ?.movePointRight(MINOR_SCALE)
                ?.longValueExact()
                ?.let(::Money)
    }
}

fun Iterable<Money>.sum(): Money = fold(Money.Zero, Money::plus)