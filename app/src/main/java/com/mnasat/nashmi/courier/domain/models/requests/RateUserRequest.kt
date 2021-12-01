package com.mnasat.nashmi.courier.domain.models.requests

import com.mnasat.nashmi.courier.presentation.models.ShgardiUserType

data class RateBody(
    var orderId: String = "",
    var ratedUsers: MutableList<RatedUser> = mutableListOf()
)

data class RatedUser(
    var comment: String="",
    var ratedUserId: String="",
    var ratedUserTypeId: Int= ShgardiUserType.USER,
    var value: Double=0.0
)
