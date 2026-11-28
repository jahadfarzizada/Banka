package com.example.banka.presentation.mapper

import androidx.annotation.DrawableRes
import com.example.banka.R
import com.example.banka.domain.model.SavingIcon

@get:DrawableRes
val SavingIcon.iconRes: Int
    get() = when (this) {
        SavingIcon.CAR -> R.drawable.ic_directions_car
        SavingIcon.FLIGHT -> R.drawable.ic_flight
        SavingIcon.HOME -> R.drawable.ic_home
        SavingIcon.SHIELD -> R.drawable.ic_shield
        SavingIcon.SCHOOL -> R.drawable.ic_school
        SavingIcon.DIAMOND -> R.drawable.ic_diamond
        SavingIcon.CELEBRATION -> R.drawable.ic_celebration
    }