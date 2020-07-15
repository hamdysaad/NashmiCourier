package com.mnasat.nashmi.courier.model.old_order_details

class Item(
    var extraPrice: Double = 0.0,
    var id: Int = 0,
    var imageUrl: String = "",
    var isExtra: Boolean = false,
    var isFromCatalog: Boolean = false,
    var name: String = "",
    var quantity: Int = 0
)