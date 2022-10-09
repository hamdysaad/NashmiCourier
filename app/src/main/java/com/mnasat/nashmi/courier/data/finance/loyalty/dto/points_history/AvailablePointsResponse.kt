package com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

data class AvailablePointsResponse(
    val response: AvailablePointsPaged? = null
) : AppBaseResponse()

data class AvailablePointsPaged(
    @SerializedName("hasNextPage")
    val hasNextPage: Boolean = false,
    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean = false,
    @SerializedName("items")
    val items: List<AvailablePointHistoryItemModelApi> = listOf(),
    @SerializedName("pageIndex")
    val pageIndex: Int = 0,
    @SerializedName("totalCount")
    val totalCount: Int = 0,
    @SerializedName("totalPages")
    val totalPages: Int = 0
)

data class AvailablePointHistoryItemModelApi(
    @SerializedName("createdAt")
    val createdAt: String = "",
    @SerializedName("orderNumber")
    val orderId: String = "",
    @SerializedName("pointsCount")
    val pointsCount: Int = 0,
    @SerializedName("orderFinalTotal")
    val orderFinalTotal: Double = 0.0
)
