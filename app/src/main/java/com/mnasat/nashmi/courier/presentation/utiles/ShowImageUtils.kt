package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageOrderingURL

fun handleImageUrl(imageUrl: String?): String? {
    return if (imageUrl?.contains("OrderItemsImages") == true)
        imageOrderingURL + imageUrl
    else if (imageUrl?.contains("ProductImages") == true || imageUrl?.contains("ItemImages") == true)
        imageCatalogUrl + imageUrl
    else imageUrl
}