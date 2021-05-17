package com.mnasat.nashmi.courier

import com.mnasat.nashmi.courier.utilis.catalogURL
import com.mnasat.nashmi.courier.utilis.orderingURL

fun handleImageUrl(imageUrl: String?): String? {
    return if (imageUrl?.contains("OrderItemsImages") == true)
        orderingURL + imageUrl
    else if (imageUrl?.contains("ProductImages") == true)
        catalogURL + imageUrl
    else imageUrl
}