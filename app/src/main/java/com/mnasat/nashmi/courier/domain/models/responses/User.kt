package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class User(

    @SerializedName("fullName")
    @Expose
    var fullName: String = "",
    @SerializedName("id")
    @Expose
    var id: String = "",
    @SerializedName("phoneNumber")
    @Expose
    var phoneNumber: String = "",
    @SerializedName("profilePictureUrl")
    @Expose
    var profilePictureUrl: String = "",
    @SerializedName("rate")
    @Expose
    var rate: Double = 0.0
)