package com.mnasat.nashmi.courier.domain.models.requests

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ChangeDriverStatusModel (
    @SerializedName("isOnline")
    @Expose
    var isOnline: Boolean? = null,

    @SerializedName("latitude")
    @Expose
    var latitude: Double? = null,

    @SerializedName("longitude")
    @Expose
    var longitude: Double? = null

)