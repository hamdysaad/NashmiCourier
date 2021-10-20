package com.mnasat.nashmi.courier.domain.models.requests

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class RateUserRequest(
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null,

    @SerializedName("value")
    @Expose
    var value: Double? = null,

    @SerializedName("comment")
    @Expose
    var comment: String? = null,

    @SerializedName("orderUserId")
    @Expose
    var userId: String? = null
) : Parcelable