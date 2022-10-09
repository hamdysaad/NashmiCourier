package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges

import com.mnasat.nashmi.courier.presentation.utiles.LoyaltyURL

data class BadgeItemModel(
    var id: String = "",
    var selected: Boolean = false,
    var name: String = "",
    var description: String = "",
    var badgeImage: String = ""
) {
    fun updateBadgeImage(): String {
        return if (badgeImage.isNotEmpty()) LoyaltyURL.plus(badgeImage) else badgeImage
    }
}