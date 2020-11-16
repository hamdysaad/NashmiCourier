package com.mnasat.nashmi.courier.revamp.order.itemDetails

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
@Parcelize
data class ProductSkusItem(
        var calories: Float? = 0.0f,
        var price: Double? = 0.0,
        var size: String? = "",
        var skuId: String? = "",
        //For setting the priority level for which?!
        var isDefault: Boolean? = false,
        var isSelected: Boolean? = isDefault,
        var skuName: String? = "",
        var images: MutableList<ImageObject>? = mutableListOf()
): Parcelable

@Parcelize
data class ImageObject(
        var isDefault: Boolean?,
        var imageUrl: String?
) : Parcelable