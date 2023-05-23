package com.mnasat.nashmi.courier.presentation.utiles

import com.shgardi.basecore.data.utils.images.imageCatalogUrl
import com.shgardi.basecore.data.utils.images.imageOrderingURL

fun handleImageUrl(imageUrl: String?): String? {
    return if (imageUrl?.contains("OrderItemsImages") == true) imageOrderingURL + imageUrl
    else if (imageUrl?.contains("ProductImages") == true || imageUrl?.contains("ItemImages") == true) imageCatalogUrl + imageUrl
    else imageUrl
}