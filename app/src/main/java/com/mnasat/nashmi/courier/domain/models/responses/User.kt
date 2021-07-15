package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class User(
    var fullName: String = "",
    var id: String = "",
    var phoneNumber: String = "",
    var profilePictureUrl: String = "",
    var rate: Double = 0.0
)