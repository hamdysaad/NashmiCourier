package com.mnasat.nashmi.courier.model.auth.check_phone_with_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Response : Serializable {

    @SerializedName("hasPassword")
    @Expose
    var hasPassword: Boolean? = null
    @SerializedName("exists")
    @Expose
    var exists: Boolean? = null

    companion object {
        private const val serialVersionUID = 6495406243571789143L
    }

}
