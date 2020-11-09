package com.mnasat.nashmi.courier.revamp.order.itemDetails

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ProductAdditions(


        @SerializedName("name")
        var name: String? = "",

        @SerializedName("price")
        var price: Double? = 0.0,

        @SerializedName("maxCount")
        var maxCount: Int? = 0,

        @SerializedName("componentId")
        var componentId: String? = "",


        var isSelected: Boolean? = false


): Parcelable