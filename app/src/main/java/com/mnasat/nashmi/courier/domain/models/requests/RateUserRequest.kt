package com.mnasat.nashmi.courier.domain.models.requests

import base.shgardi.basestructure.data.identity.UserType

data class RateBody(
    var orderId: String = "",
    var ratedUsers: MutableList<RatedUser> = mutableListOf()
)

data class RatedUser(
    var comment: String="",
    var ratedUserId: String="",
    var ratedUserTypeId: Int= UserType.USER.typeId,
    var value: Double=0.0
)
