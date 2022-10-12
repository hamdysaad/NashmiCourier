package com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history


import androidx.annotation.Keep
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

@Keep
data class UsedPointsHistoryResponse(
    val response: UsedPointsHistoryModelApi
) : AppBaseResponse()

data class UsedPointsHistoryModelApi(
//    @SerializedName("pointExchangeRequests")
//    val pagedPoints: UsedPointsPaged = UsedPointsPaged(),
//    @SerializedName("totalUsedPoints")
//    val totalUsedPoints: Int = 0,
    @SerializedName("hasNextPage")
    val hasNextPage: Boolean = false,
    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean = false,
    @SerializedName("items")
    val items: List<UsedPointHistoryItemModelApi> = listOf(),
    @SerializedName("pageIndex")
    val pageIndex: Int = 0,
    @SerializedName("totalCount")
    val totalCount: Int = 0,
    @SerializedName("totalPages")
    val totalPages: Int = 0
)

data class UsedPointsPaged(
    @SerializedName("hasNextPage")
    val hasNextPage: Boolean = false,
    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean = false,
    @SerializedName("items")
    val items: List<UsedPointHistoryItemModelApi> = listOf(),
    @SerializedName("pageIndex")
    val pageIndex: Int = 0,
    @SerializedName("totalCount")
    val totalCount: Int = 0,
    @SerializedName("totalPages")
    val totalPages: Int = 0
)

data class UsedPointHistoryItemModelApi(
    @SerializedName("createdAt")
    val usageDate: String = "",
    @SerializedName("shgardiPoints")
    val shgardiPoints: Int = 0,
    @SerializedName("value")
    val value: Double = 0.0,
    @SerializedName("redeemType")
    val redeemType: Int = 1,
)