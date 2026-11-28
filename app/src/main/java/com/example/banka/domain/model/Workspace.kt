package com.example.banka.domain.model

data class Workspace(
    val id: Long,
    val name: String,
    val isDefault: Boolean = false
)