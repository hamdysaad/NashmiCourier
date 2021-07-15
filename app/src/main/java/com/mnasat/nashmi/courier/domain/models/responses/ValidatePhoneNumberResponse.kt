package com.mnasat.nashmi.courier.domain.models.responses

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ValidatePhoneNumberResponse : Serializable {

    @SerializedName("valid")
    @Expose
    var valid: Boolean? = null

}
