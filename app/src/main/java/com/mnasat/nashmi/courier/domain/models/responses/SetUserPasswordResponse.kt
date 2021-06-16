package com.mnasat.nashmi.courier.domain.models.responses

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SetUserPasswordResponse : Serializable {

    @SerializedName("access_token")
    @Expose
    var accessToken: String? = null
    @SerializedName("refreshToken")
    @Expose
    var refreshToken: String? = null
    @SerializedName("isComplete")
    @Expose
    var isComplete: Boolean? = null
    @SerializedName("isActivated")
    @Expose
    var isActivated: Boolean? = null
    @SerializedName("isSuspended")
    @Expose
    var isSuspended: Boolean? = null
    @SerializedName("hasPassword")
    @Expose
    var hasPassword: Boolean? = null

    companion object {
        private const val serialVersionUID = 9028472233792934711L
    }

}
