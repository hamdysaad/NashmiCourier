package com.mnasat.nashmi.courier.presentation.models

import android.content.Context
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toLocalizedDate
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTime
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimeDate
import com.mnasat.nashmi.courier.presentation.utiles.roundDecimal

class Order(
    var areaId: Int? = 0,
    var areaOfWorkId: Int? = 0,
    var buyerId: String? = "",
    var buyerInfo: BuyerInfo? = BuyerInfo(),
    var createdAt: String? = "",
    var deliveryFee: Double? = 0.0,
    var deliveryFeeAfterDiscount: Double? = 0.0,
    var deliveryPaymentType: Int? = 0,
    var distance: Double? = 0.0,
    var driverId: String? = "",
    var dropOffGeoLocation: String? = "",
    var dropOffLocation: DropOffLocation? = DropOffLocation(),
    var dropOffLocationDetails: String? = "",
    var extraFee: Double? = 0.0,
    var extraStoreFee: Double? = 0.0,
    var femaleFee: Double? = 0.0,
    var finalTotal: Double? = 0.0,
    var id: String? = "",
    var invoiceImageUrl: String? = "",
    var isDelivered: Boolean? = false,
    var isPaid: Boolean? = false,
    var items: List<Item>? = listOf(),
    var notes: String? = "",
    var orderNumber: String? = "",
    var orderStatus: Int? = 0,
    var orderType: Int? = 0,
    var paymentType: Int? = 0,
    var pickupGeoLocation: String? = "",
    var pickupLocation: DropOffLocation? = DropOffLocation(),
    var pickupLocationDetails: String? = "",
    var price: Double? = 0.0,
    var cashToStore: Double? = 0.0,
    var promoCode: String? = "",
    var promoCodeId: String? = "",
    var promoDiscount: Double? = 0.0,
    var partnerPromoDiscount: Double? = 0.0,
    var storeDiscount: Double? = 0.0,
    var storeId: String? = "",
    var storeInfo: BuyerInfo? = BuyerInfo(),
    var storeReceivables: Double? = 0.0,
    var cashbackVoucherValue: Double = 0.0,
    var orderExtraInfo: String = "",
    var orderExtraInfoParsed: OrderExtraInfo? = OrderExtraInfo(),
    var driverInfo: BuyerInfo? = BuyerInfo(),
    var estimatingOrderPrice: Int? = null,
    var driverProfit: Float = 0f,
    var cashFromCustomer: Float = 0f,
    var walletAction: Float = 0f,
    var isInvoiceIssued: Boolean = false

) {

    val deliveryFeeR: Double? get() = deliveryFee?.roundDecimal()
    val distanceR: Double? get() = distance?.roundDecimal()
    val priceR: Double? get() = price?.roundDecimal()
    val deliveryFeeAfterDiscountR: Double? get() = deliveryFeeAfterDiscount?.roundDecimal()
    val extraFeeR: Double? get() = extraFee?.roundDecimal()
    val storeDiscountR: Double? get() = storeDiscount?.roundDecimal()
    val finalTotalR: Double? get() = finalTotal?.roundDecimal()
    val storeReceivablesR: Double? get() = storeReceivables?.roundDecimal()
    val extraStoreFeeR: Double? get() = extraStoreFee?.roundDecimal()
    val partnerPromoDiscountR: Double? get() = partnerPromoDiscount?.roundDecimal()
    val cashbackVoucherValueR: Double get() = cashbackVoucherValue.roundDecimal()
    val createdAtTime: String? get() = createdAt?.toTime()
    val createdAtDate: String? get() = createdAt?.toLocalizedDate()

    fun parseStoreInfo(): OrderExtraInfo? {
        return try {
            Gson().fromJson(orderExtraInfo, object : TypeToken<OrderExtraInfo>() {}.type)
        } catch (e: Exception) {
            OrderExtraInfo()
        }
    }

    fun orderStatusText(context: Context): String? {
        return when (orderStatus) {
            OrderStatus.SUBMITTED -> context.getString(R.string.order_submit)
            OrderStatus.ASSIGNING_DRIVER -> context.getString(R.string.order_assiging)
            OrderStatus.DRIVER_ASSIGNED -> context.getString(R.string.order_is_accepted)
            OrderStatus.PICKING_UP -> context.getString(R.string.order_picking_up)
            OrderStatus.DELIVERING -> context.getString(R.string.order_delivering)
            OrderStatus.DELIVERED -> context.getString(R.string.order_delivered)
            OrderStatus.CANCELED -> context.getString(R.string.order_cancelled)
            OrderStatus.NO_DRIVER_FOUND -> context.getString(R.string.order_cancelled_by_system)
            OrderStatus.CANCELED_BY_SYSTEM -> context.getString(R.string.order_cancelled_by_support)
            else -> context.getString(R.string.order_submit)
        }
    }

    fun isOnline(): Boolean {
        return paymentType in listOf(PaymentType.NWallet, PaymentType.Online)
    }

    fun isCash(): Boolean {
        return paymentType == PaymentType.Cash
    }

    fun isFood(): Boolean {
        return orderType == OrderType.FOOD
    }

    fun isSystemIntegration(): Boolean {
        return orderType in listOf(
            OrderType.SYSTEM_INTEGRATION,
            OrderType.SYSTEM_INTEGRATION_SILENT
        )
    }

    fun isSystemIntegrationCash(): Boolean {
        return orderType in listOf(
            OrderType.SYSTEM_INTEGRATION_CASH,
            OrderType.SYSTEM_INTEGRATION_CASH_SILENT
        )
    }

    fun isAllOrderIntegration(): Boolean {
        return orderType in listOf(
            OrderType.SYSTEM_INTEGRATION,
            OrderType.SYSTEM_INTEGRATION_CASH,
            OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
            OrderType.SYSTEM_INTEGRATION_SILENT
        )
    }

    fun paymentText(context: Context): String? {
        return when (paymentType) {
            PaymentType.Cash -> context.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context.getString(R.string.paid_with_wallet2)
            PaymentType.Online -> context.getString(R.string.paid_with_bank2)
            else -> context.getString(R.string.paid_with_cash2)
        }
    }

    fun handlePrice(context: Context): String? {
        return if (priceR ?: 0.0 <= -1.0) context.getString(R.string.to_be_determined) else "${priceR ?: 0.0} ${
            context.getString(
                R.string.sar
            )
        }"
    }

    fun priceValue(): Double? {
        return if (priceR ?: 0.0 <= 0) 0.0 else priceR
    }

    fun getOrderTitle(mContext: Context): String? {
        return when (orderType) {
            OrderType.FOOD -> mContext.getText(R.string.shgardi_partner).toString().plus("-")
                .plus(pickupLocationDetails)
            OrderType.PHARMACY -> mContext.getText(R.string.nearest_pharmacy).toString()
            OrderType.GROCERY -> mContext.getText(R.string.nearest_supermarket).toString()
            OrderType.SERVE -> mContext.getText(R.string.serve_you).toString()
            OrderType.PACKAGE -> mContext.getText(R.string.send_package).toString()
            OrderType.NORMAL -> mContext.getText(R.string.anything).toString()
            else -> mContext.getString(R.string.app_name2)
        }
    }

}