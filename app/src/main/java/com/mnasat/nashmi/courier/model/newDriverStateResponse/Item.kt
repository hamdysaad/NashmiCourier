package com.mnasat.nashmi.courier.model.newDriverStateResponse

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class Item(
    var extraPrice: Double = 0.0,
    var imageUrl: String = "",
    var isExtra: Boolean = false,
    var isFromCatalog: Boolean = false,
    var name: String = "",
    var note: String = "",
    var orderId: String = "",
    var quantity: Int = 0
):Parcelable