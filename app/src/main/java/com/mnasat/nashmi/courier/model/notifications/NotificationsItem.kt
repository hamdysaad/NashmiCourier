package com.mnasat.nashmi.courier.model.notifications

import com.google.gson.annotations.SerializedName

class NotificationsItem {

    @SerializedName("id")
    var id: String = ""

    @SerializedName("title")
    var title: String = ""

    @SerializedName("text")
    var text: String = ""

    @SerializedName("pushNotificationType")
    var pushNotificationType: Int = 0

    @SerializedName("orderId")
    var orderId: String = ""

    @SerializedName("userId")
    var userId: String = ""

    @SerializedName("driverId")
    var driverId: String = ""

    @SerializedName("isRead")
    var isRead: Boolean = true

    @SerializedName("createdAt")
    var createdAt: String = ""


}