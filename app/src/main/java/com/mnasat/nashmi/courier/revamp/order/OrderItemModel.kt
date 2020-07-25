package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class OrderItemModel(
        var orderId: String? = null,
        var name: String? = null,
        var quantity: Int? = null,
        var imageUrl: String? = null,
        var isExtra: Boolean? = null,
        var isFromCatalog: Boolean? = null,
        var note: String? = null
) : Parcelable