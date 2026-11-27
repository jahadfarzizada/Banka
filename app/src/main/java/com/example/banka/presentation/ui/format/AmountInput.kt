package com.example.banka.presentation.ui.format

const val AMOUNT_PLACEHOLDER = "0.00"

private val AmountInputPattern = Regex("""^\d{0,9}([.,]\d{0,2})?$""")

fun String.isValidAmountInput(): Boolean = AmountInputPattern.matches(this)