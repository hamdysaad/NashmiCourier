package com.mnasat.nashmi.courier.revamp.order.newItemDetails

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class NewItemDetailsModel(
    var itemDetails: String? = "",
    var price: Double? = 0.0,
    var productAdditions: List<ProductAddition>? = listOf(),
    var productInfo: ProductInfo? = ProductInfo(),
    var productOptions: List<ProductOption>? = listOf(),
    var productRemoves: List<ProductRemove>? = listOf(),
    var productSkus: List<ProductSku>? = listOf()
): Parcelable