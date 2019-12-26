package com.mnasat.nashmi.courier.model.auth.validate_phone_number

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Response : Serializable {

    @SerializedName("valid")
    @Expose
    var valid: Boolean? = null

    companion object {
        private const val serialVersionUID = 8804226944960235899L
    }

}
