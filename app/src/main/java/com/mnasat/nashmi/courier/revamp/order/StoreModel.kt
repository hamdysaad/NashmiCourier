package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class StoreModel (

    var id: String? = null,

    var fullName: String? = null,

    var phoneNumber: String? = null,

    var profilePictureUrl: String? = null,

    var rate: Float? = null

) : Parcelable