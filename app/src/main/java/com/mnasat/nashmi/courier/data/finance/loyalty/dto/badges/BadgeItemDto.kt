package com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges

data class BadgeItemDto(
    var id: String = "",
    var selected: Boolean = false,
    var name: String? = "",
    var description: String? = "",
    var imageUrl: String? = ""
)
