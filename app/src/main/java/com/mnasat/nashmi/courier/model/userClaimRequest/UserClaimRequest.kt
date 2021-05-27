package com.mnasat.nashmi.courier.model.userClaimRequest

import com.mnasat.nashmi.courier.ui.fragment.wallet.confirmTransaction.ClaimType

data class UserClaimRequest(
        var message: String? = null,
        var amount: Double? = 0.0,
        var bankAccountId: String = "",
        var claimType: Int = 0,
        var mobileNumber: String = ""
)