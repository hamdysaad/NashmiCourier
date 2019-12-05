package com.mnasat.nashmi.courier.model.auth.change_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ChangePasswordResponse : Serializable {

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
        private const val serialVersionUID = 3572130291313579523L
    }

}
