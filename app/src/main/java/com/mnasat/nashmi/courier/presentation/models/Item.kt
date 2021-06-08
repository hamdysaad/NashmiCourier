package com.mnasat.nashmi.courier.presentation.models

import com.mnasat.nashmi.courier.revamp.order.ItemDetailsModel

class Item(
        var extraPrice: Double? = 0.0,
        var imageUrl: String? = "",
        var isExtra: Boolean? = false,
        var isFromCatalog: Boolean? = false,
        var itemDetail: String? = "",
        var name: String? = "",
        var note: String? = "",
        var orderId: String? = "",
        var quantity: Int? = 0,
        var itemDetailsModel: ItemDetailsModel? = null

)