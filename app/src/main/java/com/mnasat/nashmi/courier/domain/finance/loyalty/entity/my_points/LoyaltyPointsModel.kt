package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points

import com.mnasat.nashmi.courier.presentation.utiles.LoyaltyURL

data class LoyaltyPointsModel(
    var totalBalance: Int = 0,
    var categoryName: String? = null,
    var deliveryRate: Int = 0,
    var imageUrl: String? = null,
) {

    fun updateDeliveryRate(): String {
        return (deliveryRate).toString().plus("%")
    }

    fun updateImageUrl(): String = LoyaltyURL.plus(imageUrl)
    fun getMyPoints(): String = totalBalance.toString()
}
