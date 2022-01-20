package com.mnasat.nashmi.courier.domain.models.requests


data class GetUserReviewsRequest(
        val RatedUserId : String,
        val hasCommentsOnly: Boolean,
        var pageIndex : Int = 1,
        val pageSize : Int = 20,
        )
