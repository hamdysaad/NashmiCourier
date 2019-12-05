package com.mnasat.nashmi.courier.model.auth.change_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ChangeUserPasswordModel : Serializable {

    @SerializedName("currentPassword")
    @Expose
    var currentPassword: String? = null
    @SerializedName("newPassword")
    @Expose
    var newPassword: String? = null
    @SerializedName("confirmPassword")
    @Expose
    var confirmPassword: String? = null
    @SerializedName("fcmToken")
    @Expose
    var fcmToken: String? = null

    companion object {
        private const val serialVersionUID = 2443661244654757757L
    }

}
