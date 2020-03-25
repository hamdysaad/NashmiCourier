package com.mnasat.nashmi.courier.model.auth.set_user_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SetUserPasswordResponse : Serializable {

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
        private const val serialVersionUID = -7811915002587500995L
    }

}
