package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DayData : Serializable {
    @SerializedName("description")
    @Expose
    var description: String = ""

    @SerializedName("amount")
    @Expose
    var amount: Double = 0.0

    @SerializedName("orderId")
    @Expose
    var orderId: Any? = null

    @SerializedName("paymentId")
    @Expose
    var paymentId: Any? = null

    @SerializedName("createdAt")
    @Expose
    var createdAt: String = ""

    @SerializedName("transactionType")
    @Expose
    var transactionType: String = ""

    @SerializedName("transactionTypeId")
    @Expose
    var transactionTypeId: Int = 0

    @SerializedName("transactionNumber")
    @Expose
    var transactionNumber: String = ""

}