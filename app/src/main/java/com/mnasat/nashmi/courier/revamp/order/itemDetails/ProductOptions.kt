package com.mnasat.nashmi.courier.revamp.order.itemDetails

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.util.*

@Parcelize
data class ProductOptions(

        @SerializedName("price")
        var price: Double? = Random().nextDouble(),

        @SerializedName("calorie")
        var calories: Float? = Random().nextFloat(),

        @SerializedName("isItemDefaultSelected")
        var isItemDefaultSelected: Boolean?,

        @SerializedName("size")
        var size: String? = UUID.randomUUID().toString(),

        @SerializedName("name")
        var name: String? = UUID.randomUUID().toString(),

        @SerializedName("skuId")
//        var skuId: Int? = Random().nextInt(100),
        var skuId: String? = "",

        @SerializedName("imageUrls")
        var imageUrls: MutableList<String>? = mutableListOf(),

        var isSelected: Boolean? = false

): Parcelable