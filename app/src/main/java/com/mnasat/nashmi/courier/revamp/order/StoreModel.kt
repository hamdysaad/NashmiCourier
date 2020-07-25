package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class StoreModel (

    var id: String? = null,

    var fullName: String? = null,

    var phoneNumber: String? = null,

    var profilePictureUrl: String? = null,

    var rate: Float? = null

) : Parcelable