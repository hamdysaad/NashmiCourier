package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class MyOrdersResponse : Serializable {
    @SerializedName("pageIndex")
    @Expose
    var pageIndex: Int? = null

    @SerializedName("totalPages")
    @Expose
    var totalPages: Int? = null

    @SerializedName("totalCount")
    @Expose
    var totalCount: Int? = null

    @SerializedName("hasPreviousPage")
    @Expose
    var hasPreviousPage: Boolean? = null

    @SerializedName("hasNextPage")
    @Expose
    var hasNextPage: Boolean? = null

    @SerializedName("items")
    @Expose
    var orderItems: List<OrderItem>? = null

    companion object {
        private const val serialVersionUID = -731527462332311882L
    }
}