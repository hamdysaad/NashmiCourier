package com.mnasat.nashmi.courier.model.auth.check_phone_with_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class CheckPhoneNumberWithPasswordResponse : Serializable {

    @SerializedName("status")
    @Expose
    var status: String? = null
    @SerializedName("message")
    @Expose
    var message: String? = null
    @SerializedName("response")
    @Expose
    var response: Response? = null

    companion object {
        private const val serialVersionUID = 2100911391393211168L
    }

}
