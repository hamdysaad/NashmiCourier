package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges

data class BadgeItemModel(
    var id: Int = 0,
    var selected: Boolean = false,
    var name: String = "",
    var description: String = "",
    var badgeImage: String = ""
)