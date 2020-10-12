package com.mnasat.nashmi.courier.revamp.order.itemDetails

data class OrderItemDetailsModel (
        var productSkus: List<ProductSkusItem>? = null,
        var productAdditions: List<ProductAdditions>? = null,
        var productRemoves: List<CanBeRemovedItem>? = null,
        var productOptions: List<ProductOptions>? = null,
        var productId:Int? =  null,
        var quantity:Int? = null,
        var itemDetails: String? = null
)