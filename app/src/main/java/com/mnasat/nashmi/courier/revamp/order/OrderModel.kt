package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.mnasat.nashmi.courier.utilis.round
import kotlinx.android.parcel.Parcelize
import java.io.Serializable


@Parcelize
open class OrderModel(

        var distanceToPickup: Float = 0f,

        var buyerInfo : BuyerInfoModel ?= null,

        var pickupLocation : PickupLocation ?= null,

        var pickupLocationDetails : String ? = null,

        var pickupGeoLocation : String ? = null,

        val id: String? = null,

        val details: String? = null,

        val orderNumber: String? = null,

        val dropOffLocation: DropOffLocation? = null,

        val dropOffLocationDetails: String? = null,

        val dropOffGeoLocation: String? = null,

        val imageBase64String: String? = null,

        val imageUrl: String? = null,

        val buyerId: String? = null,

        val invoiceImageUrl: String? = null,

        val promoCode: String? = null,

        var orderStatus: Int? = null,

        val distance: Double? = null,

        var price: Double? = null,

        var deliveryFee: Double? = null,

        val store: StoreModel? = null,

        var deliveryFeeAfterDiscount: Double? = null,

        val notes: String? = null,

        val orderType: Int? = null,

        val extraFee : Double = 0.0,

        var storeDiscount: Double? = null,

        var finalTotal: Double? = null,

        var storeReceivables : Double = 0.0,

        val extraStoreFee : Double? = 0.0,

        val items: List<OrderItemModel>? = null,

        var isDelivered  : Boolean = false,

        var isPaid  : Boolean = false,

        var paymentType : Int = 0

) : Serializable, Parcelable {


    fun calculateDeliveryFee(): CharSequence? {
        return (deliveryFee ?: 0 + extraFee).toString()
    }

    fun getFromStoreToClientDistanceFormat(): CharSequence? {
        return  round(distance?.toFloat() ?: 0f, 1).toString()
    }

    fun getFromCourierToStoreDistanceFormat(): CharSequence? {
        return round(distanceToPickup, 1).toString()
    }

    fun getFromCourierToClientDistanceFormat(): CharSequence? {
        return round(distanceToPickup, 1).toString()
    }

    fun getOrderTypeEnum(): OrderType = when(orderType){

        OrderType.NORMAL.type -> OrderType.NORMAL
        OrderType.GROCERY.type -> OrderType.GROCERY
        OrderType.MERCHANT.type -> OrderType.MERCHANT
        OrderType.PACKAGE.type -> OrderType.PACKAGE
        OrderType.SEARCH.type -> OrderType.SEARCH
        OrderType.PHARMACY.type -> OrderType.PHARMACY
        OrderType.SERVE.type -> OrderType.SERVE
        OrderType.INTEGRATION.type -> OrderType.INTEGRATION

        else -> OrderType.NORMAL
    }

    fun isOrderCompleted(): Boolean = orderStatus == OrderStateEnum.DELIVERED.status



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