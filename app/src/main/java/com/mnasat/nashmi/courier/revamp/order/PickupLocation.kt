package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable


@Parcelize
class PickupLocation (
    var latitude: Double? = null,
    var longitude: Double? = null
) : Parcelable