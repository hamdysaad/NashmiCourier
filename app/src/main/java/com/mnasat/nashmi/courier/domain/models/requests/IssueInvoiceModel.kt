package com.mnasat.nashmi.courier.domain.models.requests

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class IssueInvoiceModel(
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null,

    @SerializedName("invoicePrice")
    @Expose
    var invoicePrice: Float? = null,

    @SerializedName("invoicePicture")
    @Expose
    var invoicePicture: String? = null

)