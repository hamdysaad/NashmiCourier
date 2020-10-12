package com.mnasat.nashmi.courier.revamp.order.itemDetails

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class OrderItemDetailsModel(
        var productSkus: List<ProductSkusItem>? = null,
        var productAdditions: List<ProductAdditions>? = null,
        var productRemoves: List<CanBeRemovedItem>? = null,
        var productOptions: List<ProductOptions>? = null,
        var productId: Int? = null,
        var quantity: Int? = null,
        var itemDetails: String? = null
) : Parcelable