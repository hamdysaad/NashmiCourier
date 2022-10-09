package com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges

data class BadgeItemDto(
    var id: Int = 0,
    var selected: Boolean = false,
    var name: String = "",
    var description: String = "",
    var badgeImage: String = ""
)
