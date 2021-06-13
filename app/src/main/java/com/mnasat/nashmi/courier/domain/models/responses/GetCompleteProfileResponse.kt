package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class GetCompleteProfileResponse : Serializable {
    @SerializedName("status")
    @Expose
    var status: String? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("response")
    @Expose
    var completeProfileResponse: CompleteProfileResponse? = null

    companion object {
        private const val serialVersionUID = -3572925371635945562L
    }
}