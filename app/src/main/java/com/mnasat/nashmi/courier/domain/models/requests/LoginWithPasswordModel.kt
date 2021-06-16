package com.mnasat.nashmi.courier.domain.models.requests

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class LoginWithPasswordModel : Serializable {

    @SerializedName("phoneNumber")
    @Expose
    var phoneNumber: String? = null
    @SerializedName("password")
    @Expose
    var password: String? = null
    @SerializedName("userType")
    @Expose
    var userType: String? = null
    @SerializedName("deviceType")
    @Expose
    var deviceType: String? = null
    @SerializedName("fcmToken")
    @Expose
    var fcmToken: String? = null

    init {
        userType = "Driver"
        deviceType = "Android"
        fcmToken = ""
    }


}
