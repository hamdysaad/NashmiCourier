package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.revamp.order.itemDetails.OrderItemDetailsModel
import java.io.Serializable

class Item : Serializable {
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    @SerializedName("name")
    @Expose
    var name: String? = null

    @SerializedName("itemDetail")
    @Expose
    var itemDetail: String? = null

    @SerializedName("quantity")
    @Expose
    var quantity: Int? = null

    @SerializedName("imageUrl")
    @Expose
    var imageUrl: String? = null

    @Expose
    var itemDetailsModel: OrderItemDetailsModel? = null

    @SerializedName("isExtra")
    @Expose
    var extra: Boolean? = null

    @SerializedName("isFromCatalog")
    @Expose
    var fromCatalog: Boolean? = null

    @SerializedName("note")
    @Expose
    var note: Any? = null

    companion object {
        private const val serialVersionUID = 6074804418469143350L
    }
}