package com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class OrderHistoryDTO  : AppBaseResponse(){


    val response : OrderHistoryApiResponse? = null

    class OrderHistoryApiResponse{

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
        var orderItems: List<OrderHistoryApiModel>? = null
    }


}