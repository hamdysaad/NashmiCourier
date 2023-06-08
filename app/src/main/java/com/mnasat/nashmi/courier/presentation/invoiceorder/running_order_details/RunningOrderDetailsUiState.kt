package com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges
import com.shgardi.basecore.presentation.bases.BaseUiState
import kotlin.math.absoluteValue

data class RunningOrderDetailsUiState(var order: OrderModel?) : BaseUiState() {
    private var orderType: Int? = order?.orderType
    private val isCash: Boolean? = order?.isCash()
    private var deliveryFee: String? = order?.deliveryFee.toString()
    private var cashToStore: String? =
        if (order?.cashToStore?.toInt() != -1 && order?.cashToStore != 0F) order?.cashToStore.toString() else null

    private var price: String? =
        if (order?.price?.toInt() != -1 && order?.price != 0.0) order?.price.toString() else null

    private var cashFromCustomer: String? = null

    private var walletAction: Float? = order?.walletAction
    private var tip: String? = order?.extraFee.toString()
    private var profit: String? = order?.driverProfit.toString()
    private var cashToStoreRes: Int? = null
    private var cashFromCustomerRes: Int? = null
    private var estimatingOrdercashToStore: Int? = order?.estimatingOrderPrice

    init {
        when (orderType) {
            OrderType.FOOD.type -> {
                if (isCash == false) {
                    cashFromCustomerRes = R.string.nothing
                    cashToStoreRes = R.string.nothing
                } else {
                    cashFromCustomer = order?.cashFromCustomer.toString()
                }
            }
            OrderType.NORMAL.type, OrderType.PHARMACY.type, OrderType.GROCERY.type -> {
                if (isCash == true) {
                    if (order?.isInvoiceIssued() == true) cashFromCustomer =
                        order?.cashFromCustomer.toString()
                    else cashFromCustomerRes = R.string.will_be_determined
                } else {
                    cashFromCustomerRes = R.string.nothing
                }
            }
            OrderType.SERVE.type, OrderType.PACKAGE.type -> {
                cashFromCustomer = order?.cashFromCustomer.toString()
                cashToStoreRes = R.string.nothing
            }
        }
    }

    fun getWalletAction() = walletAction
    fun getCashToStore(context: Context) =
        if (order?.orderType == OrderType.FOOD.type && order?.cashToStore == 0F) {
            context.getString(R.string.nothing)
        } else if (order?.orderType == OrderType.FOOD.type) { // if order is food read from cashToStore value
            cashToStore?.plus(" ${context.getString(R.string.sar)}") ?: cashToStoreRes?.let {
                context.getString(
                    it
                )
            }
        } else { //if order not food read from price value
            price?.plus(" ${context.getString(R.string.sar)}") ?: cashToStoreRes?.let {
                context.getString(
                    it
                )
            } ?: getOrdercashToStoreRange(context)
        }

    fun getCashFromCustomer(context: Context): String {
        return try{
            if (cashFromCustomer.isNullOrEmpty() || (cashFromCustomer?.toFloat() ?: 0F) == 0F)
                context.getString(cashFromCustomerRes?: R.string.nothing)
            else cashFromCustomer!!.plus(context.getString(R.string.sar))
        }catch (e: Exception){
            e.printStackTrace()
            context.getString(cashFromCustomerRes?: R.string.nothing)
        }
    }

    fun getDelivery(context: Context) = deliveryFee?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"

    fun getActionWallet(context: Context) =
        walletAction?.absoluteValue?.toString().plus(" ${context.getString(R.string.sar)}")

    fun getWalletActionLabel(context: Context) =
        if (walletAction!! < 0f) context.getString(R.string.deduction_from_wallet)
        else context.getString(R.string.compensation_to_wallet)

    fun getWalletActionVisibility() = if (walletAction!! == 0f) View.GONE else View.VISIBLE


    fun getTip(context: Context) =
        tip?.plus(" ${context.getString(R.string.sar)}") ?: "0.0 ${context.getString(R.string.sar)}"

    fun tip() = order?.extraFee
    fun getProfit(context: Context) = profit?.plus(" ${context.getString(R.string.sar)}")
        ?: "0.0 ${context.getString(R.string.sar)}"

    private fun getOrdercashToStoreRange(context: Context): String {
        return when (estimatingOrdercashToStore) {
            PriceRanges.RangeA -> context.getString(R.string.less_than_100_sar)
            PriceRanges.RangeB -> context.getString(R.string._100_200_sar)
            PriceRanges.RangeC -> context.getString(R.string._200_400_sar)
            else -> context.getString(R.string.more_than_400_sar)
        }
    }
}
