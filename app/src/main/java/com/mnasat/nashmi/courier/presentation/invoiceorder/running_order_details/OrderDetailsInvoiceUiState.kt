package com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.Order
import com.mnasat.nashmi.courier.presentation.utiles.OrderType

data class OrderDetailsInvoiceUiState(var order: Order?) {
    private var orderType: Int? = order?.orderType
    private val isCash: Boolean? = order?.isCash()
    private var deliveryFee: String? = order?.deliveryFee.toString()
    private var cashToStore: String? = null
    private var cashFromCustomer: String? = null
    private var toWallet: String? = null
    private var tip: String? = order?.extraFee.toString()
    private var profit: String? = null
    private var cashToStoreRes: Int? = null
    private var cashFromCustomerRes: Int? = null
    private var rangeAmount: String? = null

    init {
        when (orderType) {
            OrderType.FOOD.type -> {
                if (isCash == true) {
                    cashFromCustomer = order?.finalTotal.toString()
                    cashToStore = order?.price.toString()
                } else {
                    cashFromCustomerRes = R.string.nothing
                    cashToStoreRes = R.string.nothing
                }
            }
            OrderType.NORMAL.type, OrderType.PHARMACY.type, OrderType.GROCERY.type -> {
                if (isCash == true) {
                    cashFromCustomerRes = R.string.will_be_determined
//                    amount = order.
                } else {
                    cashFromCustomerRes = R.string.nothing
//                    cashToStore = order.
                }
            }

            OrderType.SERVE.type, OrderType.PACKAGE.type -> {
                cashFromCustomer = order?.finalTotal.toString()
                cashToStoreRes = R.string.nothing
            }
        }
    }

    fun getCashToStore(context: Context) =
        cashToStore?.plus(" ${context.getString(R.string.sar)}") ?: cashToStoreRes?.let {
            context.getString(
                it
            )
        } ?: context.getString(R.string.order_price_range).plus(" ").plus(rangeAmount)

    fun getCashFromCustomer(context: Context) =
        cashFromCustomer?.plus(" ${context.getString(R.string.sar)}") ?: cashFromCustomerRes?.let {
            context.getString(
                it
            )
        }

    fun getDelivery(context: Context) =
        deliveryFee?.plus(" ${context.getString(R.string.sar)}")
            ?: "0.0 ${context.getString(R.string.sar)}"

    fun getToWallet(context: Context) = toWallet?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"

    fun getToWalletLabel(context: Context)  = context.getString(R.string.deduction_from_wallet)

    fun getTip(context: Context) = tip?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"

    fun getProfit(context: Context) = profit?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"
}
