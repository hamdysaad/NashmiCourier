package com.mnasat.nashmi.courier.presentation.utiles

import com.mnasat.nashmi.courier.presentation.utiles.catalogURL
import com.mnasat.nashmi.courier.presentation.utiles.orderingURL

fun handleImageUrl(imageUrl: String?): String? {
    return if (imageUrl?.contains("OrderItemsImages") == true)
        orderingURL + imageUrl
    else if (imageUrl?.contains("ProductImages") == true || imageUrl?.contains("ItemImages") == true)
        catalogURL + imageUrl
    else imageUrl
}