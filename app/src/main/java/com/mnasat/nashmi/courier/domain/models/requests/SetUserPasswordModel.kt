package com.mnasat.nashmi.courier.domain.models.requests

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SetUserPasswordModel : Serializable {

    @SerializedName("password")
    @Expose
    var password: String? = null
    @SerializedName("fcmToken")
    @Expose
    var fcmToken: String? = null

    companion object {
        private const val serialVersionUID = -2928110146118351186L
    }

}
