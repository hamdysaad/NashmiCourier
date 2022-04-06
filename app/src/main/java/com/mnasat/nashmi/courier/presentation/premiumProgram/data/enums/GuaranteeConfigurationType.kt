package com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums

import com.mnasat.nashmi.courier.R

enum class GuaranteeConfigurationType(val type: Int, val placeHolder: Int) {
    CompletedOrder(1, R.drawable.ic_star_premium),
    ORDER(2, R.drawable.ic_send_green),
    NUMBER_OF_DAYS(3, R.drawable.ic_send_green)
}