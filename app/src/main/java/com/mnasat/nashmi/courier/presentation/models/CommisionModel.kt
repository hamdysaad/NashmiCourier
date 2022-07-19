package com.mnasat.nashmi.courier.presentation.models

import com.mnasat.nashmi.courier.to2DigitDouble

data class CommisionModel(
        val walletValue: Double? = 0.0,
        var transactionValue: Double? = 0.0,
        var minTransaction: Double? = 0.0,
        var maxTransaction: Double? = 0.0,
        var commision: Double? = 0.0) {

    val maxFeesValue: Double
        get() = calculateFees(walletValue)

    val maxTransactionValue: Double
        get() = ((walletValue ?: 0.0) - (maxFeesValue)).to2DigitDouble()

    val transactionAmountFees: Double
        get() = calculateFees(transactionValue)

    val allowTransaction: Boolean
        get() = transactionValue ?: 0.0 in  minTransaction!! .. maxTransaction!!


    fun calculateFees(amount: Double?): Double {
        val x = amount?.times(commision ?: 0.0)?.div(100) ?: 0.0
        return x.to2DigitDouble()
    }
}