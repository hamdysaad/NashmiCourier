package com.mnasat.nashmi.courier.model.userClaimRequest

data class UserClaimRequest(
        var amount: Int,
        var bankAccountId: String,
        var claimType: Int
)