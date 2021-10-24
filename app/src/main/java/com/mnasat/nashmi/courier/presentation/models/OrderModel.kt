package com.mnasat.nashmi.courier.presentation.models

import android.app.Activity
import android.content.Context
import android.location.Location
import android.os.Parcelable
import android.view.View
import android.widget.TextView
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges.RangeA
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges.RangeB
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges.RangeC
import com.mnasat.nashmi.courier.presentation.utiles.calcDistanceBetweenTwoLocations
import com.mnasat.nashmi.courier.presentation.utiles.loadNavigationView
import com.mnasat.nashmi.courier.presentation.utiles.roundDecimal
import kotlinx.android.parcel.Parcelize
import java.io.Serializable
import java.util.*


@Parcelize
open class OrderModel(

    @SerializedName(alternate = arrayOf("DistanceToPickup"), value = "distanceToPickup")
    var distanceToPickup: Float = 0f,

    @SerializedName(alternate = arrayOf("BuyerInfo"), value = "buyerInfo")
    var buyerInfo: BuyerInfoModel? = null,

    @SerializedName(alternate = arrayOf("PickupLocation"), value = "pickupLocation")
    var pickupLocation: PickupLocation? = null,

    @SerializedName(alternate = arrayOf("PickupLocationDetails"), value = "pickupLocationDetails")
    var pickupLocationDetails: String? = null,

    @SerializedName(alternate = arrayOf("PickupGeoLocation"), value = "pickupGeoLocation")
    var pickupGeoLocation: String? = null,

    @SerializedName(alternate = arrayOf("OrderId", "Id"), value = "id")
    var id: String? = null,

    @SerializedName(alternate = arrayOf("Details"), value = "details")
    var details: String? = null,

    @SerializedName(alternate = arrayOf("OrderNumber"), value = "orderNumber")
    var orderNumber: String? = null,

    @SerializedName(alternate = arrayOf("DropOffLocation"), value = "dropOffLocation")
    var dropOffLocation: DropOffLocation? = null,

    @SerializedName(alternate = arrayOf("DropOffLocationDetails"), value = "dropOffLocationDetails")
    var dropOffLocationDetails: String? = null,

    @SerializedName(alternate = arrayOf("DropOffGeoLocation"), value = "dropOffGeoLocation")
    var dropOffGeoLocation: String? = null,

    @SerializedName(alternate = arrayOf("ImageBase64String"), value = "imageBase64String")
    var imageBase64String: String? = null,

    @SerializedName(alternate = arrayOf("ImageUrl"), value = "imageUrl")
    var imageUrl: String? = null,

    @SerializedName(alternate = arrayOf("BuyerId"), value = "buyerId")
    var buyerId: String? = null,

    @SerializedName(alternate = arrayOf("InvoiceImageUrl"), value = "invoiceImageUrl")
    var invoiceImageUrl: String? = null,

    @SerializedName(alternate = arrayOf("PromoCode"), value = "promoCode")
    var promoCode: String? = null,

    @SerializedName(alternate = arrayOf("OrderStatus", "status"), value = "orderStatus")
    var orderStatus: Int? = null,

    @SerializedName(alternate = arrayOf("Distance"), value = "distance")
    var distance: Double? = null,

    @SerializedName(alternate = arrayOf("Price"), value = "price")
    var price: Double? = null,

    @SerializedName(alternate = arrayOf("DeliveryFee"), value = "deliveryFee")
    var deliveryFee: Double? = null,

    @SerializedName(alternate = arrayOf("StoreInfo"), value = "storeInfo")
    var store: StoreModel? = null,

    @SerializedName(
        alternate = arrayOf("DeliveryFeeAfterDiscount"),
        value = "deliveryFeeAfterDiscount"
    )
    var deliveryFeeAfterDiscount: Double? = null,

    @SerializedName(alternate = arrayOf("Notes"), value = "notes")
    var notes: String? = null,

    @SerializedName(alternate = arrayOf("OrderType"), value = "orderType")
    var orderType: Int? = null,

    @SerializedName(alternate = arrayOf("ExtraFee"), value = "extraFee")
    var extraFee: Double = 0.0,

    @SerializedName(alternate = arrayOf("StoreDiscount"), value = "storeDiscount")
    var storeDiscount: Double? = null,

    @SerializedName(alternate = arrayOf("FinalTotal"), value = "finalTotal")
    var finalTotal: Double? = null,

    @SerializedName(alternate = arrayOf("StoreReceivables"), value = "storeReceivables")
    var storeReceivables: Double = 0.0,

    @SerializedName(alternate = arrayOf("ExtraStoreFee"), value = "extraStoreFee")
    var extraStoreFee: Double? = 0.0,

    @SerializedName(alternate = arrayOf("Items"), value = "items")
    var items: List<OrderItemModel>? = null,

    @SerializedName(alternate = arrayOf("IsDelivered"), value = "isDelivered")
    var isDelivered: Boolean = false,

    @SerializedName(alternate = arrayOf("IsPaid"), value = "isPaid")
    var isPaid: Boolean = false,

    @SerializedName(alternate = arrayOf("PaymentType"), value = "paymentType")
    var paymentType: Int = 0,

    @SerializedName(alternate = arrayOf("BySupport"), value = "bySupport")
    var orderUpdateBySupport: Boolean = false,

    @SerializedName(alternate = arrayOf("IsStoreConfirmedPickup"), value = "isStoreConfirmedPickup")
    var isStoreConfirmedPickup: Boolean? = false,

    @SerializedName(alternate = arrayOf("EstimatingOrderPrice"), value = "estimatingOrderPrice")
    var estimatingOrderPrice: Int? = null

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

    fun getFromStoreToClientDistanceFormat(): CharSequence? {
        return String.format(Locale.ENGLISH, "%.1f", distanceTimesR)
    }

    fun getFromCourierToStoreDistanceFormat(currentLocaion: ShgardiLatLng?): CharSequence? {

        currentLocaion ?: return "0.0"

        val distance = calcDistanceBetweenTwoLocations(
            pickupLocation?.latitude,
            pickupLocation?.longitude,
            currentLocaion.latitude,
            currentLocaion.longitude
        )


        return String.format(Locale.ENGLISH, "%.1f", distance.times(1.7))
    }

    fun getFromCourierToClientDistanceFormat(currentLocaion: ShgardiLatLng?): CharSequence? {
        currentLocaion ?: return "0.0"

        val distance = calcDistanceBetweenTwoLocations(
            dropOffLocation?.latitude,
            dropOffLocation?.longitude,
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
                if (price != -1.0 && orderStatus ?: 0 < OrderStateEnum.PICKUP.status) {
                    return true
                }
                return false
            }
            else -> return false
        }
    }

    fun setupDeliveryFee(context: Context?, tvDeliveryFee: TextView?, tvSar: TextView?) {

        if (orderType == OrderType.MERCHANT && deliveryFee == 0.0 && distanceTimesR == 0.0) {
            tvDeliveryFee?.text = context?.getString(R.string.to_be_determined)
            tvSar?.visibility = View.GONE
        } else {
            tvDeliveryFee?.text = ((deliveryFeeR?.toFloat()
                ?: 0f) + (extraFeeR?.toFloat() ?: 0f) + (extraStoreFeeR?.toFloat()
                ?: 0f)).toString()
            //tvDeliveryFee?.textSize = 26f
            tvSar?.visibility = View.VISIBLE
        }


        /*when (orderType) {
            com.mnasat.nashmi.courier.presentation.models.OrderType.FOOD,
            com.mnasat.nashmi.courier.presentation.models.OrderType.INTEGRATION,
            com.mnasat.nashmi.courier.presentation.models.OrderType.SYSTEM_INTEGRATION,
            com.mnasat.nashmi.courier.presentation.models.OrderType.SYSTEM_INTEGRATION_CASH -> {
                tvDeliveryFee?.text = (deliveryFee ?: 0f).toString()
                tvDeliveryFee?.textSize = 26f
                tvSar?.visibility = View.VISIBLE
            }
            com.mnasat.nashmi.courier.presentation.models.OrderType.MERCHANT -> {
                if (deliveryFee == 0.0 && distance == 0.0) {
                    tvDeliveryFee?.text = context?.getString(R.string.to_be_determined)
                    tvDeliveryFee?.textSize = 16f
                    tvSar?.visibility = View.GONE
                } else {
                    tvDeliveryFee?.text = (deliveryFee
                            ?: 0f).toString()*//* if (item.deliveryFeeAfterDiscount == null) (0.0).toString() else item.deliveryFeeAfterDiscount?.toString()*//*
                    tvDeliveryFee?.textSize = 26f
                    tvSar?.visibility = View.VISIBLE
                }
            }
            else -> {
                tvDeliveryFee?.text = (finalTotal ?: 0f).toString()
                tvDeliveryFee?.textSize = 26f
                tvSar?.visibility = View.VISIBLE
            }
        }*/
    }

    fun getOrderFoodFees(): String? {

        return if ((orderType == com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type) && (paymentType in listOf(
                PaymentType.NWallet,
                PaymentType.Online
            ))
        )
            ((deliveryFeeR?.toFloat()
                ?: 0f) + (extraFeeR?.toFloat() ?: 0f) + (extraStoreFeeR?.toFloat()
                ?: 0f)).toString()
        else finalTotalR?.toString()

    }

    fun getFinalTotal(mContext: Context?): String? {
        return if (orderType in listOf(
                OrderType.SYSTEM_INTEGRATION,
                OrderType.SYSTEM_INTEGRATION_CASH,
                OrderType.SYSTEM_INTEGRATION_SILENT,
                OrderType.SYSTEM_INTEGRATION_CASH_SILENT
            )
            && (finalTotalR == null || finalTotalR == 0.0)
            || (orderType == com.mnasat.nashmi.courier.presentation.utiles.OrderType.FOOD.type) && (paymentType in listOf(
                PaymentType.NWallet,
                PaymentType.Online
            ))
        ) {

//           if(finalTotal == 0.0){
            mContext?.getString(R.string.paid)
//           }else
//               finalTotal?.toString()
        } else
            finalTotalR?.toString()
                .plus(" ")
                .plus(mContext?.getString(R.string.sar))
    }

    fun shouldShowPaid(): Boolean {
        return (orderType in listOf(
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type,
            com.mnasat.nashmi.courier.presentation.utiles.OrderType.SYSTEM_INTEGRATION_SILENT.type
        ))
                && (((price
            ?: 0.0) <= 0.0) && paymentType in listOf(PaymentType.NWallet, PaymentType.Online))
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
        return if (paymentType == PaymentType.Cash)
            context?.getText(R.string.you_have_to_pay).toString() +
                    finalTotal.toString() + " " + context?.getText(R.string.SAR) + " " + context?.getText(
                R.string.paid_cash_to_store
            )?.toString()
        else
            context?.getText(R.string.you_not_pay_to_store).toString()
    }

    fun showGoogleMapPickupToDropOff(activity: Activity) {

        try {
            loadNavigationView(
                "" + pickupLocation?.latitude,
                "" + pickupLocation?.longitude,
                "" + dropOffLocation?.latitude,
                "" + dropOffLocation?.longitude, activity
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
                "" + pickupLocation?.longitude, activity
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    open fun getOrderTitle(context: Context) = pickupLocationDetails

    open fun needInvoice() = false

    open fun shouldUploadInvoice() = needInvoice() && orderStatus == OrderStatus.PICKING_UP

    open fun getOrderStepBtnText(context: Context?): String? {
        if (shouldUploadInvoice()) {
            return context?.getString(R.string.issue_invoice)
        }
        return context?.resources?.getStringArray(R.array.btn_arr_order_steps)
            ?.get((orderStatus ?: OrderStatus.ASSIGNING_DRIVER) - 3)
            ?.toString()
    }

    open fun getOrderStepTvText(context: Context?) =
        context?.resources?.getStringArray(R.array.arr_order_steps)
            ?.get((orderStatus ?: OrderStatus.ASSIGNING_DRIVER) - 3)
            ?.toString()

    open fun updateOrderStatusIfInvoiceIssued() = false

    open fun hideCancelOrder() = orderStatus ?: 0 >= OrderStateEnum.PICKUP.status



}


/*"order": {
      "buyerInfo": {
        "id": "8691a521-9102-4ced-b1f9-28150a8d3f0f",
        "fullName": "Hamza",
        "phoneNumber": "+201012341234",
        "profilePictureUrl": "UsersProfileImages/5506c860-32ad-4f11-982c-512d9269e244.jpg",
        "rate": 0.0
      },
      "id": "3b675dd1-db98-4d80-a2d8-62242f5383d0",
      "pickupLocation": {
        "latitude": 29.961462020874023,
        "longitude": 31.2498722076416
      },
      "pickupLocationDetails": "Creperie des Arts",
      "pickupGeoLocation": "30طريق مصر حلوان الزراعي خلف فندق سوفتيل المعادي \"عماره وزاره البيئه, معادي الخبيري الوسطي، حي المعادي، محافظة القاهرة‬، Egypt",
      "dropOffLocation": {
        "latitude": 29.961483001708984,
        "longitude": 31.249904632568359
      },
      "dropOffLocationDetails": "مصر حلوان الزراعي، معادي الخبيري الوسطي، حي المعادي،، Maadi Al Khabiri Al Wasti, Maadi, Cairo Governorate, Egypt",
      "dropOffGeoLocation": "مصر حلوان الزراعي، معادي الخبيري الوسطي، حي المعادي،، Maadi Al Khabiri Al Wasti, Maadi, Cairo Governorate, Egypt",
      "invoiceImageUrl": null,
      "promoCode": null,
      "storeInfo": null,
      "items": [
        {
          "orderId": "3b675dd1-db98-4d80-a2d8-62242f5383d0",
          "name": "bhfc",
          "quantity": 1,
          "imageUrl": "",
          "note": null,
          "isExtra": false,
          "extraPrice": 0.0,
          "isFromCatalog": false
        }
      ],
      "distance": 0.26499998569488525,
      "orderNumber": "2007151359ERWV",
      "price": -1.0,
      "finalTotal": 14.0,
      "deliveryFee": 14.0,
      "deliveryFeeAfterDiscount": 14.0,
      "notes": "",
      "extraFee": 0.0,
      "extraStoreFee": 0.0,
      "femaleFee": 0.0,
      "orderType": 1,
      "paymentType": 1,
      "deliveryPaymentType": 0,
      "areaId": 0,
      "areaOfWorkId": 0,
      "buyerId": "8691a521-9102-4ced-b1f9-28150a8d3f0f",
      "storeId": null,
      "driverId": "bc84081d-e9fa-471f-8bb9-a89a2db91dec",
      "orderStatus": 3,
      "isPaid": false,
      "isDelivered": false,
      "createdAt": "2020-07-15T10:59:02.28973",
      "storeReceivables": 0.0
    }*/