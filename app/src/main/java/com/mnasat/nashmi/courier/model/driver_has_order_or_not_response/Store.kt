package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Store : Serializable {
    @SerializedName("id")
    @Expose
    var id: String? = null

    @SerializedName("fullName")
    @Expose
    var fullName: String? = null

    @SerializedName("phoneNumber")
    @Expose
    var phoneNumber: String? = null

    @SerializedName("profilePictureUrl")
    @Expose
    var profilePictureUrl: String? = null

    @SerializedName("rate")
    @Expose
    var rate: Double? = null

    companion object {
        private const val serialVersionUID = 8912477373123327983L
    }
}