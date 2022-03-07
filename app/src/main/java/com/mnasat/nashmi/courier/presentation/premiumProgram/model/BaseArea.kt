package com.mnasat.nashmi.courier.presentation.premiumProgram.model

data class BaseArea(
    val id: Int,
    val name: Name
)

data class Name(
    val ar: String,
    val en: String
)