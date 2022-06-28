package com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.Order
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges

data class NewRunningOrderDetailsInvoiceUiState(var order: Order?) {
    private var orderType: Int? = order?.orderType
    private val isCash: Boolean? = order?.isCash()
    private var deliveryFee: String? = order?.deliveryFee.toString()
    private var cashToStore: String? =
        if (order?.price?.toInt() != -1 && order?.price != 0.0) order?.price.toString() else null

    private var cashFromCustomer: String? = null

    private var toWallet: String? = null
    private var tip: String? = order?.extraFee.toString()
    private var profit: String? = order?.driverProfit.toString()
    private var cashToStoreRes: Int? = null
    private var cashFromCustomerRes: Int? = null
    private var estimatingOrderPrice: Int? = order?.estimatingOrderPrice

    init {
        when (orderType) {
            OrderType.FOOD.type -> {
                if (isCash == false) {
                    cashFromCustomerRes = R.string.nothing
                    cashToStoreRes = R.string.nothing
                } else {
                    cashFromCustomer = order?.finalTotal.toString()
                }
            }
            OrderType.NORMAL.type, OrderType.PHARMACY.type, OrderType.GROCERY.type -> {
                if (isCash == true) {
                    cashFromCustomerRes = R.string.will_be_determined
                } else {
                    cashFromCustomerRes = R.string.nothing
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
        } ?: getOrderPriceRange(context)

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

    fun getToWalletLabel(context: Context) = context.getString(R.string.deduction_from_wallet)

    fun getTip(context: Context) = tip?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"

    fun getProfit(context: Context) = profit?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"

    private fun getOrderPriceRange(context: Context): String {
        return when (estimatingOrderPrice) {
            PriceRanges.RangeA -> context.getString(R.string.less_than_100_sar)
            PriceRanges.RangeB -> context.getString(R.string._100_200_sar)
            PriceRanges.RangeC -> context.getString(R.string._200_400_sar)
            else -> context.getString(R.string.more_than_400_sar)
        }
    }
}
