package com.mnasat.nashmi.courier.model.newDriverStateResponse

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import java.io.Serializable
@Parcelize
class Response(
    var order: Order? = Order()
): Serializable, Parcelable