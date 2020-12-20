package com.mnasat.nashmi.courier.revamp.order

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.revamp.base_integration.data.AppBaseResponse

class OrderDetailsRes : AppBaseResponse() {

    //{"status":"Success","message":"","response":{"order":{"buyerInfo":{"id":"8691a521-9102-4ced-b1f9-28150a8d3f0f","fullName":"Hamza","phoneNumber":"+201012341234","profilePictureUrl":"UsersProfileImages/5506c860-32ad-4f11-982c-512d9269e244.jpg","rate":0.0},"id":"3b675dd1-db98-4d80-a2d8-62242f5383d0","pickupLocation":{"latitude":29.961462020874023,"longitude":31.2498722076416},"pickupLocationDetails":"Creperie des Arts","pickupGeoLocation":"30طريق مصر حلوان الزراعي خلف فندق سوفتيل المعادي \"عماره وزاره البيئه, معادي الخبيري الوسطي، حي المعادي، محافظة القاهرة‬، Egypt","dropOffLocation":{"latitude":29.961483001708984,"longitude":31.249904632568359},"dropOffLocationDetails":"مصر حلوان الزراعي، معادي الخبيري الوسطي، حي المعادي،، Maadi Al Khabiri Al Wasti, Maadi, Cairo Governorate, Egypt","dropOffGeoLocation":"مصر حلوان الزراعي، معادي الخبيري الوسطي، حي المعادي،، Maadi Al Khabiri Al Wasti, Maadi, Cairo Governorate, Egypt","invoiceImageUrl":null,"promoCode":null,"storeInfo":null,"items":[{"orderId":"3b675dd1-db98-4d80-a2d8-62242f5383d0","name":"bhfc","quantity":1,"imageUrl":"","note":null,"isExtra":false,"extraPrice":0.0,"isFromCatalog":false}],"distance":0.26499998569488525,"orderNumber":"2007151359ERWV","price":-1.0,"finalTotal":14.0,"deliveryFee":14.0,"deliveryFeeAfterDiscount":14.0,"notes":"","extraFee":0.0,"extraStoreFee":0.0,"femaleFee":0.0,"orderType":1,"paymentType":1,"deliveryPaymentType":0,"areaId":0,"areaOfWorkId":0,"buyerId":"8691a521-9102-4ced-b1f9-28150a8d3f0f","storeId":null,"driverId":"bc84081d-e9fa-471f-8bb9-a89a2db91dec","orderStatus":3,"isPaid":false,"isDelivered":false,"createdAt":"2020-07-15T10:59:02.28973","storeReceivables":0.0}}}

    val response : Response  ? = null


    class Response {
        var order : OrderModel ? = null
    }


}


/*
* {
  "status": "Success",
  "message": "",
  "response": {
    "order": {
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
    }
  }
}
*
*
*
* */

