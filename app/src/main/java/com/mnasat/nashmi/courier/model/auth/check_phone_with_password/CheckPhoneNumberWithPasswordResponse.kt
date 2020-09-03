package com.mnasat.nashmi.courier.model.auth.check_phone_with_password

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.revamp.base_integration.data.AppBaseResponse

class CheckPhoneNumberWithPasswordResponse : AppBaseResponse() ,Serializable {

    @Expose
    var response: Response? = null

    companion object {
        private const val serialVersionUID = 2100911391393211168L
    }

}
