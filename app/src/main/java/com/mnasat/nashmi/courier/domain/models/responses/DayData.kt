package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DayData : Serializable {
    @SerializedName("description")
    @Expose
    var description: String? = null

    @SerializedName("amount")
    @Expose
    var amount: Double? = null

    @SerializedName("orderId")
    @Expose
    var orderId: Any? = null

    @SerializedName("paymentId")
    @Expose
    var paymentId: Any? = null

    @SerializedName("createdAt")
    @Expose
    var createdAt: String? = null

    @SerializedName("transactionType")
    @Expose
    var transactionType: String? = null

    @SerializedName("transactionTypeId")
    @Expose
    var transactionTypeId: Int? = null

    @SerializedName("transactionNumber")
    @Expose
    var transactionNumber: Any? = null

    companion object {
        private const val serialVersionUID = 8458487235227501216L
    }
}