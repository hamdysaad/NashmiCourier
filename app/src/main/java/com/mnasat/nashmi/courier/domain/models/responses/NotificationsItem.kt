package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class NotificationsItem(

    @SerializedName("id")
    var id: String = "",

    @SerializedName("title")
    var title: String = "",

    @SerializedName("text")
    var text: String = "",

    @SerializedName("pushNotificationType")
    var pushNotificationType: Int = 0,

    @SerializedName("orderId")
    var orderId: String = "",

    @SerializedName("userId")
    var userId: String = "",

    @SerializedName("driverId")
    var driverId: String = "",

    @SerializedName("isRead")
    var isRead: Boolean = true,

    @SerializedName("createdAt")
    var createdAt: String = ""

) : Parcelable