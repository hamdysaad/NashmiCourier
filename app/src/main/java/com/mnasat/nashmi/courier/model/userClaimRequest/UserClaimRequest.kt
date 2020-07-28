package com.mnasat.nashmi.courier.model.userClaimRequest

import com.mnasat.nashmi.courier.ui.fragment.wallet.confirmTransaction.ClaimType

data class UserClaimRequest(
        var amount: Int,
        var bankAccountId: String,
        var claimType: Int,
        var mobileNumber: String
)