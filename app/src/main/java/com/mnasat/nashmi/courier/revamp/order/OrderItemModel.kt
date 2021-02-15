package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.revamp.order.itemDetails.OrderItemDetailsModel
import com.mnasat.nashmi.courier.revamp.order.newItemDetails.NewItemDetailsModel
import kotlinx.android.parcel.Parcelize

@Parcelize
class OrderItemModel(
        @SerializedName(alternate = arrayOf("OrderId", "id", "Id"), value = "orderId")
        var orderId: String? = null,
        @SerializedName(alternate = arrayOf("Name"), value = "name")
        var name: String? = null,
        @SerializedName(alternate = arrayOf("Quantity"), value = "quantity")
        var quantity: Int? = null,
        @SerializedName(alternate = arrayOf("ImageUrl"), value = "imageUrl")
        var imageUrl: String? = null,
        @SerializedName(alternate = arrayOf("IsExtra"), value = "isExtra")
        var isExtra: Boolean? = null,
        @SerializedName(alternate = arrayOf("IsFromCatalog"), value = "isFromCatalog")
        var isFromCatalog: Boolean? = null,
        @SerializedName(alternate = arrayOf("Note"), value = "note")
        var note: String? = null,
        @SerializedName(alternate = arrayOf("ItemDetail"), value = "itemDetail")
        var itemDetail: String? = null,
        var itemDetailsModel: NewItemDetailsModel? = null

) : Parcelable