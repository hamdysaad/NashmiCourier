package com.mnasat.nashmi.courier.model.auth.check_phone_with_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class CheckPhoneNumberWithPasswordModel : Serializable {

    @SerializedName("phoneNumber")
    @Expose
    var phoneNumber: String? = null
    @SerializedName("userType")
    @Expose
    var userType: String? = null

    @SerializedName("fcmToken")
    @Expose
    var fcmToken: String? = null

    @SerializedName("newPhoneNumber")
    @Expose
    var newPhoneNumber: String? = null

    @SerializedName("newPassword")
    @Expose
    var newPassword: String? = null
    companion object {
        private const val serialVersionUID = -7496162937367799832L
    }

}
