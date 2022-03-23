package com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums

import com.mnasat.nashmi.courier.R

enum class DriverShiftSort(
    val type: Int,
    val nameSort: Int
) {
    NEWEST(
        10,
        R.string.newest_first
    ),
    OLDEST(
        11,
        R.string.oldest_fisrt
    )
}