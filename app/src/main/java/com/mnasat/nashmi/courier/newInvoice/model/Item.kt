package com.mnasat.nashmi.courier.newInvoice.model

class Item(
    var extraPrice: Double = 0.0,
    var imageUrl: Any = Any(),
    var isExtra: Boolean = false,
    var isFromCatalog: Boolean = false,
    var itemDetail: Any = Any(),
    var name: String = "",
    var note: Any = Any(),
    var orderId: String = "",
    var quantity: Int = 0
)