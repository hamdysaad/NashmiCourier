package com.mnasat.nashmi.courier.presentation.models


data class ShowUserConfirmedModel(
        var orderId: String? = "",
        var buyerId: String? = ""
)

data class DeclineOrderModel(
        var orderId: String? = "",
)

data class ShowPartnerConfirmedModel(
        var orderId: String? = "",
        var orderNumber: String? = "",
        var storeId: String? = ""
)