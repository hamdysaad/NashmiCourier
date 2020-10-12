package com.mnasat.nashmi.courier.revamp.order.itemDetails

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
data class OrderItemDetailsModel(
        @SerializedName("listSkus")
        var productSkus: List<ProductSkusItem>? = null,

        @SerializedName("listAdditions")
        var productAdditions: List<ProductAdditions>? = null,

        @SerializedName("listCanBeRemoved")
        var productRemoves: List<CanBeRemovedItem>? = null,

        @SerializedName("productOptions")
        var productOptions: List<ProductOptions>? = null,

        @SerializedName("productId")
        var productId: Int? = null,

        @SerializedName("quantity")
        var quantity: Int? = null,

        @SerializedName("itemDetails")
        var itemDetails: String? = null
) : Parcelable, Serializable