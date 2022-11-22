package com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history


import androidx.annotation.Keep
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

@Keep
data class ExpiredPointsHistoryResponse(
    val response: ExpiredPointsHistoryModelApi
) : AppBaseResponse()

data class ExpiredPointsHistoryModelApi(
    @SerializedName("expiredPoints")
    val pagedPoints: ExpiredPointsPaged = ExpiredPointsPaged(),
    @SerializedName("totalExpiredPoints")
    val totalExpiredPoints: Int = 0,
    @SerializedName("totalUsedPoints")
    val totalUsedPoints: Int = 0,
)

data class ExpiredPointsPaged(
    @SerializedName("hasNextPage")
    val hasNextPage: Boolean = false,
    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean = false,
    @SerializedName("items")
    val items: List<ExpiredPointHistoryItemModelApi> = listOf(),
    @SerializedName("pageIndex")
    val pageIndex: Int = 0,
    @SerializedName("totalCount")
    val totalCount: Int = 0,
    @SerializedName("totalPages")
    val totalPages: Int = 0
)

data class ExpiredPointHistoryItemModelApi(
    @SerializedName("expiredDate")
    val expiredDate: String = "",
    @SerializedName("pointsCount")
    val pointsCount: Int = 0,
)