package com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums

import com.mnasat.nashmi.courier.R

enum class DriverShiftStatus(val type: Int) {
    Approved(1),
    Reject(2),
    Pending(3),
    Blocked(4)
}