package com.mnasat.nashmi.courier.domain.models.responses

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class GetSetUserPasswordResponse : Serializable {

    @SerializedName("status")
    @Expose
    var status: String? = null
    @SerializedName("message")
    @Expose
    var message: String? = null
    @SerializedName("response")
    @Expose
    var setUserPasswordResponse: SetUserPasswordResponse? = null


}
