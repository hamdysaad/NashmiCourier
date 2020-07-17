package com.mnasat.nashmi.courier.model.newDriverStateResponse

class Item(
    var extraPrice: Double = 0.0,
    var imageUrl: String = "",
    var isExtra: Boolean = false,
    var isFromCatalog: Boolean = false,
    var name: String = "",
    var note: Any = Any(),
    var orderId: String = "",
    var quantity: Int = 0
)