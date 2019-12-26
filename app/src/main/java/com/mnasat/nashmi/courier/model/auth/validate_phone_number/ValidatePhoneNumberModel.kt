package com.mnasat.nashmi.courier.model.auth.validate_phone_number

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ValidatePhoneNumberModel : Serializable {

    @SerializedName("phoneNumber")
    @Expose
    var phoneNumber: String? = null

    companion object {
        private const val serialVersionUID = 1135114395760955594L
    }

}
