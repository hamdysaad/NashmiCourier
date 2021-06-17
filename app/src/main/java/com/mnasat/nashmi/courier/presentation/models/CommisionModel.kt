package com.mnasat.nashmi.courier.ui.fragment.wallet

import com.mnasat.nashmi.courier.presentation.utiles.roundDecimal

data class CommisionModel(
        val walletValue: Double? = 0.0,
        var transactionValue: Double? = 0.0,
        var commision: Double? = 0.0,
        var commissionVat: Double? = 0.0
) {
    val maxFeesValue: Double
        get() = calculateFees(walletValue)

    val maxTransactionValue: Double
        get() = (walletValue ?: 0.0) - (maxFeesValue ?: 0.0)

    val transactionAmountFees: Double
        get() = calculateFees(transactionValue)

    val allowTransaction: Boolean
        get() = (transactionValue ?: 0.0) <= maxTransactionValue


    fun calculateFees(amount: Double?): Double {
        val x = amount?.times(commision ?: 0.0)?.div(100) ?: 0.0
        val y = x.times(commissionVat ?: 0.0).div(100)
        return  (x + y).roundDecimal()
    }
}