package com.mnasat.nashmi.courier.presentation.models

import android.app.Activity
import android.content.Context
import android.location.Location
import android.os.Parcelable
import android.view.View
import android.widget.TextView
import androidx.annotation.Keep
import app.shgardi.generalconfig.GeneralConfig
import app.shgardi.generalconfig.GeneralConfigSingle
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges.RangeA
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges.RangeB
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges.RangeC
import kotlinx.android.parcel.Parcelize
import timber.log.Timber
import java.io.Serializable
import java.util.*

@Keep
@Parcelize
open class OrderModel(

    @SerializedName(
        alternate = arrayOf("DistanceToPickup"),
        value = "distanceToPickup"
    ) var distanceToPickup: Float = 0f,

    @SerializedName(
        alternate = arrayOf("BuyerInfo"),
        value = "buyerInfo"
    ) var buyerInfo: BuyerInfoModel? = null,

    @SerializedName(
        alternate = arrayOf("PickupLocation"),
        value = "pickupLocation"
    ) var pickupLocation: PickupLocation? = null,

    @SerializedName(
        alternate = arrayOf("PickupLocationDetails"),
        value = "pickupLocationDetails"
    ) var pickupLocationDetails: String? = null,

    @SerializedName(
        alternate = arrayOf("PickupGeoLocation"),
        value = "pickupGeoLocation"
    ) var pickupGeoLocation: String? = null,

    @SerializedName(
        alternate = arrayOf("OrderId", "Id", "orderId"),
        value = "id"
    ) var id: String? = null,

    @SerializedName(alternate = arrayOf("Details"), value = "details") var details: String? = null,

    @SerializedName(
        alternate = arrayOf("OrderNumber"),
        value = "orderNumber"
    ) var orderNumber: String? = null,

    @SerializedName(
        alternate = arrayOf("DropOffLocation"),
        value = "dropOffLocation"
    ) var dropOffLocation: DropOffLocation? = null,

    @SerializedName(
        alternate = arrayOf("DropOffLocationDetails"),
        value = "dropOffLocationDetails"
    ) var dropOffLocationDetails: String? = null,

    @SerializedName(
        alternate = arrayOf("DropOffGeoLocation"),
        value = "dropOffGeoLocation"
    ) var dropOffGeoLocation: String? = null,

    @SerializedName(
        alternate = arrayOf("ImageBase64String"),
        value = "imageBase64String"
    ) var imageBase64String: String? = null,

    @SerializedName(
        alternate = arrayOf("ImageUrl"),
        value = "imageUrl"
    ) var imageUrl: String? = null,

    @SerializedName(alternate = arrayOf("BuyerId"), value = "buyerId") var buyerId: String? = null,

    @SerializedName(
        alternate = arrayOf("InvoiceImageUrl"),
        value = "invoiceImageUrl"
    ) var invoiceImageUrl: String? = null,

    @SerializedName(
        alternate = arrayOf("PromoCode"),
        value = "promoCode"
    ) var promoCode: String? = null,

    @SerializedName(
        alternate = arrayOf("OrderStatus", "status"),
        value = "orderStatus"
    ) open var orderStatus: Int? = null,

//    @SerializedName(
//        alternate = arrayOf("deliveryType", "DeliveryType"),
//        value = "deliveryType"
//    ) open var deliveryType: Int? = null,

    @SerializedName(
        alternate = arrayOf("Distance"),
        value = "distance"
    ) var distance: Double? = null,

    @SerializedName(alternate = arrayOf("Price"), value = "price") var price: Double? = null,

    @SerializedName(
        alternate = arrayOf("DeliveryFee"),
        value = "deliveryFee"
    ) var deliveryFee: Double? = null,

    @SerializedName(
        alternate = arrayOf("StoreInfo"),
        value = "storeInfo"
    ) var store: StoreModel? = null,

    @SerializedName(
        alternate = arrayOf("DeliveryFeeAfterDiscount"), value = "deliveryFeeAfterDiscount"
    ) var deliveryFeeAfterDiscount: Double? = null,

    @SerializedName(alternate = arrayOf("Notes"), value = "notes") var notes: String? = null,

    @SerializedName(
        alternate = arrayOf("OrderType"),
        value = "orderType"
    ) var orderType: Int? = null,

    @SerializedName(alternate = arrayOf("ExtraFee"), value = "extraFee") var extraFee: Double = 0.0,

    @SerializedName(
        alternate = arrayOf("StoreDiscount"),
        value = "storeDiscount"
    ) var storeDiscount: Double? = null,

    @SerializedName(
        alternate = arrayOf("FinalTotal"),
        value = "finalTotal"
    ) var finalTotal: Double? = null,

    @SerializedName(
        alternate = arrayOf("StoreReceivables"),
        value = "storeReceivables"
    ) var storeReceivables: Double = 0.0,

    @SerializedName(
        alternate = arrayOf("ExtraStoreFee"),
        value = "extraStoreFee"
    ) var extraStoreFee: Double? = 0.0,

    @SerializedName(
        alternate = arrayOf("Items"),
        value = "items"
    ) var items: List<OrderItemModel>? = null,

    var extraItems: List<OrderItemModel>? = null,
    var orderItemWithAdditionsList: List<CustomOrderItemHandler>? = null,

    @SerializedName(
        alternate = arrayOf("IsDelivered"),
        value = "isDelivered"
    ) var isDelivered: Boolean = false,

    @SerializedName(alternate = arrayOf("IsPaid"), value = "isPaid") var isPaid: Boolean = false,

    @SerializedName(
        alternate = arrayOf("PaymentType"),
        value = "paymentType"
    ) var paymentType: Int = 0,

    @SerializedName(
        alternate = arrayOf("BySupport"),
        value = "bySupport"
    ) var orderUpdateBySupport: Boolean = false,

    @SerializedName(
        alternate = arrayOf("IsStoreConfirmedPickup"),
        value = "isStoreConfirmedPickup"
    ) var isStoreConfirmedPickup: Boolean? = false,

    @SerializedName(
        alternate = arrayOf("EstimatingOrderPrice"),
        value = "estimatingOrderPrice"
    ) var estimatingOrderPrice: Int? = null,

    @SerializedName(
        alternate = arrayOf("CashFromCustomer"),
        value = "cashFromCustomer"
    ) var cashFromCustomer: Float? = 0f,

    @SerializedName(
        alternate = arrayOf("CashToStore"),
        value = "cashToStore"
    ) var cashToStore: Float? = 0f,

    var orderPaymentInfo: OrderPaymentInfo? = null,

    //Moved from old Order.kt class with setters
    var walletAction: Float = 0f,
    var driverProfit: Float = 0f,

    ) : Serializable, Parcelable {

    val deliveryFeeR: Double? get() = deliveryFee?.roundDecimal()
    val distanceR: Double? get() = distance?.roundDecimal()
    val priceR: Double? get() = price?.roundDecimal()
    val deliveryFeeAfterDiscountR: Double? get() = deliveryFeeAfterDiscount?.roundDecimal()
    val extraFeeR: Double? get() = extraFee.roundDecimal()
    val storeDiscountR: Double? get() = storeDiscount?.roundDecimal()
    val finalTotalR: Double? get() = finalTotal?.roundDecimal()
    val storeReceivablesR: Double? get() = storeReceivables.roundDecimal()
    val extraStoreFeeR: Double? get() = extraStoreFee?.roundDecimal()

    val distanceTimesR: Double? get() = distance?.roundDecimal()

    fun calculateDeliveryFee(): CharSequence? {
        return ((deliveryFeeR ?: 0.0) + (extraFeeR ?: 0.0)).toString()
    }

    open fun getStepOrderStatues(): Int {
        return orderStatus ?: 0
    }

    fun getFromStoreToClientDistanceFormat(): CharSequence? {
        return String.format(Locale.ENGLISH, "%.1f", distanceTimesR)
    }

    fun getFromCourierToStoreDistanceFormat(currentLocaion: ShgardiLatLng): CharSequence? {
        val distance = calcDistanceBetweenTwoLocations(
            pickupLocation?.latitude,
            pickupLocation?.longitude,
            currentLocaion.latitude,
            currentLocaion.longitude
        )
        return String.format(Locale.ENGLISH, "%.1f", distance.times(1.7))
    }

    fun getFromCourierToClientDistanceFormat(currentLocaion: ShgardiLatLng): CharSequence? {
        val distance = calcDistanceBetweenTwoLocations(
            dropOffLocation?.latitude ?: pickupLocation?.latitude,
            dropOffLocation?.longitude ?: pickupLocation?.longitude,
            currentLocaion.latitude,
            currentLocaion.longitude
        )


        return String.format(Locale.ENGLISH, "%.1f", distance)
    }

    fun getOrderTypeEnum(): com.mnasat.nashmi.courier.presentation.utiles.OrderType =
        when (orderType) {

            com.mnasat.nashmi.courier.presentation.utiles.OrderType.NORMAL.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.NORMAL
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.GROCERY.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.GROCERY
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.MERCHANT.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.MERCHANT
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.PACKAGE.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.PACKAGE
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SEARCH.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.SEARCH
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.PHARMACY.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.PHARMACY
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SERVE.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.SERVE
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_SILENT.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_SILENT
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH_SILENT
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.INTEGRATION.type -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.INTEGRATION

            else -> com.mnasat.nashmi.courier.presentation.utiles.OrderType.NORMAL
        }

    fun isOrderCompleted(): Boolean = orderStatus == OrderStateEnum.DELIVERED.status

    fun isOrderFood() =
        orderType == com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type

    fun shouldUpdateOrderToPickingUp(): Boolean {
        when (orderType) {
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.NORMAL.type, com.mnasat.nashmi.courier.presentation.utiles.OrderType.GROCERY.type, com.mnasat.nashmi.courier.presentation.utiles.OrderType.PHARMACY.type, com.mnasat.nashmi.courier.presentation.utiles.OrderType.PACKAGE.type -> {
                if (isInvoiceIssued() && orderStatus ?: 0 < OrderStateEnum.PICKUP.status) {
                    return true
                }
                return false
            }
            else -> return false
        }
    }

    open fun getOrderStatuesCount(): Int {
        return 4
    }

    fun setupDeliveryFee(context: Context?, tvDeliveryFee: TextView?, tvSar: TextView?) {

        if (orderType == OrderType.MERCHANT && deliveryFee == 0.0 && distanceTimesR == 0.0) {
            tvDeliveryFee?.text = context?.getString(R.string.to_be_determined)
            tvSar?.visibility = View.GONE
        } else {
            tvDeliveryFee?.text = ((deliveryFeeR?.toFloat() ?: 0f) + (extraFeeR?.toFloat()
                ?: 0f) + (extraStoreFeeR?.toFloat() ?: 0f)).toString()
            //tvDeliveryFee?.textSize = 26f
            tvSar?.visibility = View.VISIBLE
        }
    }

    fun getOrderFoodFees(): String? {

        return if ((orderType == com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type) && (paymentType in listOf(
                PaymentType.NWallet, PaymentType.Online
            ))
        ) ((deliveryFeeR?.toFloat() ?: 0f) + (extraFeeR?.toFloat()
            ?: 0f) + (extraStoreFeeR?.toFloat() ?: 0f)).toString()
        else finalTotalR?.toString()

    }

    fun getFinalTotal(mContext: Context?): String? {
        return if (orderType in listOf(
                OrderType.SYSTEM_INTEGRATION,
                OrderType.SYSTEM_INTEGRATION_CASH,
                OrderType.SYSTEM_INTEGRATION_SILENT,
                OrderType.SYSTEM_INTEGRATION_CASH_SILENT
            ) && (finalTotalR == null || finalTotalR == 0.0) || (orderType == com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type) && (paymentType in listOf(
                PaymentType.NWallet, PaymentType.Online
            ))
        ) {

//           if(finalTotal == 0.0){
            mContext?.getString(R.string.paid)
//           }else
//               finalTotal?.toString()
        } else finalTotalR?.toString().plus(" ").plus(mContext?.getString(R.string.sar))
    }

    fun hasStorePoint(): Boolean {
        return orderType in listOf(OrderType.FOOD, OrderType.NORMAL, OrderType.PACKAGE)
    }

    fun canReassign(): Boolean {
        if (isInvoiceIssued())
            return false
        return (orderStatus ?: 0) <= OrderStatus.PICKING_UP
    }

    fun shouldShowPaid(): Boolean {
        return (orderType in listOf(
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_SILENT.type
        )) && (((price ?: 0.0) <= 0.0) && paymentType in listOf(
            PaymentType.NWallet,
            PaymentType.Online
        ))
    }

    fun isOrderSysInteg(): Boolean {
        return orderType in listOf(
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_SILENT.type
        )
    }

    fun needEstimatePrice(): Boolean? = orderType in listOf(
        com.mnasat.nashmi.courier.presentation.utiles.OrderType.GROCERY.type,
        com.mnasat.nashmi.courier.presentation.utiles.OrderType.PHARMACY.type,
        com.mnasat.nashmi.courier.presentation.utiles.OrderType.NORMAL.type
    )

    fun extractOrderPriceRange(context: Context?): String? {
        return when (estimatingOrderPrice) {
            RangeA -> context?.getString(R.string.less_than_100_sar)
            RangeB -> context?.getString(R.string._100_200_sar)
            RangeC -> context?.getString(R.string._200_400_sar)
            else -> context?.getString(R.string.more_than_400_sar)
        }
    }

    fun getCourierPayToStore(context: Context?): String? {
        return if (paymentType == PaymentType.Cash) context?.getText(R.string.you_have_to_pay)
            .toString() + finalTotal.toString() + " " + context?.getText(R.string.SAR) + " " + context?.getText(
            R.string.paid_cash_to_store
        )?.toString()
        else context?.getText(R.string.you_not_pay_to_store).toString()
    }

    fun showGoogleMapPickupToDropOff(activity: Activity) {

        try {
            loadNavigationView(
                "" + pickupLocation?.latitude,
                "" + pickupLocation?.longitude,
                "" + dropOffLocation?.latitude,
                "" + dropOffLocation?.longitude,
                activity
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showCurrentToPickup(activity: Activity, currentLocation: Location?) {

        try {
            loadNavigationView(
                "" + currentLocation?.latitude,
                "" + currentLocation?.longitude,
                "" + "" + pickupLocation?.latitude,
                "" + pickupLocation?.longitude,
                activity
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    open fun getOrderTitle(mContext: Context): String? {
        return when (orderType) {
            OrderType.FOOD -> mContext.getText(R.string.shgardi_partner).toString().plus("-")
                .plus(pickupLocationDetails)
            OrderType.PHARMACY -> mContext.getText(R.string.nearest_pharmacy).toString()
            OrderType.GROCERY -> mContext.getText(R.string.nearest_supermarket).toString()
            OrderType.SERVE -> mContext.getText(R.string.serve_you).toString()
            OrderType.PACKAGE -> mContext.getText(R.string.send_package).toString()
            OrderType.NORMAL -> pickupLocationDetails
            else -> mContext.getString(R.string.app_name2)
        }
    }

    open fun needInvoice() = false

    open fun needCustomBg() =
        needInvoice() || (clientShouldPay() && orderStatus == OrderStatus.DELIVERING) || (clientShouldConfirmPickup() && orderStatus == OrderStatus.DELIVERING) || shouldStoreConfirmPickup()

    open fun isOrderWithInvoice() = (orderType in listOf(
        OrderType.GROCERY, OrderType.PHARMACY, OrderType.NORMAL, OrderType.PACKAGE
    ))

    open fun handleInvoiceBtnText(context: Context) =
        if (isInvoiceIssued()) context.getString(R.string.reissue_invoice) else context.getString(R.string.issue_invoice)

    open fun isInvoiceIssued(): Boolean {
        Timber.e("isInvoiceIssued fired ${isOrderWithInvoice()} ${priceR}")
        return isOrderWithInvoice() && priceR != -1.0
    }

    open fun canNavigateToStore(): Boolean {
        return true
    }

    open fun canUploadInvoice(): Boolean {
        if (!isOrderWithInvoice()) return false

        if (isPaid) return false

        return true
    }

    open fun clientShouldPay() = !isPaid && paymentType != PaymentType.Cash

    open fun clientShouldConfirmPickup() = !isDelivered && paymentType != PaymentType.Cash

    open fun enableCancelFromGeneralConfig() =
        GeneralConfigSingle.instance?.isOrderCancellation() ?: false

    open fun enableComplaintFromGeneralConfig() = GeneralConfigSingle.instance?.isShowComplain()

    open fun enableVideoTutorialFromGeneralConfig() =
        GeneralConfigSingle.instance?.videoTutorial() ?: false

    var shouldStoreConfirm: Boolean? = false

    open fun shouldStoreConfirmPickup() =
        orderType == OrderType.FOOD && shouldStoreConfirm == true && orderStatus == OrderStatus.PICKING_UP

    open fun isStoreConfirmPickup() =
        orderType == OrderType.FOOD && isStoreConfirmedPickup == true && orderStatus == OrderStatus.PICKING_UP

    open fun getOrderStepBtnText(context: Context?): String? {
        if (needInvoice()) {
            return context?.getString(R.string.issue_invoice)
        }

        if (shouldStoreConfirmPickup()) return context?.getString(R.string.ask_store_confirm_order)


        if (clientShouldPay() && orderStatus == OrderStatus.DELIVERING) {
            return context?.getString(R.string.ask_customer_to_pay)
        }
        if (clientShouldConfirmPickup() && orderStatus == OrderStatus.DELIVERING) {
            return context?.getString(R.string.ask_customer_to_confirm_received)
        }

        return try {
            context?.resources?.getStringArray(R.array.btn_arr_order_steps)
                ?.get((getStepOrderStatues() ?: OrderStatus.ASSIGNING_DRIVER) - 3)?.toString()
        } catch (e: Exception) {
            context?.resources?.getStringArray(R.array.btn_arr_order_steps)?.get(0)?.toString()
        }
    }

    open fun getOrderStepTvText(context: Context?): String? = try {
        context?.resources?.getStringArray(R.array.arr_order_steps)
            ?.get((getStepOrderStatues() ?: OrderStatus.ASSIGNING_DRIVER) - 3)?.toString()
    } catch (e: Exception) {
        context?.resources?.getStringArray(R.array.arr_order_steps)?.get(0)?.toString()
    }


    open fun updateOrderStatusIfInvoiceIssued(): Boolean {
        Timber.e("checkStatus fired in base")
        return false
    }

    open fun hideCancelOrder() = (orderStatus ?: 0) >= OrderStateEnum.PICKUP.status


    open fun getNextOrderStep(orderStatues: Int): Int? {
        if ((orderStatus ?: 0) in OrderStatus.ASSIGNING_DRIVER..OrderStatus.DELIVERING) {
            return (orderStatus ?: 0) + 1
        }
        return null
    }


    override fun toString(): String {
        return Gson().toJson(this)
    }

    companion object {

        fun toOrderModel(string: String?): OrderModel? {

            return try {
                Gson().fromJson(string, OrderModel::class.java)
            } catch (ex: Exception) {
                ex.printStackTrace()
                null
            }
        }
    }

    @JvmName("getOrderPaymentInfo1")
    fun getOrderPaymentInfo(showPaymentStatues: Boolean = true): OrderPaymentInfo {
        return OrderPaymentInfo(
            paymentType,
            orderType,
            estimatingOrderPrice,
            deliveryFee?.toFloat(),
            extraFee.toFloat(),
            isPaid,
            finalTotal?.toFloat(),
            cashFromCustomer,
            cashToStore,
            showPaymentStatues,
            storeExtraFee = extraStoreFee ?: 0.0
        )
    }

    fun checkIfCourierInRangeInFood(
        activity: CourierLocationBaseActivity<*>,
        distanceRange: Int,
        callback: (Boolean) -> Unit,
    ) {
        activity.getLocationBuilder()?.addOnSuccess {
            it ?: return@addOnSuccess
            if (!isDriverInRange(
                    it.latitude,
                    it.longitude,
                    pickupLocation?.latitude,
                    pickupLocation?.longitude,
                    distanceRange
                )
            ) {
                callback(false)
                return@addOnSuccess
            }
            callback(true)
        }?.getLocation()
    }


    fun getOrderTitle(orderType: Int, mContext: Context?): String? {
        return when (orderType) {
            OrderType.FOOD -> pickupLocationDetails
            OrderType.PHARMACY -> mContext?.getText(R.string.nearest_pharmacy).toString()
            OrderType.GROCERY -> mContext?.getText(R.string.nearest_supermarket).toString()
            OrderType.SERVE -> mContext?.getText(R.string.serve_you).toString()
            OrderType.PACKAGE -> mContext?.getText(R.string.send_package).toString()
            OrderType.NORMAL -> pickupLocationDetails
            else -> null
        }
    }

    fun isPaymentOnline(): Boolean = paymentType != PaymentType.Cash

    fun getOrderId() = id ?: ""

    fun isCash(): Boolean {
        return paymentType == PaymentType.Cash
    }

    fun isFood(): Boolean {
        return orderType == OrderType.FOOD
    }
}


