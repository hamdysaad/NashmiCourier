package com.mnasat.nashmi.courier.model.complains

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class ComplainsModel : Serializable {

    @SerializedName("title")
    @Expose
    var title: String? = null
    @SerializedName("description")
    @Expose
    var description: String? = null
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    @SerializedName("ComplaintTypeId ")
    @Expose
    var ComplaintTypeId : String? = null

    companion object {
        private const val serialVersionUID = 2418572664846172441L
    }

}