package com.mnasat.nashmi.courier.domain.models.responses

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.PaymentType

class OrderPaymentInfo(
    var paymentMethod: Int?,
    var orderType: Int?,
    var paidCashToStore: Float?,
    var paidCashFromUser: Float?,
    var deliverFee: Float?,
    var isPaid: Boolean,
    var orderTotal: Float?,
    var orderVouture: Float?
) {

    fun getDeliveryFee(context: Context): String {
        return if (deliverFee != null)
            if (deliverFee!! > 0.0)
                return deliverFee.toString().plus(" ").plus(context.getString(R.string.sar))
            else
                (context.getString(R.string.to_be_determined))
        else
            (context.getString(R.string.to_be_determined))
    }


    fun getPaymentType(context: Context): String {
        return when (paymentMethod) {
            PaymentType.Cash -> context.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context.getString(R.string.paid_with_wallet2)
            PaymentType.Online -> context.getString(R.string.paid_with_bank2).plus(" ")
                .plus(concatPaidStatues(context))
            else -> context.getString(R.string.paid_with_cash2)
        }
    }

    private fun concatPaidStatues(context: Context): String {
        return if (isPaid)
            context.getText(R.string.paid).toString()
        else
            context.getText(R.string.not_paid).toString()
    }

    fun getToStoreValue(context: Context): String {
        return orderTotal.toString().plus(" ").plus(context.getString(R.string.sar))
    }


    fun isOrderPriceRangeVisible(): Int {
        return if (orderType in listOf(
                com.mnasat.nashmi.courier.presentation.utiles.OrderType.NORMAL.type,
                com.mnasat.nashmi.courier.presentation.utiles.OrderType.GROCERY.type,
                com.mnasat.nashmi.courier.presentation.utiles.OrderType.PHARMACY.type
            )
        ) View.VISIBLE
        else
            View.GONE
    }

    fun isPaidToStoreAndFromClientVisible(): Int {
        return if (orderType in listOf(
                com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type,
                com.mnasat.nashmi.courier.presentation.utiles.OrderType.MERCHANT.type
            )
        ) View.VISIBLE
        else
            View.GONE
    }


}
