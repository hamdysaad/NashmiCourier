package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class ComplainsResponse : Serializable {
    @SerializedName("title")
    @Expose
    var title: String? = null

    @SerializedName("description")
    @Expose
    var description: String? = null

    @SerializedName("status")
    @Expose
    var status: Int? = null

    @SerializedName("notes")
    @Expose
    var notes: Any? = null

    @SerializedName("complaintNumber")
    @Expose
    var complaintNumber: Any? = null

    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("isRead")
    @Expose
    var read: Boolean? = null

    companion object {
        private const val serialVersionUID = -4966143378102563466L
    }
}