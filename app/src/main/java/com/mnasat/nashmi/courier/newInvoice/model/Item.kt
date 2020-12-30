package com.mnasat.nashmi.courier.newInvoice.model

import com.mnasat.nashmi.courier.revamp.order.itemDetails.OrderItemDetailsModel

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
        var itemDetailsModel: OrderItemDetailsModel? = null

)